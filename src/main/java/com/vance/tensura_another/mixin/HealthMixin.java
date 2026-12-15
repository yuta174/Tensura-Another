package com.vance.tensura_another.mixin;
import com.vance.tensura_another.RainHealing;
import com.vance.tensura_another.RuntimeLaws;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.manasmods.tensura.entity.magic.barrier.HealingRainEntity;
import com.vance.tensura_another.HealthHistory;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
@Mixin(LivingEntity.class)
abstract class HealthMixin {
    @WrapOperation(method="actuallyHurt",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V"))
    private void loss(LivingEntity e,float value,Operation<Void> commit) {
        float before=e.getHealth(); commit.call(e,value);
        HealthHistory.record(e,before-e.getHealth());
    }
    @Inject(method="heal",at=@At("HEAD"))
    private void captureRain(float amount, CallbackInfo ci,
            @Share("rain") LocalRef<HealingRainEntity> invocation) {
        invocation.set(RainHealing.take((LivingEntity)(Object)this));
    }

    @WrapOperation(method="heal",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V"))
    private void healing(LivingEntity e,float value,Operation<Void> commit,
            @Share("rain") LocalRef<HealingRainEntity> invocation) {
        var rain = invocation.get();
        if (rain != null && RuntimeLaws.reverseRainHeal(rain, e, value)) return;
        float before=e.getHealth(); commit.call(e,value);
        HealthHistory.healed(e,e.getHealth()-before);
    }
}
