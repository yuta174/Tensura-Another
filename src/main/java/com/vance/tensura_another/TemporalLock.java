package com.vance.tensura_another;

import net.minecraft.world.entity.LivingEntity;

/** Interface implemented by supported temporal fields without taking ownership of the field. */
public interface TemporalLock {
    boolean tensuraAnother$exempts(LivingEntity victim);
}
