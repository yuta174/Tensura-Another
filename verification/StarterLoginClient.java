package com.vance.tensura_another.verification;

import com.vance.tensura_another.TensuraAnother;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.client.screen.ReincarnationScreen;
import io.github.manasmods.tensura.menu.ReincarnationMenu;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid="networkprobe",value=Dist.CLIENT)
public final class StarterLoginClient {
    private static int menuTicks;
    private static boolean complete;

    @SubscribeEvent
    public static void observe(ClientTickEvent.Post event) {
        var client=Minecraft.getInstance();
        var player=client.player;
        if(player==null || complete) return;
        if(client.screen instanceof ReincarnationScreen screen && player.containerMenu instanceof ReincarnationMenu menu) {
            if(++menuTicks==25 && !menu.getRacePool().isEmpty()) {
                client.gameMode.handleInventoryButtonClick(menu.containerId,0);
                client.gameMode.handleInventoryButtonClick(menu.containerId,-1);
                screen.onClose();
                System.out.println("STARTER-SUBMIT submitted race selection using native menu operations");
            }
        }
        if(SkillAPI.getSkillsFrom(player).getSkill(TensuraAnother.SAKANADE.get()).isPresent()) {
            complete=true;
            System.out.println("STARTER-SYNC client native skill storage contains Sakanade");
        }
    }
}
