package com.vance.tensura_another;

import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.ability.SkillHelper;
import io.github.manasmods.tensura.ability.TensuraSkillInstance;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.world.TensuraGameRules;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = TensuraAnother.ID)
public final class StarterSakanade {
    private static final String PENDING = "tensura_another:starter_sakanade_pending";

    private StarterSakanade() {}

    public static void firstLoad(ServerPlayer player) {
        var data = player.getPersistentData();
        if (!data.contains(Player.PERSISTED_NBT_TAG)) data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        var persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        if (!persisted.contains(PENDING)) persisted.putBoolean(PENDING, true);
    }

    @SubscribeEvent
    public static void afterSetup(PlayerTickEvent.Post tick) {
        if (!(tick.getEntity() instanceof ServerPlayer player) || player.isSpectator() || !player.isAlive()) return;
        var persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!persisted.getBoolean(PENDING) || RaceAPI.getRaceFrom(player).getRace().isEmpty()
            || TensuraStorages.getPlayerDataFrom(player).getInResetProgress() != 0) return;

        persisted.putBoolean(PENDING, false);
        if (player.level().getGameRules().getBoolean(TensuraGameRules.NO_UNIQUE_START)) return;
        double chance = Rules.STARTER_SAKANADE.get();
        if (chance <= 0 || player.getRandom().nextDouble() * 100 >= chance) return;

        var skills = SkillAPI.getSkillsFrom(player);
        var skill = TensuraAnother.SAKANADE.get();
        if (skills.getSkill(skill).isPresent() || skills.getSkill(TensuraAnother.AMATSU.get()).isPresent()) return;

        var starter = new TensuraSkillInstance(skill);
        starter.getOrCreateTag().putBoolean("NoMagiculeCost", true);
        SkillHelper.learnSkill(player, starter);
    }
}
