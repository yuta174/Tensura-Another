package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vance.tensura_another.Authorities;
import com.vance.tensura_another.StateHistory;
import io.github.manasmods.tensura.entity.magic.barrier.DisintegrationEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DisintegrationEntity.class)
abstract class DisintegrationMixin {
    @WrapOperation(method = "canHitEntity", at = @At(value = "INVOKE",
            target = "Lio/github/manasmods/tensura/entity/magic/barrier/DisintegrationEntity;getOwner()Lnet/minecraft/world/entity/Entity;"))
    private Entity targetController(DisintegrationEntity field, Operation<Entity> original) {
        return Authorities.barrierDamageOwner(field, original.call(field));
    }

    @Inject(method = "canHitEntity", at = @At("RETURN"), cancellable = true)
    private void respectTargetPolicy(Entity target, CallbackInfoReturnable<Boolean> result) {
        var field = (DisintegrationEntity) (Object) this;
        if (result.getReturnValueZ() && target instanceof LivingEntity living
                && !Authorities.permitsClaimedTarget(field, living)) result.setReturnValue(false);
    }

    @WrapOperation(method = "applyEffect", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;teleportTo(DDD)V"))
    private void trackPull(LivingEntity target, double x, double y, double z, Operation<Void> original) {
        var field = (DisintegrationEntity) (Object) this;
        var owner = Authorities.barrierDamageOwner(field, field.getOwner());
        var before = target.position();
        original.call(target, x, y, z);
        if (owner instanceof LivingEntity caster) StateHistory.forcedMove(target, caster, before);
    }

    @WrapOperation(method = "applyEffect", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private boolean trackMovementLock(LivingEntity target, MobEffectInstance effect, Operation<Boolean> original) {
        var field = (DisintegrationEntity) (Object) this;
        var owner = Authorities.barrierDamageOwner(field, field.getOwner());
        boolean applied = original.call(target, effect);
        if (applied) StateHistory.applied(target, effect, owner);
        return applied;
    }
}
