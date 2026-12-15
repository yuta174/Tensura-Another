package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vance.tensura_another.StateHistory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "io.github.Memoires.trbeyond.entity.StellarMimicBossEntity", remap = false)
abstract class StellarMimicMixin {
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;teleportTo(DDD)V"), require = 0)
    private void observeForcedPull(LivingEntity target, double x, double y, double z, Operation<Void> teleport) {
        Vec3 before = target.position();
        teleport.call(target, x, y, z);
        tensuraAnother$recordCommittedPull(target, before);
    }

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;teleportTo(DDD)V"), require = 0)
    private void observeCoinDrainPull(Player target, double x, double y, double z, Operation<Void> teleport) {
        Vec3 before = target.position();
        teleport.call(target, x, y, z);
        tensuraAnother$recordCommittedPull(target, before);
    }

    @Unique
    private void tensuraAnother$recordCommittedPull(LivingEntity target, Vec3 before) {
        if (!target.level().isClientSide) StateHistory.forcedMove(target, (LivingEntity) (Object) this, before);
    }
}
