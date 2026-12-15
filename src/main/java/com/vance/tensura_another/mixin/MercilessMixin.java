package com.vance.tensura_another.mixin;
import com.vance.tensura_another.Defense;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import io.github.manasmods.tensura.ability.skill.unique.MercilessSkill;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(MercilessSkill.class)
abstract class MercilessMixin {
    @WrapOperation(method="onHeld",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean opposeConsumption(LivingEntity target,DamageSource source,float amount,Operation<Boolean> apply) {
        return !Defense.interruptConsumption(target,source.getEntity()) && apply.call(target,source,amount);
    }
}
