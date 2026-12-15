package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vance.tensura_another.Authorities;
import io.github.manasmods.tensura.entity.TensuraProjectile;
import io.github.manasmods.tensura.entity.magic.barrier.BarrierEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TensuraProjectile.class)
abstract class DomainDamageSourceMixin {
    @WrapOperation(method = "getDamageSource(Lnet/minecraft/resources/ResourceKey;F)Lnet/minecraft/world/damagesource/DamageSource;",
            at = @At(value = "INVOKE",
                    target = "Lio/github/manasmods/tensura/entity/TensuraProjectile;getOwner()Lnet/minecraft/world/entity/Entity;"))
    private Entity damageController(TensuraProjectile projectile, Operation<Entity> original) {
        Entity owner = original.call(projectile);
        return projectile instanceof BarrierEntity field ? Authorities.barrierDamageOwner(field, owner) : owner;
    }
}
