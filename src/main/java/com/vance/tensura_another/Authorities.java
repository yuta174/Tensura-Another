package com.vance.tensura_another;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.entity.human.HinataSakaguchiEntity;
import io.github.manasmods.tensura.entity.magic.barrier.AcidRainEntity;
import io.github.manasmods.tensura.entity.magic.barrier.BarrierEntity;
import io.github.manasmods.tensura.entity.magic.barrier.DisintegrationEntity;
import io.github.manasmods.tensura.entity.magic.barrier.HealingRainEntity;
import io.github.manasmods.tensura.entity.magic.barrier.HolyFieldEntity;
import io.github.manasmods.tensura.entity.magic.barrier.RangedBarrierEntity;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import java.util.*;

/** Transient leases overlay native ownership. The underlying saved controller remains authoritative after unload. */
public final class Authorities {
    private record Lease(UUID wielder, long until) {}
    private record Claims(UUID original, List<Lease> active) {}
    private static final Map<BarrierEntity, Claims> claims = new WeakHashMap<>();
    private static final ThreadLocal<Boolean> acidRainAnchor = new ThreadLocal<>();

    public static LivingEntity controller(BarrierEntity field, Entity original) {
        if (field instanceof AcidRainEntity && Boolean.TRUE.equals(acidRainAnchor.get())) return null;
        var entry = claims.get(field);
        if (entry == null || !(field.level() instanceof ServerLevel level)) return null;
        if (original == null || !entry.original.equals(original.getUUID())) { claims.remove(field); return null; }
        LivingEntity controller = null;
        var it = entry.active.iterator();
        while (it.hasNext()) {
            var lease = it.next();
            if (lease.until > level.getGameTime() && level.getEntity(lease.wielder) instanceof LivingEntity caster
                    && caster.isAlive() && InversionRegion.permitsAmatsu(caster, 2)
                    && InversionRegion.permitsAmatsu(field, 2) && RuntimeLaws.owns(caster)) {
                controller = caster;
            } else it.remove();
        }
        if (controller == null) claims.remove(field);
        return controller;
    }
    static boolean challenge(LivingEntity caster, LivingEntity incumbent) {
        return incumbent != caster && !caster.isAlliedTo(incumbent) && winsContest(caster, incumbent);
    }
    static boolean winsContest(LivingEntity caster, LivingEntity incumbent) {
        var opposing = SkillAPI.getSkillsFrom(incumbent).getSkill(TensuraAnother.AMATSU.get());
        double attack = score(caster) + Rules.specialization();
        double defense = score(incumbent) + (opposing.isPresent() ? 1.5 : 0);
        return attack > defense;
    }
    private static double score(LivingEntity e) {
        var skill = SkillAPI.getSkillsFrom(e).getSkill(TensuraAnother.AMATSU.get());
        return Math.log10(1 + Math.max(0,TensuraStorages.getExistenceFrom(e).getEP())) * .25
            + skill.map(i -> i.isMastered(e) ? 2.0 : 1.0).orElse(0.0);
    }
    static boolean supported(BarrierEntity field) {
        return usesControllerForAllOwnerReads(field) || usesControllerForCombat(field);
    }

    public static boolean usesControllerForAllOwnerReads(BarrierEntity field) {
        var type = field.getClass();
        return type == HealingRainEntity.class || type == HolyFieldEntity.class || type == AcidRainEntity.class;
    }

    private static boolean usesControllerForCombat(BarrierEntity field) {
        return field.getClass() == RangedBarrierEntity.class || field.getClass() == DisintegrationEntity.class;
    }

    public static Entity barrierDamageOwner(BarrierEntity field, Entity original) {
        if (!usesControllerForCombat(field)) return original;
        var control = controller(field, original);
        return control == null ? original : control;
    }

    static boolean available(BarrierEntity field, LivingEntity caster) {
        var owner = field.getOwner();
        owner = barrierDamageOwner(field, owner);
        if (field instanceof HolyFieldEntity && owner instanceof HinataSakaguchiEntity) return false;
        var c = claims.get(field);
        return owner instanceof LivingEntity living && Sakanade.eligible(caster,living) && challenge(caster,living)
            && (c == null || c.active.size() < 8 && c.active.stream().noneMatch(l -> l.wielder.equals(caster.getUUID())));
    }
    static void hijack(BarrierEntity field, LivingEntity caster) {
        var c = claims.computeIfAbsent(field, f -> new Claims(f.getOwner().getUUID(), new ArrayList<>()));
        c.active.add(new Lease(caster.getUUID(), field.level().getGameTime()+200));
    }
    public static boolean permitsClaimedTarget(BarrierEntity field, LivingEntity target) {
        if (!claims.containsKey(field)) return true;
        var owner = barrierDamageOwner(field, field.getOwner());
        // Reading the effective owner can expire the last lease and restore native policy.
        return !claims.containsKey(field) || owner instanceof LivingEntity living
                && InversionRegion.permitsAmatsu(target, 2) && Sakanade.eligible(living, target);
    }

    /** Acid Rain's follow and duplicate-removal checks retain their original native anchor. */
    public static void followNativeAcidRainAnchor(Runnable follow) {
        var previous = acidRainAnchor.get();
        acidRainAnchor.set(true);
        try {
            follow.run();
        } finally {
            if (previous == null) acidRainAnchor.remove();
            else acidRainAnchor.set(previous);
        }
    }

    static void release(LivingEntity caster) {
        claims.values().removeIf(c -> { c.active.removeIf(l -> l.wielder.equals(caster.getUUID())); return c.active.isEmpty(); });
    }
    static void unload(Entity entity) {
        if (entity instanceof BarrierEntity field) claims.remove(field);
        if (entity instanceof LivingEntity owner && !claims.isEmpty()) release(owner);
    }
}
