package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vance.tensura_another.Provenance;
import io.github.manasmods.tensura.entity.projectile.TensuraFlyingProjectile;
import io.github.manasmods.tensura.entity.projectile.magic.AuraBulletProjectile;
import io.github.manasmods.tensura.entity.projectile.magic.FireBallProjectile;
import io.github.manasmods.tensura.storage.effect.EffectStorage;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TensuraFlyingProjectile.class)
abstract class NativeFireBallMixin {
    @Inject(method="canHitEntity", at=@At("HEAD"), cancellable=true)
    private void exemptContact(Entity target, CallbackInfoReturnable<Boolean> result) {
        var projectile = (TensuraFlyingProjectile) (Object) this;
        if ((projectile instanceof FireBallProjectile || projectile instanceof AuraBulletProjectile)
                && Provenance.protects(projectile,target)) result.setReturnValue(false);
    }

    @WrapOperation(method="shakeScreenOnExplosion", at=@At(value="INVOKE",
        target="Lio/github/manasmods/tensura/storage/effect/EffectStorage;setCameraShake(Lnet/minecraft/world/entity/Entity;DFI)V"))
    private void exemptShake(Entity projectile, double radius, float strength, int ticks, Operation<Void> original) {
        if (projectile instanceof FireBallProjectile ball && !ball.level().isClientSide) {
            EffectStorage.setCameraShake(ball.level(),ball.position(),radius,strength,ticks,player->!Provenance.protects(ball,player));
        } else original.call(projectile,radius,strength,ticks);
    }

    @WrapOperation(method="explode", at=@At(value="INVOKE",
        target="Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/level/Explosion;"))
    private Explosion linkExplosion(Level level, Entity owner, DamageSource source, ExplosionDamageCalculator calculator,
                                    double x, double y, double z, float radius, boolean burns, Level.ExplosionInteraction interaction,
                                    ParticleOptions small, ParticleOptions large, Holder<SoundEvent> sound, Operation<Explosion> explode) {
        if ((Object)this instanceof FireBallProjectile ball && !level.isClientSide) {
            return Provenance.withCarrier(source,ball,()->explode.call(level,owner,source,calculator,x,y,z,radius,burns,interaction,small,large,sound));
        }
        return explode.call(level,owner,source,calculator,x,y,z,radius,burns,interaction,small,large,sound);
    }
}
