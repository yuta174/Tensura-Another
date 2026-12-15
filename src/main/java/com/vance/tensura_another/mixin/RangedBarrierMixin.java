package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vance.tensura_another.Authorities;
import io.github.manasmods.tensura.entity.magic.barrier.RangedBarrierEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RangedBarrierEntity.class)
abstract class RangedBarrierMixin {
    @WrapOperation(method = {"getPhysicalResistances", "hurt"}, at = @At(value = "INVOKE",
            target = "Lio/github/manasmods/tensura/entity/magic/barrier/RangedBarrierEntity;getOwner()Lnet/minecraft/world/entity/Entity;"))
    private Entity leasedDefenseController(RangedBarrierEntity field, Operation<Entity> original) {
        return Authorities.barrierDamageOwner(field, original.call(field));
    }
}
