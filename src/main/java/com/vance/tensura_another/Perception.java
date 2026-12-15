package com.vance.tensura_another;

import io.github.manasmods.tensura.storage.TensuraStorages;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.Path;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = TensuraAnother.ID)
public final class Perception {
    private static final Map<Mob, Path> routes = new WeakHashMap<>();

    private static final ThreadLocal<Set<LivingEntity>> pendingCasts =
        ThreadLocal.withInitial(() -> Collections.newSetFromMap(new IdentityHashMap<>()));

    static boolean apply(LivingEntity caster, LivingEntity target, List<MobEffectInstance> effects,
                         double cost, Consumer<MobEffectInstance> onApplied) {
        if (effects.isEmpty()) return false;
        var pending = pendingCasts.get();
        if (!pending.add(caster)) return false;
        var balance = TensuraStorages.getExistenceFrom(caster);
        double debit = 0;
        boolean applied = false;
        try {
            double before = balance.getMagicule();
            if (!Amatsu.pay(caster, cost)) return false;
            debit = before - balance.getMagicule();
            for (var effect : effects) {
                if (target.hasEffect(effect.getEffect()) || !target.addEffect(effect, caster)) continue;
                applied = true;
                onApplied.accept(effect);
            }
            return applied;
        } finally {
            pending.remove(caster);
            if (pending.isEmpty()) pendingCasts.remove();
            if (!applied && debit > 0) {
                // Preserve independent balance changes made by effect listeners during the cast.
                balance.setMagicule(balance.getMagicule() + debit);
                balance.markDirty();
            }
        }
    }

    @SubscribeEvent
    public static void recognition(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() != null && event.getEntity().hasEffect(TensuraAnother.COGNITION)) {
            event.setNewAboutToBeSetTarget(null);
        }
    }

    @SubscribeEvent
    public static void movement(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel)) return;
        var effect = mob.getEffect(TensuraAnother.SENSE);
        var target = mob.getTarget();
        if (effect == null || target == null || !target.isAlive() || target.level() != mob.level() || mob.isPassenger()) {
            clearRoute(mob);
            return;
        }
        var away = mob.position().subtract(target.position()).multiply(1, 0, 1).normalize();
        if (effect.getAmplifier() != 1 && away.lengthSqr() > 0) {
            mob.getLookControl().setLookAt(mob.getX() + away.x * 4, mob.getEyeY(), mob.getZ() + away.z * 4);
        }
        if (effect.getAmplifier() == 0 || away.lengthSqr() == 0) {
            clearRoute(mob);
            return;
        }
        if (mob.tickCount % 5 != 0) return;

        var navigation = mob.getNavigation();
        var previous = navigation.getPath();
        var path = navigation.createPath(mob.getX() + away.x * 4, mob.getY(), mob.getZ() + away.z * 4, 0);
        if (path != null && path.canReach() && navigation.moveTo(path, 1) && navigation.getPath() != previous) {
            routes.put(mob, navigation.getPath());
        }
    }

    @SubscribeEvent
    public static void leaving(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof Mob mob) clearRoute(mob);
    }

    private static void clearRoute(Mob mob) {
        var owned = routes.remove(mob);
        var navigation = mob.getNavigation();
        if (owned != null && navigation.getPath() == owned) navigation.stop();
    }
}
