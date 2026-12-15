package com.vance.tensura_another.mixin;

import com.vance.tensura_another.EffectRevision;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectInstance.class)
abstract class EffectRevisionMixin implements EffectRevision {
    @Shadow private MobEffectInstance hiddenEffect;
    @Unique private boolean tensuraAnother$merged;

    @Inject(method = "update", at = @At("RETURN"))
    private void noteMerge(MobEffectInstance incoming, CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ() || hiddenEffect != null) tensuraAnother$merged = true;
    }

    @Override
    public boolean tensuraAnother$wasMerged() {
        return tensuraAnother$merged || hiddenEffect != null;
    }
}
