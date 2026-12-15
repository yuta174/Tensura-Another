package com.vance.tensura_another.verification;
import com.vance.tensura_another.TensuraAnother;
import io.github.manasmods.tensura.client.TensuraKeybinds;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.*;
import net.neoforged.neoforge.client.event.*;
@EventBusSubscriber(modid="networkprobe",value=Dist.CLIENT)
public class NetworkClient {
    private static int count; private static boolean lifted;
    private static boolean turned,cleared,paged;
    @SubscribeEvent public static void dispatch(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance(); var p=mc.player;
        if(p==null) return;
        if(System.getProperty("inversion.rejoin")!=null) {
            if(p.isDeadOrDying() && p.deathTime>=20 && p.deathTime%10==0)p.respawn();
            return;
        }
        if (Boolean.getBoolean("inversion.connectedEvolution")) {
            if (!p.getGameProfile().getName().equals("SakanadeCaster")) return;
            if (mc.screen != null) mc.setScreen(null);
            var slot = TensuraStorages.getAbilityFrom(p).getAbilitySlot(0);
            if (++count % 20 != 0) return;
            if (count % 100 == 0) System.out.println("MP-EVOLUTION client hand=" + p.getMainHandItem()
                    + " blind=" + p.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)
                    + " native slot=" + slot.getSkill() + " mode=" + slot.getMode());
            if (slot.getSkill()==TensuraAnother.AMATSU.get() && slot.getMode()==1 && !lifted) {
                lifted=true;
                TensuraKeybinds.onAbilityPressed(0);
                TensuraKeybinds.onAbilityReleased(0);
                System.out.println("MP-LIFT client pressed gravity");
            } else if (slot.getSkill() == TensuraAnother.AMATSU.get() && slot.getMode() == 0) {
                TensuraKeybinds.NEXT_ABILITY_MODE.setDown(true);
                TensuraKeybinds.onAbilityPressed(0);
                TensuraKeybinds.NEXT_ABILITY_MODE.setDown(false);
            } else if (slot.getSkill() == TensuraAnother.SAKANADE.get() && slot.getMode() == 1) {
                mc.options.keyShift.setDown(false);
                p.connection.send(new net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket(p,
                        net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));
                if (p.isUsingItem()) mc.gameMode.releaseUsingItem(p);
                TensuraKeybinds.onAbilityPressed(0);
                TensuraKeybinds.onAbilityReleased(0);
            } else if (p.getMainHandItem().is(net.minecraft.world.item.Items.SPYGLASS)
                    && slot.getSkill() != TensuraAnother.SAKANADE.get() && slot.getSkill() != TensuraAnother.AMATSU.get()) {
                mc.options.keyShift.setDown(true);
                p.connection.send(new net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket(p,
                        net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY));
                mc.gameMode.useItem(p, net.minecraft.world.InteractionHand.MAIN_HAND);
                System.out.println("MP-EVOLUTION client used spyglass");
            }
            return;
        }
        if (Boolean.getBoolean("inversion.boatMotor")) {
            if (p.getGameProfile().getName().equals("InversionTarget")) observeBoat(mc, p);
            return;
        }
        if(p.getGameProfile().getName().equals("InversionTarget")) {
            var effect=p.getEffect(TensuraAnother.SENSE);
            if(effect!=null && mc.screen!=null) mc.setScreen(null);
            mc.options.keyUp.setDown(effect!=null && effect.getAmplifier()==1);
            return;
        }
        if(!p.getGameProfile().getName().equals("SakanadeCaster")) return;
        var slot=TensuraStorages.getAbilityFrom(p).getAbilitySlot(0);
        if(slot.getSkill()!=TensuraAnother.SAKANADE.get()) return;
        if(++count==20) {
            mc.setScreen(null); TensuraKeybinds.onAbilityPressed(0);
            System.out.println("MP-SENT mapped slot press");
        } else if(count==22) TensuraKeybinds.onAbilityReleased(0);
        else if(count==90) {
            TensuraKeybinds.NEXT_ABILITY_MODE.setDown(true);
            TensuraKeybinds.onAbilityPressed(0);
            TensuraKeybinds.NEXT_ABILITY_MODE.setDown(false);
        } else if(count==110) {
            TensuraKeybinds.PREVIOUS_ABILITY_MODE.setDown(true); TensuraKeybinds.onAbilityPressed(0);
            TensuraKeybinds.PREVIOUS_ABILITY_MODE.setDown(false);
        } else if(count==125) mc.options.keyShift.setDown(true);
        else if(count==129) p.connection.send(new net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket(p,net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY));
        else if(count==130) TensuraKeybinds.onAbilityPressed(0);
        else if(count==132) TensuraKeybinds.onAbilityReleased(0);
        else if(count==135) { mc.options.keyShift.setDown(false); p.connection.send(new net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket(p,net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY)); }
        else if(count==142) TensuraKeybinds.onAbilityPressed(0);
        else if(count==144) TensuraKeybinds.onAbilityReleased(0);
        else if(count>90 && slot.getMode()==1 && !paged) {paged=true;System.out.println("MP-PAGED native mode packet round trip");}
    }
    private static int boatStage;
    private static void observeBoat(Minecraft mc, net.minecraft.client.player.LocalPlayer player) {
        if (!(player.getVehicle() instanceof net.minecraft.world.entity.vehicle.Boat boat) || boatStage == 3) return;
        if (mc.screen != null) mc.setScreen(null);
        mc.options.keyUp.setDown(true);
        var effect = player.getEffect(TensuraAnother.SENSE);
        try {
            var up = net.minecraft.world.entity.vehicle.Boat.class.getDeclaredField("inputUp");
            var down = net.minecraft.world.entity.vehicle.Boat.class.getDeclaredField("inputDown");
            up.setAccessible(true);
            down.setAccessible(true);
            if (boatStage == 0 && effect == null && up.getBoolean(boat) && !down.getBoolean(boat)) {
                boatStage = 1;
                System.out.println("MP-BOAT-NORMAL native boat reads forward before cast");
            }
            if (boatStage == 1 && effect != null && !up.getBoolean(boat) && down.getBoolean(boat)) {
                boatStage = 2;
                System.out.println("MP-BOAT-REVERSED native boat reads backward during Motor");
            }
            if (boatStage == 2 && effect == null && up.getBoolean(boat) && !down.getBoolean(boat)) {
                boatStage = 3;
                mc.options.keyUp.setDown(false);
                System.out.println("MP-BOAT-RESTORED native boat reads forward after expiry");
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("boat input fixture could not read native controls", failure);
        }
    }

    private static int frames;
    private static boolean captured;
    @SubscribeEvent public static void capture(net.neoforged.neoforge.client.event.RenderFrameEvent.Post event) {
        if(frames<=0) return;
        var mc=Minecraft.getInstance();
        var directory=mc.gameDirectory.toPath().resolve("inversion-preview");
        try(var frame=net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            java.nio.file.Files.createDirectories(directory);
            frame.writeToFile(directory.resolve(String.format("frame-%03d.png",42-frames)));
            frames--;
        } catch(java.io.IOException exception) { throw new IllegalStateException(exception); }
    }
    @SubscribeEvent public static void sound(net.neoforged.neoforge.client.event.sound.PlaySoundEvent event) {
        var sound=event.getSound();
        if(!captured && sound!=null && sound.getLocation().toString().equals("tensura_another:sakanade")) {
            captured=true;frames=42;
        }
        if(sound!=null && sound.getLocation().getNamespace().equals("tensura_another"))
            System.out.println("MP-SOUND "+sound.getLocation());
    }
    private static boolean motor;
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void input(MovementInputUpdateEvent e) {
        var effect=e.getEntity().getEffect(TensuraAnother.SENSE);
        if(!motor && effect!=null && effect.getAmplifier()==1 && e.getInput().forwardImpulse<0 && e.getInput().down) {
            motor=true; System.out.println("MP-MOTOR client effective forward input reversed");
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void rendered(ViewportEvent.ComputeCameraAngles e) {
        var p=Minecraft.getInstance().player;
        if(p==null || !p.getGameProfile().getName().equals("InversionTarget")) return;
        if(p.hasEffect(TensuraAnother.SENSE) && Math.abs(e.getRoll())>=179 && !turned) {turned=true;System.out.println("MP-ROLL target camera rolled");}
        if(turned && !p.hasEffect(TensuraAnother.SENSE) && Math.abs(e.getRoll())<1 && !cleared) {cleared=true;System.out.println("MP-CLEAN target camera restored");}
    }
}
