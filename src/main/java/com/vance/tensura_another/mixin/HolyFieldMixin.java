package com.vance.tensura_another.mixin;

import com.vance.tensura_another.Authorities;
import io.github.manasmods.tensura.entity.magic.barrier.HolyFieldEntity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HolyFieldEntity.class)
abstract class HolyFieldMixin {
    @Inject(method = "applyEffect", at = @At("HEAD"), cancellable = true)
    private void respectClaimantPermissions(LivingEntity target, CallbackInfo callback) {
        if (!Authorities.permitsClaimedTarget((HolyFieldEntity) (Object) this, target)) callback.cancel();
    }
}
