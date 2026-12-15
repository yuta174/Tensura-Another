package com.vance.tensura_another;

import io.github.manasmods.tensura.entity.magic.barrier.HealingRainEntity;
import net.minecraft.world.entity.LivingEntity;

/** Hand off the actual field to the next native heal invocation on this recipient. */
public record RainHealing(HealingRainEntity field, LivingEntity target) {
    private static final ThreadLocal<RainHealing> pending = new ThreadLocal<>();
    public static void deliver(HealingRainEntity field, LivingEntity target, Runnable heal) {
        var previous = pending.get();
        pending.set(new RainHealing(field, target));
        try { heal.run(); }
        finally {
            if (previous == null) pending.remove();
            else pending.set(previous);
        }
    }

    public static HealingRainEntity take(LivingEntity target) {
        var context = pending.get();
        if (context == null || context.target != target) return null;
        pending.remove();
        return context.field;
    }
}
