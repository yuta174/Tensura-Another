package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.vance.tensura_another.Defense;
import com.vance.tensura_another.RuntimeLaws;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.github.hvnbael.trnightmare.ability.skill.ultimate.AsmodeusSkill", remap = false)
abstract class NightmareAsmodeusMixin {
    @WrapOperation(method = "handleMemoryEndRequiem", at = {
            @At(value = "INVOKE", target = "Lio/github/manasmods/tensura/storage/ep/IExistence;setMagicule(D)V"),
            @At(value = "INVOKE", target = "Lio/github/manasmods/tensura/storage/ep/IExistence;setAura(D)V")
    })
    private void blockUncreditedEnergyLoss(IExistence storage, double amount, Operation<Void> original,
            @Local(argsOnly = true, ordinal = 0) LivingEntity caster,
            @Local(argsOnly = true, ordinal = 1) LivingEntity victim) {
        if (!RuntimeLaws.protectsEnergy(victim, caster)) original.call(storage, amount);
    }

    @Inject(method = "handleSeductionHold", at = @At(value = "INVOKE",
            target = "Lio/github/manasmods/tensura/storage/ep/IExistence;setSpiritualHealth(D)V"), cancellable = true)
    private void defendBeforeSpiritualLoss(ManasSkillInstance instance, LivingEntity caster, int tick, int mode,
            CallbackInfoReturnable<Boolean> result, @Local(index = 6) LivingEntity victim,
            @Local(index = 10) double before, @Local(index = 16) double after) {
        // The native charm threshold uses the committed loss. Skip it when the write is vetoed.
        if (Defense.blocksDirectSpiritualLoss(victim, caster, before - after)) result.setReturnValue(true);
    }
}
