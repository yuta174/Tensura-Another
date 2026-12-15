package com.vance.tensura_another.verification;

import com.vance.tensura_another.TensuraAnother;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.menu.ReincarnationMenu;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.world.TensuraGameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod("networkprobe")
@EventBusSubscriber(modid="networkprobe")
public final class StarterLoginProbe {
    private static boolean sawSetup;
    private static boolean complete;

    @SubscribeEvent
    public static void setup(ServerStartedEvent event) throws ReflectiveOperationException {
        var field=Class.forName("com.vance.tensura_another.Rules").getDeclaredField("STARTER_SAKANADE");
        field.setAccessible(true);
        ((ModConfigSpec.DoubleValue)field.get(null)).set(100d);
        var server=event.getServer();
        server.getGameRules().getRule(TensuraGameRules.NO_UNIQUE_START).set(false,server);
        server.getGameRules().getRule(TensuraGameRules.RIMURU_MODE).set(false,server);
        server.getGameRules().getRule(TensuraGameRules.SKILL_BEFORE_RACE).set(false,server);
    }

    @SubscribeEvent
    public static void observe(ServerTickEvent.Post event) {
        var player=event.getServer().getPlayerList().getPlayerByName("StarterFresh");
        if(player==null || complete) return;
        var skill=SkillAPI.getSkillsFrom(player).getSkill(TensuraAnother.SAKANADE.get());
        if(player.containerMenu instanceof ReincarnationMenu && !sawSetup) {
            if(skill.isPresent()) throw new AssertionError("Sakanade granted before setup");
            sawSetup=true;
            System.out.println("STARTER-MENU native server menu active with no Sakanade");
        }
        if(skill.isEmpty()) return;
        if(!sawSetup || TensuraStorages.getPlayerDataFrom(player).getInResetProgress()!=0 || skill.get().isTemporarySkill())
            throw new AssertionError("invalid starter commit");
        complete=true;
        System.out.println("STARTER-GRANT permanent Sakanade learned after native menu completes");
    }
}
