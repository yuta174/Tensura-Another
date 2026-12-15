package com.vance.tensura_another.mixin;
import com.vance.tensura_another.StateHistory;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(LivingEntity.class)
abstract class TeleportMixin {
    @WrapMethod(method="randomTeleport")
    private boolean observe(double x,double y,double z,boolean particles,Operation<Boolean> commit) {
        var entity=(LivingEntity)(Object)this;
        var before=entity.position();
        boolean moved=commit.call(x,y,z,particles);
        if(moved) StateHistory.moved(entity,before);
        return moved;
    }
}
