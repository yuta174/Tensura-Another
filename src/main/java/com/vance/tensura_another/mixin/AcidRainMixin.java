package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.vance.tensura_another.Authorities;
import io.github.manasmods.tensura.entity.magic.barrier.AcidRainEntity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AcidRainEntity.class)
abstract class AcidRainMixin {
    @WrapMethod(method = "applyFollowOwner")
    private void followOriginalAnchor(Operation<Void> follow) {
        Authorities.followNativeAcidRainAnchor(() -> follow.call());
    }

    @Inject(method = "applyEffect", at = @At("HEAD"), cancellable = true)
    private void respectClaimantPermissions(LivingEntity target, CallbackInfo callback) {
        if (!Authorities.permitsClaimedTarget((AcidRainEntity) (Object) this, target)) callback.cancel();
    }
}
