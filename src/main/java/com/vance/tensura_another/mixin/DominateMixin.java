package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.vance.tensura_another.Defense;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.magic.aspectual.mental.DominateMagic;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DominateMagic.class)
abstract class DominateMixin {
    @WrapOperation(method = "dominate", at = @At(value = "INVOKE",
            target = "Lio/github/manasmods/tensura/util/EnergyHelper;isOutOfEnergy(Lnet/minecraft/world/entity/LivingEntity;Lio/github/manasmods/manascore/skill/api/ManasSkillInstance;I)Z"))
    private static boolean checkPaidDomination(LivingEntity caster, ManasSkillInstance skill, int mode,
            Operation<Boolean> original, @Local(argsOnly = true, ordinal = 1) LivingEntity victim) {
        return original.call(caster, skill, mode) || Defense.blocksOwnershipChange(victim, caster);
    }
}
