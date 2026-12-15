package com.vance.tensura_another.mixin;
import com.vance.tensura_another.HealthHistory;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
@Mixin(net.minecraft.world.entity.player.Player.class)
abstract class PlayerHealthMixin {
    @WrapOperation(method="actuallyHurt",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/player/Player;setHealth(F)V"))
    private void loss(net.minecraft.world.entity.player.Player e,float value,Operation<Void> commit) {
        float before=e.getHealth(); commit.call(e,value);
        HealthHistory.record(e,before-e.getHealth());
    }
}
