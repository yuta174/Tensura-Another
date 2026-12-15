package com.vance.tensura_another.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Explosion.class)
public interface ExplosionDamageAccess {
    @Accessor("damageSource")
    DamageSource tensuraAnother$damageSource();
}
