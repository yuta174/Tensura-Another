package com.vance.tensura_another;

import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.Skill;
import io.github.manasmods.tensura.util.ObjectSelectionHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public final class Sakanade extends Skill {
    private static final String[] MODES = {"sensory", "cognitive", "linguistic"};
    public Sakanade() { super(SkillType.UNIQUE); }
    @Override public int getModes(ManasSkillInstance i) { return MODES.length; }
    @Override public int nextMode(LivingEntity e, ManasSkillInstance i, int m, boolean reverse) {
        return Math.floorMod(m + (reverse ? -1 : 1), MODES.length);
    }
    @Override public String getModeId(ManasSkillInstance i, int m) { return MODES[m]; }
    @Override public ResourceLocation getSkillIcon() { return TensuraAnother.id("textures/skill/unique/sakanade.png"); }
    @Override public int getMaxMastery() { return 1000; }
    @Override public double getDefaultAcquiringMagiculeCost() { return 60000; }
    @Override public double getMagiculeCost(LivingEntity e, ManasSkillInstance i, int m) { return m == 1 ? 10000 : 5000; }
    @Override public boolean canIgnoreCoolDown(ManasSkillInstance i, LivingEntity e, int m) { return m == 0 && e.isShiftKeyDown(); }

    @Override public void onPressed(ManasSkillInstance i, LivingEntity caster, int slot, int mode) {
        if (!(caster.level() instanceof ServerLevel) || mode < 0 || mode >= MODES.length) return;
        int sub = Math.floorMod(i.getOrCreateTag().getInt("sensory"), 3);
        if (!InversionRegion.permits(caster,this,mode)) return;
        if (caster.isShiftKeyDown()) {
            if (mode == 0) {
                sub = (sub + 1) % 3;
                i.getOrCreateTag().putInt("sensory", sub);
                i.markDirty();
                if (caster instanceof Player p) p.displayClientMessage(Component.translatable("tensura_another.sensory." + sub), true);
            }
            return;
        }
        LivingEntity target = ObjectSelectionHelper.getTargetingEntity(LivingEntity.class, caster,
                i.isMastered(caster) ? 40 : 20, 0.75, false, true, false);
        if (!eligible(caster, target) || !InversionRegion.permits(target,this,mode) || (mode == 1 && !(target instanceof Mob)) || (mode == 2 && !(target instanceof Player))) {
            if (caster instanceof Player p) p.displayClientMessage(Component.translatable("tensura.targeting.not_targeted"), true);
            return;
        }
        if (mode == 1 && Progression.oppose(i,caster,target)) return;
        var effect = switch (mode) { case 0 -> TensuraAnother.SENSE; case 1 -> TensuraAnother.COGNITION; default -> TensuraAnother.LANGUAGE; };
        var change = new MobEffectInstance(effect, mode == 0 ? 60 : 100, mode == 0 ? sub : 0);
        if (target.hasEffect(effect) || !target.canBeAffected(change)) return;
        if (Perception.apply(caster, target, java.util.List.of(change), getMagiculeCost(caster, i, mode), applied -> {
            if (mode == 1 && target instanceof Mob mob) mob.setTarget(null);
        })) {
            InversionCue.emit(InversionCue.Art.SAKANADE,target,0);
            i.addMasteryPoint(caster);
            i.setCoolDown(mode == 0 ? 3 : 5, mode);
        }
    }

    static boolean eligible(LivingEntity caster, LivingEntity target) {
        if (target == null || target == caster || Rules.ally(caster,target) || !target.isAlive() || target.isSpectator()) return false;
        if (target instanceof ServerPlayer p) return !p.getAbilities().invulnerable && (!(caster instanceof Player a) || a.canHarmPlayer(p)) && p.server.isPvpAllowed();
        return true;
    }
}
