package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vance.tensura_another.Provenance;
import io.github.manasmods.tensura.entity.magic.field.MagicExplosion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MagicExplosion.class)
abstract class MagicExplosionMixin {
    @Inject(method="canHitEntity",at=@At("HEAD"),cancellable=true)
    private void exemptTarget(Entity target,CallbackInfoReturnable<Boolean> result) {
        if(Provenance.protects((Entity)(Object)this,target)) result.setReturnValue(false);
    }

    @WrapOperation(method="hitTarget",at=@At(value="INVOKE",target="Lio/github/manasmods/tensura/storage/effect/EffectStorage;setCameraShake(Lnet/minecraft/world/entity/Entity;DFI)V"))
    private void exemptShake(Entity field,double radius,float strength,int ticks,Operation<Void> original) {
        // The native entity overload delegates to this overload with a null recipient predicate.
        io.github.manasmods.tensura.storage.effect.EffectStorage.setCameraShake(field.level(),field.position(),radius,strength,ticks,
            player->!Provenance.protects(field,player));
    }

    @WrapOperation(method="hitTarget",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerPlayer;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private boolean exemptFlash(ServerPlayer player,MobEffectInstance effect,Operation<Boolean> apply) {
        return !Provenance.protects((Entity)(Object)this,player) && apply.call(player,effect);
    }
}
