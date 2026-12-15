package com.vance.tensura_another.mixin;
import com.vance.tensura_another.Provenance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(EndCrystal.class)
abstract class CrystalMixin {
    @Inject(method="hurt",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;)Lnet/minecraft/world/level/Explosion;"))
    private void detonation(DamageSource attack,float amount,CallbackInfoReturnable<Boolean> callback) {
        if(attack.getDirectEntity()!=null) Provenance.child(attack.getDirectEntity(),(EndCrystal)(Object)this);
    }
}
