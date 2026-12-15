package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.vance.tensura_another.Defense;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "com.github.hvnbael.trnightmare.ability.skill.ultimate.TantalusSkill", remap = false)
abstract class NightmareTantalusMixin {
    @WrapOperation(method = "soulDestruction", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean confirmHarvest(LivingEntity victim, DamageSource source, float damage, Operation<Boolean> original,
            @Local(index = 4) LocalIntRef total, @Local(index = 8) int reward,
            @Share("harvestCommitted") LocalBooleanRef committed) {
        boolean hit = victim.isAlive() && !Defense.blocksSoulHarvest(victim, source)
                && original.call(victim, source, damage);
        committed.set(hit && victim.isDeadOrDying());
        // The native loop already added this target's projected yield.
        if (!committed.get()) total.set(total.get() - reward);
        return hit;
    }

    @WrapOperation(method = "soulDestruction", at = @At(value = "INVOKE",
            target = "Lcom/github/hvnbael/trnightmare/ability/skill/ultimate/TantalusSkill;copyEligibleSkills(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/LivingEntity;)V"))
    private void copyHarvestedSkills(@Coerce Object skill, ServerPlayer caster, LivingEntity victim,
            Operation<Void> original, @Share("harvestCommitted") LocalBooleanRef committed) {
        if (committed.get()) original.call(skill, caster, victim);
    }
}
