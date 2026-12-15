package com.vance.tensura_another.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.github.hvnbael.trnightmare.compat.OwnershipCompatHelper;
import com.vance.tensura_another.Defense;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.github.hvnbael.trnightmare.ability.skill.ultimate.SyntheticMammonSkill", remap = false)
abstract class NightmareSyntheticMammonMixin {
    @Inject(method = "overwriteLoyalty", at = @At(value = "INVOKE",
            target = "Lio/github/manasmods/tensura/storage/ep/IExistence;setTemporaryOwner(Ljava/util/UUID;)V"),
            cancellable = true)
    private void defendLoyalty(ManasSkillInstance skill, LivingEntity caster, CallbackInfo result,
            @Local(index = 3) LivingEntity victim) {
        if (Defense.blocksOwnershipChange(victim, caster)) result.cancel();
    }

    @WrapMethod(method = "executeSoul")
    private static void confirmSoulExecution(LivingEntity caster, LivingEntity victim, Operation<Void> original) {
        if (!(victim.level() instanceof ServerLevel)) {
            original.call(caster, victim);
            return;
        }
        if (Defense.blocksDirectSoulAttack(victim, caster, 0, true,
                OwnershipCompatHelper.isSubordinate(caster, victim))) return;
        var storage = TensuraStorages.getExistenceFrom(victim);
        double before = storage.getSpiritualHealth();
        original.call(caster, victim);
        // The native execution zeros SHP before hurt. Preserve it if a different defense vetoes death.
        if (victim.isAlive() && before > 0 && storage.getSpiritualHealth() == 0) {
            storage.setSpiritualHealth(before);
            storage.markDirty();
        }
    }

    @Inject(method = "directSpiritualDamage", at = @At(value = "INVOKE",
            target = "Lio/github/manasmods/tensura/storage/ep/IExistence;setSpiritualHealth(D)V"), cancellable = true)
    private static void defendNonlethalLoss(LivingEntity caster, LivingEntity victim, double loss, CallbackInfo result) {
        if (victim.level() instanceof ServerLevel && Defense.blocksDirectSoulAttack(victim, caster, loss, false,
                OwnershipCompatHelper.isSubordinate(caster, victim))) result.cancel();
    }
}
