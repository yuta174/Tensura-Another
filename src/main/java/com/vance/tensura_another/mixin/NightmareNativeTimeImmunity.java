package com.vance.tensura_another.mixin;

import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "com.github.hvnbael.trnightmare.event.TimestopImmunity", remap = false)
public interface NightmareNativeTimeImmunity {
    @Invoker("isImmune")
    static boolean tensuraAnother$isImmune(LivingEntity victim, UUID caster, LivingEntity source, boolean alliesExempt) {
        throw new AssertionError("Mixin invoker was not applied");
    }
}
