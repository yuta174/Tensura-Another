package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vance.tensura_another.Defense;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.github.hvnbael.trnightmare.ability.skill.ultimate.BeelzebuthSkill", remap = false)
abstract class NightmareSoulStealMixin {
    @WrapOperation(method = "soulSteal", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean resistExecution(LivingEntity victim, DamageSource source, float damage, Operation<Boolean> original) {
        return !Defense.blocksSoulExecution(victim, source) && original.call(victim, source, damage);
    }
}
