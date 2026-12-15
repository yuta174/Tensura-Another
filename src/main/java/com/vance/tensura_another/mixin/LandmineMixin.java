package com.vance.tensura_another.mixin;

import com.vance.tensura_another.Provenance;
import io.github.manasmods.tensura.entity.magic.misc.MagicLandmineEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MagicLandmineEntity.class)
abstract class LandmineMixin {
    @Inject(method="hurt",at=@At(value="INVOKE",target="Lio/github/manasmods/tensura/entity/magic/misc/MagicLandmineEntity;trigger()V"))
    private void traceDetonator(DamageSource source,float amount,CallbackInfoReturnable<Boolean> callback) {
        var mine=(MagicLandmineEntity)(Object)this;
        if(mine.getExplosionType()==MagicLandmineEntity.ExplosionType.MAGIC_FULL && source.getDirectEntity()!=null)
            Provenance.child(source.getDirectEntity(),mine);
    }

    @ModifyArg(method="trigger(DDD)V",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"),index=0)
    private Entity traceField(Entity field) {
        Provenance.child((Entity)(Object)this,field);
        return field;
    }
}
