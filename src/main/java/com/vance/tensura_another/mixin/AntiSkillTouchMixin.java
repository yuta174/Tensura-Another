package com.vance.tensura_another.mixin;

import com.vance.tensura_another.Defense;
import io.github.manasmods.manascore.network.api.util.Changeable;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.ability.skill.unique.AntiSkill;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AntiSkill.class)
abstract class AntiSkillTouchMixin {
    @Inject(method = "onTouchEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"),
            cancellable = true)
    private void resistSuppression(ManasSkillInstance skill, LivingEntity caster, LivingEntity victim,
            DamageSource source, Changeable<Float> damage, CallbackInfoReturnable<Boolean> result) {
        if (Defense.blocksSuppression(victim, caster)) result.setReturnValue(true);
    }
}
