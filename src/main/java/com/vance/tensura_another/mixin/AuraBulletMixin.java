package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vance.tensura_another.Provenance;
import io.github.manasmods.tensura.entity.projectile.magic.AuraBulletProjectile;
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

@Mixin(AuraBulletProjectile.class)
abstract class AuraBulletMixin {
    @WrapOperation(method = "shakeScreenOnExplosion", at = @At(value = "INVOKE",
            target = "Lio/github/manasmods/tensura/storage/effect/EffectStorage;setCameraShake(Lnet/minecraft/world/entity/Entity;DFI)V"))
    private void exemptShake(Entity bullet, double radius, float strength, int ticks, Operation<Void> original) {
        if (bullet.level().isClientSide) {
            original.call(bullet, radius, strength, ticks);
            return;
        }
        EffectStorage.setCameraShake(bullet.level(), bullet.position(), radius, strength, ticks,
                player -> !Provenance.protects(bullet, player));
    }

    @WrapOperation(method = "explode", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/level/Explosion;"))
    private Explosion linkExplosion(Level level, Entity owner, DamageSource source, ExplosionDamageCalculator calculator,
                                    double x, double y, double z, float radius, boolean burns, Level.ExplosionInteraction interaction,
                                    ParticleOptions small, ParticleOptions large, Holder<SoundEvent> sound, Operation<Explosion> explode) {
        var bullet = (AuraBulletProjectile) (Object) this;
        if (level.isClientSide) return explode.call(level, owner, source, calculator, x, y, z, radius, burns, interaction, small, large, sound);
        return Provenance.withCarrier(source, bullet,
                () -> explode.call(level, owner, source, calculator, x, y, z, radius, burns, interaction, small, large, sound));
    }
}
