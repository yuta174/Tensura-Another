package com.vance.tensura_another.mixin;

import com.vance.tensura_another.Defense;
import com.vance.tensura_another.TemporalLock;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "com.github.hvnbael.trnightmare.event.TimestopHandler$TimeStopPulse", remap = false)
abstract class NightmareTimePulseMixin implements TemporalLock {
    @Shadow LivingEntity caster;

    @Unique private Map<LivingEntity, Boolean> tensuraAnother$defenses;

    @Override
    public boolean tensuraAnother$exempts(LivingEntity victim) {
        var previous = tensuraAnother$defenses == null ? null : tensuraAnother$defenses.get(victim);
        if (Boolean.FALSE.equals(previous) || !Defense.canResistTemporalLock(victim, caster)) return false;
        if (Boolean.TRUE.equals(previous)) return true;

        if (tensuraAnother$defenses == null) tensuraAnother$defenses = new WeakHashMap<>();
        tensuraAnother$defenses.put(victim, false);
        boolean defended = false;
        try {
            defended = Defense.payTemporalDefense(victim, caster);
            return defended;
        } finally {
            if (defended) tensuraAnother$defenses.put(victim, true);
            else tensuraAnother$defenses.remove(victim);
        }
    }
}
