package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vance.tensura_another.StateHistory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "io.github.manasmods.tensura_neb.entity.LuminousValentineEntity", remap = false)
abstract class LuminousDisintegrationMixin {
    @WrapOperation(method = "disintegration", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;moveTo(Lnet/minecraft/world/phys/Vec3;)V"))
    private void trackInitialRelocation(LivingEntity target, Vec3 destination, Operation<Void> original) {
        Vec3 before = target.position();
        original.call(target, destination);
        StateHistory.forcedMove(target, (LivingEntity) (Object) this, before);
    }

    @WrapOperation(method = "disintegration", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private boolean trackInitialLock(LivingEntity target, MobEffectInstance effect, Operation<Boolean> original) {
        boolean applied = original.call(target, effect);
        if (applied) StateHistory.applied(target, effect, (LivingEntity) (Object) this);
        return applied;
    }
}
