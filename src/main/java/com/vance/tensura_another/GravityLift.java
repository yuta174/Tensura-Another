package com.vance.tensura_another;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

/** Server-thread only. Native movement supplies the entire lift for participating players. */
final class GravityLift {
    private GravityLift() {}
    private static final int PULSE_TICKS = 6;
    private static final int AMPLIFIER = 5;
    private static final Map<Player,MobEffectInstance> pulses = new WeakHashMap<>();

    private static boolean ours(Player player, MobEffectInstance effect) {
        return effect != null && player.getEffect(MobEffects.LEVITATION) == effect
            && effect.getDuration() > 0 && effect.getDuration() <= PULSE_TICKS
            && effect.getAmplifier() == AMPLIFIER
            && effect instanceof EffectRevision revision && !revision.tensuraAnother$wasMerged();
    }

    static void sustain(Player player) {
        if (ours(player, pulses.get(player))) return;
        pulses.remove(player);
        // Do not refresh, extend, hide or replace another source's Levitation.
        if (player.hasEffect(MobEffects.LEVITATION)) return;
        var pulse = new MobEffectInstance(MobEffects.LEVITATION, PULSE_TICKS, AMPLIFIER, false, false, true);
        // No hostile source. Gravity pulses are not enemy ailment records.
        if (player.canBeAffected(pulse) && player.addEffect(pulse, null) && ours(player,pulse))
            pulses.put(player,pulse);
    }

    // True means our pulse was present on entry. Respect a removal veto and let it expire.
    static boolean release(Player player) {
        var pulse = pulses.remove(player);
        if (!ours(player,pulse)) return false;
        StateHistory.releaseEffect(player,pulse);
        return true;
    }

    static void clear() { pulses.clear(); }
}
