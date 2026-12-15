package com.vance.tensura_another;

import io.github.manasmods.manascore.skill.api.*;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.storage.TensuraStorages;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid=TensuraAnother.ID)
public final class Progression {
    private static final double MIN_EVOLUTION_EP = 2_000_000;

    static boolean meetsEvolutionProgress(boolean mastered, boolean temporary, boolean subInstance, double currentEp) {
        return mastered && !temporary && !subInstance && Double.isFinite(currentEp) && currentEp >= MIN_EVOLUTION_EP;
    }

    @SubscribeEvent public static void insight(PlayerInteractEvent.RightClickItem ev) {
        if(!(ev.getEntity() instanceof ServerPlayer p) || !p.hasEffect(MobEffects.BLINDNESS)
            || !ev.getItemStack().is(Items.SPYGLASS) || !p.isShiftKeyDown()) return;
        var skills=SkillAPI.getSkillsFrom(p);
        if (skills.getSkill(TensuraAnother.AMATSU.get()).isPresent()) return;
        var skill = TensuraAnother.SAKANADE.get();
        var existing = skills.getSkill(skill).orElse(null);
        if (existing == null) {
            skills.learnSkill(skill);
        } else if (existing.getMastery() < 0 && !existing.isTemporarySkill() && !existing.isSubInstance()) {
            // Older builds could register a learning entry during native capacity growth.
            SkillHelper.learnSkill(p, skill.createDefaultInstance());
        }
    }
    static boolean oppose(ManasSkillInstance s,LivingEntity actor,LivingEntity target) {
        if(!(actor instanceof ServerPlayer player) || !(target instanceof Vex vex) || !(vex.getOwner() instanceof Evoker evoker)
            || !evoker.isAlive() || vex.getTarget()!=player) return false;
        if (!meetsEvolutionProgress(s.isMastered(actor), s.isTemporarySkill(), s.isSubInstance(),
                TensuraStorages.getExistenceFrom(actor).getEP())) return false;
        var skills=SkillAPI.getSkillsFrom(actor);
        if(skills.getSkill(TensuraAnother.SAKANADE.get()).orElse(null)!=s || skills.getSkill(TensuraAnother.AMATSU.get()).isPresent()) return false;
        var awakened = TensuraAnother.AMATSU.get().createDefaultInstance();
        if (!skills.learnSkill(awakened, null)) return false;
        if (skills.getSkill(TensuraAnother.AMATSU.get()).orElse(null) != awakened) return false;
        if (skills.getSkill(TensuraAnother.SAKANADE.get()).orElse(null) == s) skills.forgetSkill(s);
        var replacement = finishReplacement(
                () -> skills.getSkill(TensuraAnother.SAKANADE.get()).isPresent(),
                () -> skills.getSkill(TensuraAnother.AMATSU.get()).orElse(null) == awakened,
                () -> skills.forgetSkill(awakened));
        if (replacement == Replacement.COMMITTED) {
            Amatsu.tell(actor, "awakened");
            return true;
        }
        if (replacement == Replacement.ROLLBACK_VETOED) {
            com.mojang.logging.LogUtils.getLogger().warn(
                    "Amatsu awakening rollback vetoed for player {}", player.getUUID());
            return true;
        }
        return false;
    }

    enum Replacement { COMMITTED, ABORTED, ROLLBACK_VETOED }

    static Replacement finishReplacement(BooleanSupplier precursorPresent,
                                         BooleanSupplier exactGrantPresent, Runnable rollback) {
        if (!exactGrantPresent.getAsBoolean()) return Replacement.ABORTED;
        if (!precursorPresent.getAsBoolean()) return Replacement.COMMITTED;
        rollback.run();
        return exactGrantPresent.getAsBoolean() ? Replacement.ROLLBACK_VETOED : Replacement.ABORTED;
    }
}
