package com.vance.tensura_another.mixin;

import com.vance.tensura_another.StateHistory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class CausalEffectMixin {
    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At(value = "INVOKE", target = "Lnet/neoforged/bus/api/IEventBus;post(Lnet/neoforged/bus/api/Event;)Lnet/neoforged/bus/api/Event;",
                    shift = At.Shift.AFTER), cancellable = true)
    private void guardSealTransfer(MobEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> result) {
        if (!StateHistory.allowsSealApplication((LivingEntity) (Object) this, effect)) result.setReturnValue(false);
    }

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
        at = @At("RETURN"))
    private void tensuraAnother$observe(MobEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ()) StateHistory.applied((LivingEntity)(Object)this, effect, source);
    }
}
