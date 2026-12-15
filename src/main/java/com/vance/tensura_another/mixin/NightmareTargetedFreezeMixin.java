package com.vance.tensura_another.mixin;

import com.vance.tensura_another.Defense;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.github.hvnbael.trnightmare.event.TimestopHandler", remap = false)
abstract class NightmareTargetedFreezeMixin {
    @Inject(method = "addEntityFreeze", at = @At("HEAD"), cancellable = true)
    private static void defendBeforeFreeze(LivingEntity victim, LivingEntity caster, int ticks,
                                            float multiplier, boolean pin, CallbackInfo callback) {
        if (ticks > 0 && Defense.canResistTemporalLock(victim, caster)
                && !NightmareNativeTimeImmunity.tensuraAnother$isImmune(victim, caster.getUUID(), null, false)
                && Defense.payTemporalDefense(victim, caster)) callback.cancel();
    }
}
