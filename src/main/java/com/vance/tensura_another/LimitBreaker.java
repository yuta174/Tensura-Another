package com.vance.tensura_another;

import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.util.ObjectSelectionHelper;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = TensuraAnother.ID)
public final class LimitBreaker extends Skill {
    private static final int ANALYSIS = 0;
    private static final Map<LivingEntity, Focus> FOCUS = Collections.synchronizedMap(new WeakHashMap<>());

    public LimitBreaker() {
        super(SkillType.UNIQUE);
    }

    @Override public String getModeId(ManasSkillInstance instance, int mode) {
        return "combat_analysis";
    }

    @Override public ResourceLocation getSkillIcon() {
        return TensuraAnother.id("textures/skill/unique/limit_breaker.png");
    }

    @Override public int getMaxMastery() {
        return 1000;
    }

    @Override public boolean checkAcquiringRequirement(Player player, double newEP) {
        return false;
    }

    @Override public double getMagiculeCost(LivingEntity caster, ManasSkillInstance instance, int mode) {
        return 5000;
    }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity caster, int slot, int mode) {
        if (!(caster.level() instanceof ServerLevel level) || mode != ANALYSIS
                || !InversionRegion.permits(caster, this, ANALYSIS)) return;
        LivingEntity target = ObjectSelectionHelper.getTargetingEntity(
                LivingEntity.class, caster, 24, 0.75, false, true, false);
        if (!Sakanade.eligible(caster, target) || !InversionRegion.permits(target, this, ANALYSIS)) {
            tell(caster, "tensura.targeting.not_targeted");
            return;
        }
        if (isOutOfEnergy(caster, instance, mode, 1)) return;

        int seconds = instance.isMastered(caster) ? 15 : 12;
        FOCUS.put(caster, new Focus(new WeakReference<>(instance), target.getUUID(), level.dimension(),
                level.getGameTime() + seconds * 20L, null, 0));
        instance.setCoolDown(20, mode);
        tell(caster, "tensura_another.limit_breaker.focus", target.getDisplayName(),
                (int) Math.ceil(target.getHealth()), (int) Math.ceil(target.getMaxHealth()), seconds);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void reduceDamage(LivingDamageEvent.Pre event) {
        if (!(event.getNewDamage() > 0) || !Float.isFinite(event.getNewDamage())) return;
        Focus focus = activeFocus(event.getEntity(), event.getSource());
        if (focus != null && event.getSource().typeHolder().equals(focus.observedType())) {
            event.setNewDamage(event.getNewDamage() * (1.0F - focus.hits() * 0.10F));
        }
    }

    @SubscribeEvent
    public static void observeDamage(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (!victim.isAlive() || !(event.getNewDamage() > 0) || !Float.isFinite(event.getNewDamage())) return;
        Focus focus = activeFocus(victim, event.getSource());
        if (focus == null) return;

        Holder<DamageType> type = event.getSource().typeHolder();
        var instance = focus.instance().get();
        if (instance == null) return;
        int previousHits = type.equals(focus.observedType()) ? focus.hits() : 0;
        int cap = instance.isMastered(victim) ? 4 : 3;
        int hits = Math.min(previousHits + 1, cap);
        if (hits != previousHits) {
            FOCUS.put(victim, new Focus(focus.instance(), focus.target(), focus.dimension(), focus.expiresAt(), type, hits));
            tell(victim, "tensura_another.limit_breaker.adaptation", hits * 10);
        }
    }

    private static Focus activeFocus(LivingEntity victim, DamageSource source) {
        if (!(victim.level() instanceof ServerLevel level)) return null;
        Focus focus = FOCUS.get(victim);
        if (focus == null) return null;
        var instance = focus.instance().get();
        var skill = TensuraAnother.LIMIT_BREAKER.get();
        if (level.getGameTime() >= focus.expiresAt() || !level.dimension().equals(focus.dimension())
                || instance == null || SkillAPI.getSkillsFrom(victim).getSkill(skill).orElse(null) != instance) {
            FOCUS.remove(victim);
            return null;
        }
        if (!(source.getEntity() instanceof LivingEntity attacker) || !attacker.getUUID().equals(focus.target())
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypeTags.IS_EXPLOSION)
                || !Sakanade.eligible(victim, attacker) || !InversionRegion.permits(victim, skill, ANALYSIS)
                || !InversionRegion.permits(attacker, skill, ANALYSIS)) return null;
        return source.getDirectEntity() == attacker
                || source.getDirectEntity() instanceof Projectile && source.is(DamageTypeTags.IS_PROJECTILE)
                ? focus : null;
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        FOCUS.remove(event.getEntity());
    }

    @SubscribeEvent
    public static void dimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        FOCUS.remove(event.getEntity());
    }

    private static void tell(LivingEntity entity, String key, Object... args) {
        if (entity instanceof ServerPlayer player) player.displayClientMessage(Component.translatable(key, args), true);
    }

    private record Focus(WeakReference<ManasSkillInstance> instance, UUID target, ResourceKey<Level> dimension,
                         long expiresAt, Holder<DamageType> observedType, int hits) {}
}
