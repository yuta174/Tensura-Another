package com.vance.tensura_another;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.skill.api.*;
import io.github.manasmods.tensura.event.TensuraSkillEvents;
import io.github.manasmods.tensura.event.TensuraEntityEvents;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.world.damagesource.DamageSource;
import io.github.manasmods.tensura.registry.effect.TensuraMobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.minecraft.tags.DamageTypeTags;

@EventBusSubscriber(modid=TensuraAnother.ID)
public final class Defense {
    enum Preference { ABSOLUTE_DEFENSE,EFFICIENT,RETALIATION,MANUAL }
    static Preference preference(ManasSkillInstance i) {
        return Preference.values()[Math.floorMod(i.getTag()==null ? 0 : i.getTag().getInt("preference"),4)];
    }
    static boolean responds(LivingEntity e,Entity source,double cost) {
        if (!(e.level() instanceof ServerLevel) || !(source instanceof LivingEntity other) || !Sakanade.eligible(e,other)) return false;
        var i=SkillAPI.getSkillsFrom(e).getSkill(TensuraAnother.AMATSU.get()).orElse(null);
        return i!=null && preference(i)!=Preference.MANUAL && Authorities.challenge(e,other) && Amatsu.pay(e,cost);
    }
    public static boolean interruptConsumption(LivingEntity e,Entity source) { return responds(e,source,50000); }
    public static boolean interruptPredation(LivingEntity e,Entity source) { return responds(e,source,25000); }
    public static boolean blocksSuppression(LivingEntity victim, LivingEntity caster) {
        return InversionRegion.permitsAmatsu(victim, 2) && responds(victim, caster, 25_000);
    }

    public static boolean blocksOwnershipChange(LivingEntity victim, LivingEntity caster) {
        return ownershipChange(victim, caster, 25_000).isFalse();
    }

    public static boolean blocksSoulHarvest(LivingEntity victim, DamageSource damage) {
        if (!(victim.level() instanceof ServerLevel level) || !(damage.getEntity() instanceof ServerPlayer caster)
                || caster == victim) return false;
        if (victim instanceof ServerPlayer && (!level.getServer().isPvpAllowed() || forbidsPlayerConflict(victim, caster))
                || Provenance.protects(Provenance.carrier(damage), victim)) return true;
        return blocksOwnedSoulLoss(victim, caster, true);
    }

    private static boolean blocksOwnedSoulLoss(LivingEntity victim, LivingEntity caster, boolean lethal) {
        if (!InversionRegion.permitsAmatsu(victim, 4) || Rules.EXEMPT.get().contains(caster.getStringUUID())
                || caster instanceof ServerPlayer player && player.getAbilities().invulnerable
                || caster.isSpectator()) return false;
        var skill = SkillAPI.getSkillsFrom(victim).getSkill(TensuraAnother.AMATSU.get()).orElse(null);
        if (skill == null) return false;
        Preference selected = preference(skill);
        // Ownership does not waive a subordinate's defense against an explicit soul attack.
        return selected != Preference.MANUAL && (lethal || selected != Preference.EFFICIENT)
                && Authorities.winsContest(victim, caster) && Amatsu.pay(victim, 50_000);
    }

    public static boolean blocksSoulExecution(LivingEntity victim, DamageSource damage) {
        if (!(victim.level() instanceof ServerLevel level) || !(damage.getEntity() instanceof LivingEntity caster)
                || caster == victim) return false;
        return victim instanceof ServerPlayer && caster instanceof ServerPlayer
                && (!level.getServer().isPvpAllowed() || forbidsPlayerConflict(victim, caster))
                || Provenance.protects(Provenance.carrier(damage), victim)
                || InversionRegion.permitsAmatsu(victim, 4) && interruptConsumption(victim, caster);
    }

    public static boolean canResistTemporalLock(LivingEntity victim, LivingEntity caster) {
        if (!(victim.level() instanceof ServerLevel) || caster == null || !Sakanade.eligible(victim, caster)
                || !InversionRegion.permitsAmatsu(victim, 2)) return false;
        var skill = SkillAPI.getSkillsFrom(victim).getSkill(TensuraAnother.AMATSU.get()).orElse(null);
        return skill != null && preference(skill) != Preference.MANUAL;
    }

    public static boolean payTemporalDefense(LivingEntity victim, LivingEntity caster) {
        return Authorities.challenge(victim, caster) && Amatsu.pay(victim, 25_000);
    }

    /** Compatibility for native writers that bypass the spiritual hurt event. */
    public static boolean blocksDirectSpiritualLoss(LivingEntity victim, LivingEntity origin, double loss) {
        return loss > 0 && loss <= Float.MAX_VALUE && spiritualHurt(victim, origin, (float) loss, null).isFalse();
    }

    public static boolean blocksDirectSoulAttack(LivingEntity victim, LivingEntity caster, double loss,
            boolean lethal, boolean subordinate) {
        if (!(victim.level() instanceof ServerLevel level) || victim == caster) return false;
        if (victim instanceof ServerPlayer && caster instanceof ServerPlayer
                && (!level.getServer().isPvpAllowed() || forbidsPlayerConflict(victim, caster))
                || Provenance.protects(caster, victim)) return true;
        if (subordinate) return blocksOwnedSoulLoss(victim, caster, lethal);
        return lethal ? InversionRegion.permitsAmatsu(victim, 4) && interruptConsumption(victim, caster)
                : blocksDirectSpiritualLoss(victim, caster, loss);
    }

    private static EventResult spiritualHurt(LivingEntity victim, Entity origin, float damage, DamageSource attack) {
        if (!(victim.level() instanceof ServerLevel) || !(damage > 0) || !Float.isFinite(damage)) return EventResult.pass();
        if (Provenance.protects(origin,victim) || attack != null && Provenance.protects(Provenance.carrier(attack),victim))
            return EventResult.interruptFalse();
        var skill = SkillAPI.getSkillsFrom(victim).getSkill(TensuraAnother.AMATSU.get()).orElse(null);
        if (skill == null || !InversionRegion.permitsAmatsu(victim,4)) return EventResult.pass();
        if (preference(skill) == Preference.EFFICIENT && damage < TensuraStorages.getExistenceFrom(victim).getSpiritualHealth())
            return EventResult.pass();
        return responds(victim,origin,50000) ? EventResult.interruptFalse() : EventResult.pass();
    }
    private static boolean forbidsPlayerConflict(Entity victim, Entity source) {
        return victim instanceof ServerPlayer target && source instanceof ServerPlayer caster
            && target != caster && !caster.canHarmPlayer(target);
    }

    /**
     * Ask once before a hostile transfer changes either inventory. Writers that already dispatch
     * Tensura's SKILL_PLUNDER event use the registered listener instead.
     * A true decision leaves both inventories untouched. The caller owns the transfer on false.
     */
    public static boolean blocksSkillTransfer(LivingEntity victim, Entity source, boolean removesOriginal) {
        if (!(victim.level() instanceof ServerLevel)) return false;
        return removesOriginal && forbidsPlayerConflict(victim, source)
                || Provenance.protects(source, victim)
                || InversionRegion.permitsAmatsu(victim, 2) && responds(victim, source, 25000);
    }

    static void register() {
        TensuraEntityEvents.POSSESSION_EVENT.register((victim, source) -> ownershipChange(victim, source, 50_000));
        TensuraEntityEvents.SPIRITUAL_HURT_EVENT.register((victim, origin, raw, resistance, damage, source) ->
            spiritualHurt(victim,origin,damage.get(),source.get()));
        TensuraSkillEvents.SKILL_PLUNDER.register((victim, source, steal, skill) ->
                victim instanceof LivingEntity target && blocksSkillTransfer(target, source, steal)
                        ? EventResult.interruptFalse() : EventResult.pass());
    }
    private static EventResult ownershipChange(LivingEntity victim, Entity source, double cost) {
        if (!(victim.level() instanceof ServerLevel)) return EventResult.pass();
        if (forbidsPlayerConflict(victim, source) || Provenance.protects(source, victim)
                || InversionRegion.permitsAmatsu(victim, 2) && responds(victim, source, cost))
            return EventResult.interruptFalse();
        return EventResult.pass();
    }
    @SubscribeEvent public static void debuffs(MobEffectEvent.Applicable ev) {
        var e=ev.getEntity();
        if(e.level().isClientSide || ev.getResult()==MobEffectEvent.Applicable.Result.DO_NOT_APPLY) return;
        var effect=ev.getEffectInstance().getEffect();
        boolean sourced=Provenance.protects(ev.getEffectSource(),e) && effect.value().getCategory()==net.minecraft.world.effect.MobEffectCategory.HARMFUL;
        boolean perception=effect.equals(TensuraAnother.SENSE) || effect.equals(TensuraAnother.COGNITION) || effect.equals(TensuraAnother.LANGUAGE);
        boolean seal=effect.equals(TensuraMobEffects.getReference(TensuraMobEffects.INFINITE_IMPRISONMENT)) ||
            effect.equals(TensuraMobEffects.getReference(TensuraMobEffects.SPATIAL_BLOCKADE)) ||
            effect.equals(TensuraMobEffects.getReference(TensuraMobEffects.MIND_CONTROL)) || effect.equals(TensuraMobEffects.getReference(TensuraMobEffects.SOUL_DRAIN));
        if(sourced || perception && RuntimeLaws.owns(e) || seal && InversionRegion.permitsAmatsu(e,2) && responds(e,ev.getEffectSource(),25000))
            ev.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }
    @SubscribeEvent public static void explosion(ExplosionEvent.Detonate ev) {
        var attack=((com.vance.tensura_another.mixin.ExplosionDamageAccess)ev.getExplosion()).tensuraAnother$damageSource();
        var source=Provenance.carrier(attack);
        if(source!=null && !ev.getLevel().isClientSide) ev.getAffectedEntities().removeIf(v->Provenance.protects(source,v));
    }
    @SubscribeEvent public static void emergency(LivingDamageEvent.Pre ev) {
        var e=ev.getEntity();
        if(e.level().isClientSide || !Float.isFinite(ev.getNewDamage()) || ev.getNewDamage()<e.getHealth()
            || ev.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !InversionRegion.permitsAmatsu(e,4)) return;
        var i=SkillAPI.getSkillsFrom(e).getSkill(TensuraAnother.AMATSU.get()).orElse(null);
        if(i==null || preference(i)==Preference.MANUAL || i.getOrCreateTag().getLong("emergencyUntil")>e.level().getGameTime()
            || !Amatsu.pay(e,500000)) return;
        i.getOrCreateTag().putLong("emergencyUntil",e.level().getGameTime()+2400); i.markDirty();
        ev.setNewDamage(0);
        Amatsu.tell(e,"emergency");
    }
}
