package com.vance.tensura_another.mixin;
import com.vance.tensura_another.Provenance;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.world.entity.projectile.ThrownPotion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(ThrownPotion.class)
abstract class PotionMixin {
    @ModifyArg(method="makeAreaOfEffectCloud", at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"), index=0)
    private Entity inherit(Entity cloud) {
        Provenance.child((ThrownPotion)(Object)this, cloud);
        return cloud;
    }
    @WrapOperation(method="applySplash",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean debuff(LivingEntity victim, MobEffectInstance effect, Entity source, Operation<Boolean> commit) {
        if (effect.getEffect().value().getCategory()==MobEffectCategory.HARMFUL && Provenance.protects((Entity)(Object)this,victim)) return false;
        return commit.call(victim,effect,source);
    }
    @WrapOperation(method="applySplash",at=@At(value="INVOKE",target="Lnet/minecraft/world/effect/MobEffect;applyInstantenousEffect(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/LivingEntity;ID)V"))
    private void instant(MobEffect effect, Entity direct, Entity owner, LivingEntity victim, int amplifier, double strength, Operation<Void> commit) {
        if (!Provenance.blocksInstantPotion((Entity)(Object)this, effect, victim)) {
            commit.call(effect, direct, owner, victim, amplifier, strength);
        }
    }
}
