package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vance.tensura_another.StateHistory;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.unique.SuppressorSkill;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SuppressorSkill.class)
abstract class SuppressorMixin {
    @WrapOperation(method = "onPressed", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;teleportTo(DDD)V"))
    private void observeForcedSwap(Entity target, double x, double y, double z, Operation<Void> teleport,
                                   ManasSkillInstance skill, LivingEntity caster, int slot, int mode) {
        var before = target.position();
        teleport.call(target, x, y, z);
        if (target instanceof LivingEntity living) StateHistory.forcedMove(living, caster, before);
    }
}
