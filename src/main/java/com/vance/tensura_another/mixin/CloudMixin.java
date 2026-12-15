package com.vance.tensura_another.mixin;
import com.vance.tensura_another.Provenance;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
@Mixin(AreaEffectCloud.class)
abstract class CloudMixin {
    @WrapOperation(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean debuff(LivingEntity victim, MobEffectInstance effect, Entity source, Operation<Boolean> commit) {
        if (effect.getEffect().value().getCategory()==MobEffectCategory.HARMFUL && Provenance.protects((Entity)(Object)this,victim)) return false;
        return commit.call(victim,effect,source);
    }
    @WrapOperation(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/world/effect/MobEffect;applyInstantenousEffect(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/LivingEntity;ID)V"))
    private void instant(MobEffect effect, Entity direct, Entity owner, LivingEntity victim, int amplifier, double strength, Operation<Void> commit) {
        if (!Provenance.blocksInstantPotion((Entity)(Object)this, effect, victim)) {
            commit.call(effect, direct, owner, victim, amplifier, strength);
        }
    }
}
