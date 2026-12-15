package com.vance.tensura_another.mixin;

import com.vance.tensura_another.TemporalLock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.github.hvnbael.trnightmare.event.TimestopHelper", remap = false)
abstract class NightmareTimeFreezeMixin {
    @Inject(method = "shouldFreezeEntity(Lnet/minecraft/world/entity/Entity;Lcom/github/hvnbael/trnightmare/event/TimestopHandler$TimeStopPulse;)Z",
            at = @At("RETURN"), cancellable = true)
    private static void resistLivingFreeze(Entity target, @Coerce Object pulse, CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ() && target instanceof LivingEntity victim
                && ((TemporalLock) pulse).tensuraAnother$exempts(victim)) result.setReturnValue(false);
    }
}
