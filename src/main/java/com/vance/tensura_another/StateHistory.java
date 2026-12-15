package com.vance.tensura_another;
import io.github.manasmods.tensura.effect.template.TensuraMobEffect;
import io.github.manasmods.tensura.effect.template.TensuraMobEffectInstance;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.registry.effect.TensuraMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import net.neoforged.neoforge.event.EventHooks;

public final class StateHistory {
    private static final TagKey<MobEffect> REVERSIBLE_AILMENTS =
            TagKey.create(Registries.MOB_EFFECT, TensuraAnother.id("reversible_ailments"));

    private sealed interface Change permits Step, Ailment {}
    private record Step(Vec3 before, Vec3 after) implements Change {}
    private record Ailment(MobEffectInstance effect) implements Change {}
    private record Entry(ServerLevel level, long expiry, Change change) {}
    private static final class History {
        final java.util.ArrayDeque<Entry> entries = new java.util.ArrayDeque<>();
        boolean restoring;
    }
    private static final WeakHashMap<LivingEntity,History> histories = new WeakHashMap<>();
    private record SealTransfer(LivingEntity wielder, LivingEntity origin, MobEffectInstance seal,
                                MobEffectInstance replacement) {}
    private static final ThreadLocal<SealTransfer> activeTransfer = new ThreadLocal<>();
    private static final ThreadLocal<java.util.Set<MobEffectInstance>> activeRemovals =
            ThreadLocal.withInitial(() -> java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>()));

    private static void remember(LivingEntity entity, ServerLevel level, Change change) {
        var history = histories.computeIfAbsent(entity, ignored -> new History());
        history.entries.removeIf(entry -> entry.level != level || entry.expiry <= level.getGameTime()
            || change instanceof Step && entry.change instanceof Step);
        if (history.entries.size() >= 16) history.entries.removeFirst();
        history.entries.addLast(new Entry(level, level.getGameTime() + 100, change));
    }

    public static void moved(LivingEntity entity, Vec3 before) {
        if (entity.level() instanceof ServerLevel level && !before.equals(entity.position()) && RuntimeLaws.owns(entity))
            remember(entity, level, new Step(before, entity.position()));
    }

    public static void forcedMove(LivingEntity entity, LivingEntity caster, Vec3 before) {
        if (Sakanade.eligible(caster, entity)) moved(entity, before);
    }

    public static void applied(LivingEntity entity, MobEffectInstance effect, Entity source) {
        if (!(entity.level() instanceof ServerLevel level) || effect.getDuration() <= 0
                || !intact(entity, effect) || !RuntimeLaws.owns(entity)) return;
        Entity origin = source instanceof Projectile projectile ? projectile.getOwner() : source;
        if (!(origin instanceof LivingEntity attacker) || !Sakanade.eligible(attacker, entity)) return;

        var type = effect.getEffect();
        boolean vanillaHarmful = type.value().getCategory() == MobEffectCategory.HARMFUL
                && type.unwrapKey().filter(key -> key.location().getNamespace().equals("minecraft")).isPresent();
        if (!type.value().isInstantenous() && (vanillaHarmful || type.is(REVERSIBLE_AILMENTS)
                || type.equals(MobEffects.LEVITATION)
                || type.equals(TensuraMobEffects.getReference(TensuraMobEffects.MOVEMENT_INTERFERENCE))
                || type.equals(TensuraMobEffects.getReference(TensuraMobEffects.FRAGILITY))
                || type.equals(TensuraMobEffects.getReference(TensuraMobEffects.SPATIAL_BLOCKADE))
                || type.equals(TensuraMobEffects.getReference(TensuraMobEffects.INFINITE_IMPRISONMENT))
                || type.equals(TensuraMobEffects.getReference(TensuraMobEffects.SOUL_DRAIN))))
            remember(entity, level, new Ailment(effect));
    }

    private static boolean intact(LivingEntity entity, MobEffectInstance effect) {
        return entity.getEffect(effect.getEffect()) == effect && !((EffectRevision)(Object)effect).tensuraAnother$wasMerged();
    }

    static void clear(LivingEntity entity) { histories.remove(entity); }

    static boolean restore(LivingEntity entity) {
        var history = histories.get(entity);
        if (history == null || history.restoring || !entity.isAlive()) return false;
        history.entries.removeIf(entry -> entry.level != entity.level() || entry.expiry <= entry.level.getGameTime()
            || entry.change instanceof Ailment a && !liveAilment(entity, entry, a.effect)
            || entry.change instanceof Step s && entity.position().distanceToSqr(s.after) > 1e-8);
        var entry = history.entries.peekLast();
        if (entry == null) return false;
        history.restoring = true;
        try {
            boolean done = switch (entry.change) {
                case Ailment a -> removeAilment(entity, entry, a.effect);
                case Step s -> returnTo(entity, entry.level, s.before);
            };
            if (done) history.entries.remove(entry);
            return done;
        } finally {
            history.restoring = false;
        }
    }

    private static boolean liveAilment(LivingEntity entity, Entry entry, MobEffectInstance effect) {
        return entity.isAlive() && entity.level() == entry.level
            && CausalWindow.active(effect.getDuration(), entry.level.getGameTime(), entry.expiry)
            && intact(entity, effect);
    }

    private static boolean removeAilment(LivingEntity entity, Entry entry, MobEffectInstance effect) {
        return removeExactEffect(entity, effect, 250000, () -> {
            // The veto callback can clear the history, change worlds or expire the effect.
            var history = histories.get(entity);
            return history != null && history.restoring
                && history.entries.stream().anyMatch(candidate -> candidate == entry)
                && liveAilment(entity, entry, effect);
        });
    }

    static boolean removeRestriction(LivingEntity entity, MobEffectInstance effect) {
        return removeExactEffect(entity, effect, 25000, () -> true);
    }

    static boolean releaseEffect(LivingEntity entity, MobEffectInstance effect) {
        return guardRemoval(effect, () -> intact(entity, effect)
            && !EventHooks.onEffectRemoved(entity, effect.getEffect(), null)
            && intact(entity, effect) && commitRemoval(entity, effect));
    }

    private static boolean removeExactEffect(LivingEntity entity, MobEffectInstance effect, double cost, BooleanSupplier stillEligible) {
        return guardRemoval(effect, () -> {
            // The native veto can replace or refresh the effect, so validate again before payment.
            if (EventHooks.onEffectRemoved(entity, effect.getEffect(), null)
                    || entity.getEffect(effect.getEffect()) != effect || !stillEligible.getAsBoolean()
                    || !RuntimeLaws.owns(entity) || !Amatsu.pay(entity, cost)) return false;
            return commitRemoval(entity, effect);
        });
    }

    private static boolean guardRemoval(MobEffectInstance effect, BooleanSupplier action) {
        var pending = activeRemovals.get();
        if (!pending.add(effect)) return false;
        try {
            return action.getAsBoolean();
        } finally {
            pending.remove(effect);
            if (pending.isEmpty()) activeRemovals.remove();
        }
    }

    private static boolean commitRemoval(LivingEntity entity, MobEffectInstance effect) {
        if (entity.getEffect(effect.getEffect()) != effect) return false;
        var removed = entity.removeEffectNoUpdate(effect.getEffect());
        if (removed == null) return false;
        ((com.vance.tensura_another.mixin.EffectRemovalAccess) entity).tensuraAnother$finishRemoval(removed);
        return true;
    }

    private static boolean returnTo(LivingEntity entity, ServerLevel level, Vec3 before) {
        if (entity.isPassenger() || entity.isVehicle()) return false;
        var pos = BlockPos.containing(before);
        var box = entity.getBoundingBox().move(before.subtract(entity.position()));
        if (!InversionRegion.permits(level,pos,TensuraAnother.AMATSU.get(),4) || !level.hasChunkAt(pos) || level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(box)
            || !level.noCollision(entity,box) || level.containsAnyLiquid(box)
            || entity instanceof Player player && !level.mayInteract(player,pos) || !Amatsu.pay(entity,250000)) return false;
        entity.teleportTo(before.x,before.y,before.z);
        return true;
    }
    static boolean restriction(LivingEntity e,int sub) {
        var holder=TensuraMobEffects.getReference(sub==3?TensuraMobEffects.MIND_CONTROL:TensuraMobEffects.INFINITE_IMPRISONMENT);
        var effect=e.getEffect(holder);
        if(effect==null || !(e.level() instanceof ServerLevel level)) return false;
        var info=(TensuraMobEffectInstance)(Object)effect;
        if(!info.tensura$hasSource() || !(level.getEntity(info.tensura$getSource()) instanceof LivingEntity origin)
            || !Sakanade.eligible(e,origin) || !Authorities.challenge(e,origin)) return false;
        if(sub==3) return removeRestriction(e,effect);
        return guardRemoval(effect, () -> reverseSeal(e, origin, effect));
    }

    private static boolean reverseSeal(LivingEntity wielder, LivingEntity origin, MobEffectInstance seal) {
        var type = seal.getEffect();
        if (!canTransfer(wielder, origin, seal) || EventHooks.onEffectRemoved(wielder, type, null)
                || !canTransfer(wielder, origin, seal) || seal.getDuration() <= 0) return false;

        var balance = TensuraStorages.getExistenceFrom(wielder);
        double before = balance.getMagicule();
        if (!Amatsu.pay(wielder, 50000)) return false;
        double debit = before - balance.getMagicule();
        var replacement = new MobEffectInstance(type, Math.min(200, seal.getDuration()), seal.getAmplifier());
        var previous = activeTransfer.get();
        activeTransfer.set(new SealTransfer(wielder, origin, seal, replacement));
        boolean committed = false;
        try {
            if (!TensuraMobEffect.addEffect(origin, replacement, wielder, TensuraAnother.AMATSU.get(), 2)
                    || origin.getEffect(type) != replacement || !commitRemoval(wielder, seal)) return false;
            committed = true;
            RuntimeLaws.track(wielder, origin, replacement);
            return true;
        } finally {
            if (previous == null) activeTransfer.remove();
            else activeTransfer.set(previous);
            if (!committed) {
                if (intact(origin, replacement)) commitRemoval(origin, replacement);
                if (debit > 0) {
                    balance.setMagicule(balance.getMagicule() + debit);
                    balance.markDirty();
                }
            }
        }
    }

    private static boolean canTransfer(LivingEntity wielder, LivingEntity origin, MobEffectInstance seal) {
        var source = (TensuraMobEffectInstance) (Object) seal;
        return wielder.isAlive() && wielder.level() == origin.level() && Sakanade.eligible(wielder, origin)
                && RuntimeLaws.owns(wielder) && InversionRegion.permitsAmatsu(wielder, 2)
                && InversionRegion.permitsAmatsu(origin, 2) && wielder.getEffect(seal.getEffect()) == seal
                && source.tensura$hasSource() && origin.getUUID().equals(source.tensura$getSource())
                && !origin.hasEffect(seal.getEffect());
    }

    public static boolean allowsSealApplication(LivingEntity recipient, MobEffectInstance effect) {
        var transfer = activeTransfer.get();
        // Added listeners run before vanilla writes the effect. Preserve any independent seal they installed.
        return transfer == null || transfer.origin != recipient || transfer.replacement != effect
                || canTransfer(transfer.wielder, recipient, transfer.seal);
    }
}
