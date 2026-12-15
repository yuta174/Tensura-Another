package com.vance.tensura_another.mixin;
import com.vance.tensura_another.Authorities;
import io.github.manasmods.tensura.entity.magic.barrier.BarrierEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Projectile.class)
abstract class ControllerMixin {
    @Inject(method="getOwner", at=@At("RETURN"), cancellable=true)
    private void controller(CallbackInfoReturnable<Entity> result) {
        if ((Object)this instanceof BarrierEntity field && !field.level().isClientSide && Authorities.usesControllerForAllOwnerReads(field)) {
            var override = Authorities.controller(field, result.getReturnValue());
            if (override != null) result.setReturnValue(override);
        }
    }
}
