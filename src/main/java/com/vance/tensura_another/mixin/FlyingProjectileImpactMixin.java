package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.vance.tensura_another.RuntimeLaws;
import io.github.manasmods.tensura.entity.projectile.TensuraFlyingProjectile;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TensuraFlyingProjectile.class)
abstract class FlyingProjectileImpactMixin {
    @Inject(method = "tickHandler", at = @At(value = "INVOKE",
            target = "Lio/github/manasmods/tensura/entity/projectile/TensuraFlyingProjectile;onHitEntity(Lnet/minecraft/world/phys/EntityHitResult;Lio/github/manasmods/manascore/skill/api/EntityEvents$ProjectileHitResult;)V"),
            cancellable = true)
    private void resolveAmatsuContact(CallbackInfo callback, @Local EntityHitResult hit) {
        var projectile = (TensuraFlyingProjectile) (Object) this;
        if (hit.getEntity() instanceof LivingEntity victim && RuntimeLaws.interceptContact(projectile, victim)) {
            // The remaining candidates and block trace belong to the incoming trajectory.
            callback.cancel();
        }
    }
}
