package com.vance.tensura_another.mixin;
import com.vance.tensura_another.Provenance;
import io.github.manasmods.tensura.entity.magic.beam.PredatorMistProjectile;
import io.github.manasmods.manascore.skill.api.EntityEvents.ProjectileHitResult;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(PredatorMistProjectile.class)
abstract class MistMixin {
    @ModifyArg(method="spawnPredationMist",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"),index=0)
    private static Entity remember(Entity mist) { Provenance.nativeCast(mist); return mist; }
    @Inject(method="hitEntity",at=@At("HEAD"),cancellable=true)
    private void sovereign(Entity target, ProjectileHitResult hit, CallbackInfoReturnable<Boolean> callback) {
        var mist=(PredatorMistProjectile)(Object)this;
        if (Provenance.protects(mist,target) || target instanceof net.minecraft.world.entity.LivingEntity living && com.vance.tensura_another.Defense.interruptPredation(living,mist.getOwner())) callback.setReturnValue(false);
    }
}
