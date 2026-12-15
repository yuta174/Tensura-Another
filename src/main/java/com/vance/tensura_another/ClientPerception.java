package com.vance.tensura_another;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = TensuraAnother.ID, value = Dist.CLIENT)
public final class ClientPerception {
    @SubscribeEvent public static void motion(MovementInputUpdateEvent e) {
        var effect = e.getEntity().getEffect(TensuraAnother.SENSE);
        if (effect == null || effect.getAmplifier() == 0) return;
        var input = e.getInput();
        input.forwardImpulse *= -1;
        input.leftImpulse *= -1;
        boolean up = input.up, left = input.left;
        input.up = input.down;
        input.down = up;
        input.left = input.right;
        input.right = left;
    }
    @SubscribeEvent public static void camera(ViewportEvent.ComputeCameraAngles e) {
        var p = Minecraft.getInstance().player;
        if (p == null || e.getCamera().getEntity() != p) return;
        var effect = p.getEffect(TensuraAnother.SENSE);
        if (effect != null && effect.getAmplifier() != 1) e.setRoll(e.getRoll() + ClientOptions.CAMERA.get().floatValue());
    }
    @SubscribeEvent public static void language(net.neoforged.neoforge.client.event.RenderNameTagEvent event) {
        var player = Minecraft.getInstance().player;
        int intensity=ClientOptions.LANGUAGE.get();
        if (intensity==0 || player==null || !player.hasEffect(TensuraAnother.LANGUAGE)
            || !(event.getEntity() instanceof net.minecraft.world.entity.Mob mob) || !mob.hasCustomName()) return;
        // Only the custom floating mob name. Preserve interactive or composite components.
        var name=event.getContent();
        if (!name.getSiblings().isEmpty() || !(name.getContents() instanceof net.minecraft.network.chat.contents.PlainTextContents)
            || name.getStyle().getClickEvent()!=null || name.getStyle().getHoverEvent()!=null) return;
        String[] words=name.getString().split(" ",-1);
        for(int i=0;i<words.length;i+=4-intensity) words[i]=new StringBuilder(words[i]).reverse().toString();
        event.setContent(net.minecraft.network.chat.Component.literal(String.join(" ",words)).setStyle(name.getStyle()));
    }
    @SubscribeEvent public static void particles(net.neoforged.neoforge.client.event.ClientTickEvent.Post tick) {
        var p=Minecraft.getInstance().player;
        if(p==null || p.tickCount%10!=0 || !p.hasEffect(TensuraAnother.SENSE) || ClientOptions.FEEDBACK.get()==ClientOptions.Feedback.MINIMAL) return;
        int count=ClientOptions.FEEDBACK.get()==ClientOptions.Feedback.CINEMATIC?6:2;
        for(int j=0;j<count;j++) p.level().addParticle(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL,
            p.getRandomX(.6),p.getRandomY(),p.getRandomZ(.6),0,.02,0);
    }
}
