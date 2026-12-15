package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vance.tensura_another.RainHealing;
import io.github.manasmods.tensura.entity.magic.barrier.HealingRainEntity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HealingRainEntity.class)
abstract class RainHealingMixin {
    @WrapOperation(method="dealDamage", at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;heal(F)V"))
    private void withField(LivingEntity target, float amount, Operation<Void> heal) {
        RainHealing.deliver((HealingRainEntity)(Object)this, target, () -> heal.call(target, amount));
    }
}
