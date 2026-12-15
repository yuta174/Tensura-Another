package com.vance.tensura_another.mixin;

import com.vance.tensura_another.Defense;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.github.hvnbael.trnightmare.util.MemorySkillSealHelper", remap = false)
abstract class NightmareMemorySealMixin {
    @Inject(method = "sealSkillInternal", at = @At("HEAD"), cancellable = true)
    private static void defendBeforeSealing(LivingEntity victim, ServerPlayer sealer, ManasSkillInstance skill,
                                           long duration, CallbackInfoReturnable<Boolean> result) {
        if (SkillAPI.getSkillsFrom(victim).getSkill(skill.getSkill()).orElse(null) == skill
                && Defense.blocksSkillTransfer(victim, sealer, true)) result.setReturnValue(false);
    }
}
