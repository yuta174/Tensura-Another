package com.vance.tensura_another.mixin;
import com.vance.tensura_another.Provenance;
import io.github.manasmods.tensura.ability.skill.unique.ReflectorSkill;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(ReflectorSkill.class)
abstract class EchoMixin {
    @ModifyArg(method="onPressed", at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"),index=0)
    private Entity remember(Entity echo) { Provenance.nativeCast(echo); return echo; }

    @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method="onBeingDamaged",
        at=@At(value="FIELD",target="Lnet/minecraft/world/entity/Entity;invulnerableTime:I",opcode=org.objectweb.asm.Opcodes.PUTFIELD))
    private void resetFrames(Entity victim,int value,com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> apply,
            @com.llamalad7.mixinextras.sugar.Local(argsOnly=true) net.minecraft.world.damagesource.DamageSource parent) {
        if(!Provenance.protects(parent.getDirectEntity(),victim)) apply.call(victim,value);
    }
    @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method="onBeingDamaged",
        at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean counter(Entity victim,net.minecraft.world.damagesource.DamageSource parent,float amount,
            com.llamalad7.mixinextras.injector.wrapoperation.Operation<Boolean> apply) {
        return !Provenance.protects(parent.getDirectEntity(),victim) && apply.call(victim,parent,amount);
    }
}
