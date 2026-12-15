package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vance.tensura_another.Provenance;
import io.github.manasmods.tensura.ability.battlewill.projectile.MagicBulletArt;
import io.github.manasmods.tensura.ability.battlewill.projectile.MaximumMagicBulletArt;
import io.github.manasmods.tensura.entity.projectile.magic.AuraBulletProjectile;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({MagicBulletArt.class, MaximumMagicBulletArt.class})
abstract class AuraBulletCastMixin {
    @WrapOperation(method = "shootBullet", at = @At(value = "INVOKE",
            target = "Lio/github/manasmods/tensura/entity/projectile/magic/AuraBulletProjectile;shootFromRot(Lnet/minecraft/world/phys/Vec3;)V"))
    private void markReleasedBullet(AuraBulletProjectile bullet, Vec3 direction, Operation<Void> shoot) {
        shoot.call(bullet, direction);
        Provenance.nativeCast(bullet);
    }
}
