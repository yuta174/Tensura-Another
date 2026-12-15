package com.vance.tensura_another.mixin;

import com.vance.tensura_another.Provenance;
import io.github.manasmods.tensura.ability.magic.aspectual.fire.FireBallMagic;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FireBallMagic.class)
abstract class FireBallCastMixin {
    @ModifyArg(method="onRelease", at=@At(value="INVOKE", target="Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"), index=0)
    private Entity recognizeCast(Entity ball) {
        Provenance.nativeCast(ball);
        return ball;
    }
}
