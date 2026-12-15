package com.vance.tensura_another.mixin;

import com.vance.tensura_another.Provenance;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = {
        "com.github.hvnbael.trnightmare.ability.skill.unique.BreakerSkill",
        "com.github.hvnbael.trnightmare.ability.skill.ultimate.AbaddonSkill"
}, remap = false)
abstract class NightmareBouncingBulletMixin {
    @ModifyArg(method = "spawnBullet", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"), index = 0)
    private Entity recognizeReleasedShot(Entity bullet) {
        Provenance.nativeCast(bullet);
        return bullet;
    }
}
