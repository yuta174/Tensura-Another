package com.vance.tensura_another.inversion;

import dev.architectury.event.EventResult;
import io.github.manasmods.tensura.event.TensuraEntityEvents;
import io.github.manasmods.tensura.event.TensuraSkillEvents;
import io.github.manasmods.tensura.registry.effect.TensuraMobEffects;
import java.util.Objects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Bind once during common setup. Decisions must use current server ownership and causal evidence. */
public final class TensuraDefenseHooks {
    public enum Consequence { ENERGY_DRAIN, SKILL_PLUNDER }
    @FunctionalInterface
    public interface Decision {
        boolean prevent(LivingEntity victim, Entity source, Consequence consequence);
    }

    private TensuraDefenseHooks() {}

    public static void register(Decision decision) {
        Objects.requireNonNull(decision);
        TensuraEntityEvents.ENERGY_DRAIN_EVENT.register((victim, source, drain, gain, amount, percentage) ->
            resolve(decision, victim, source, Consequence.ENERGY_DRAIN));
        TensuraSkillEvents.SKILL_PLUNDER.register((victim, source, steal, skill) ->
            resolve(decision, victim, source, Consequence.SKILL_PLUNDER));
    }

    private static EventResult resolve(Decision decision, Entity victim, Entity source, Consequence consequence) {
        if (victim instanceof LivingEntity living && living.level() instanceof ServerLevel
                && decision.prevent(living, source, consequence)) {
            return EventResult.interruptFalse();
        }
        return EventResult.pass();
    }

    /** Self-liberation after the caller has verified ownership, activation and contest. */
    public static boolean releaseInfinityPrison(LivingEntity wielder) {
        return wielder.level() instanceof ServerLevel && wielder.removeEffect(
            TensuraMobEffects.getReference(TensuraMobEffects.INFINITE_IMPRISONMENT));
    }
}
