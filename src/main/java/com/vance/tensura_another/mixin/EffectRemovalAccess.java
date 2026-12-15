package com.vance.tensura_another.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface EffectRemovalAccess {
    @Invoker("onEffectRemoved")
    void tensuraAnother$finishRemoval(MobEffectInstance effect);
}
