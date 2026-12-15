package com.vance.tensura_another.verification;

import com.vance.tensura_another.inversion.TensuraDefenseHooks;
import io.github.manasmods.manascore.network.api.util.Changeable;
import io.github.manasmods.tensura.event.TensuraSkillEvents;
import io.github.manasmods.tensura.registry.skill.UniqueSkills;
import io.github.manasmods.tensura.registry.effect.TensuraMobEffects;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@Mod("inversionprobe")
@EventBusSubscriber(modid="inversionprobe")
public final class InversionProbe {
    private static LivingEntity protectedTarget;
    private static int drainCalls;
    public InversionProbe() {
        TensuraDefenseHooks.register((victim, attacker, category) -> {
            if (victim != protectedTarget) return false;
            if (category == TensuraDefenseHooks.Consequence.ENERGY_DRAIN) drainCalls++;
            return true;
        });
    }
    private static void check(boolean success, String message) {
        if (!success) throw new AssertionError(message);
        System.out.println("INVERSION-PASS " + message);
    }
    @SubscribeEvent
    public static void started(ServerStartedEvent event) {
        var level = event.getServer().overworld();
        var target = EntityType.COW.create(level);
        var source = EntityType.ZOMBIE.create(level);
        protectedTarget = target;
        try {
            var prison = TensuraMobEffects.getReference(TensuraMobEffects.INFINITE_IMPRISONMENT);
            target.addEffect(new MobEffectInstance(prison, 200), source);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120));
            check(target.hasEffect(prison), "native prison applied");
            check(TensuraDefenseHooks.releaseInfinityPrison(target) && !target.hasEffect(prison), "prison released");
            check(target.hasEffect(MobEffects.MOVEMENT_SPEED), "unrelated effect preserved");
            check(!TensuraDefenseHooks.releaseInfinityPrison(target), "repeat release returns false");
            check(!EnergyHelper.drainEnergy(target, source, 50, false, EnergyHelper.DrainType.MAGICULE,
                    EnergyHelper.GainType.NORMAL) && drainCalls == 1, "native drain veto reached exactly once");
            var debited = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(target);
            var credited = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(source);
            for (double balance : new double[] {100, 2_000_000, 2_000_000_000, 99_999_999_999d}) {
                debited.setMagicule(balance);
                double actual = debited.getMagicule();
                double oldCredit = credited.getMagicule();
                check(actual == Math.min(balance, 2_147_483_647d), "native current magicules " + actual + " for request " + balance);
                boolean success = EnergyHelper.drainEnergy(target, source, 50, false,
                        EnergyHelper.DrainType.MAGICULE, EnergyHelper.GainType.NORMAL);
                check(!success && debited.getMagicule() == actual && credited.getMagicule() == oldCredit,
                        "veto preserved both balances " + balance);
            }
            protectedTarget = null;
            check(EnergyHelper.drainEnergy(target, source, 50, false, EnergyHelper.DrainType.MAGICULE,
                    EnergyHelper.GainType.NONE) && debited.getMagicule() == 2_147_483_597d,
                    "independent control drain debits 50");
            protectedTarget = target;
            var plunder = TensuraSkillEvents.SKILL_PLUNDER.invoker();
            check(plunder.plunder(target, source, false, Changeable.of(UniqueSkills.PREDATOR.get())).isFalse(),
                    "plunder callback veto for protected target");
            check(!plunder.plunder(source, target, false, Changeable.of(UniqueSkills.PREDATOR.get())).isFalse(),
                    "plunder callback passes for unrelated victim");
        } finally {
            protectedTarget = null;
        }
    }
}
