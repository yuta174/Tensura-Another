package com.vance.tensura_another;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.Locale;

@EventBusSubscriber(modid=TensuraAnother.ID,value=Dist.CLIENT)
final class ClientCues {
    private record Pulse(InversionCue cue,long born) {}
    private static final ArrayList<Pulse> pulses=new ArrayList<>();
    private static final DustParticleOptions VIOLET=new DustParticleOptions(new Vector3f(.42f,.10f,.75f),.8f);
    private static final DustParticleOptions PALE=new DustParticleOptions(new Vector3f(.88f,.79f,1f),.6f);
    private static ClientLevel current;
    static void accept(InversionCue cue) {
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(level==null || mc.player==null || cue.kind()<0 || cue.kind()>=InversionCue.Art.values().length) return;
        if(current!=level) { pulses.clear(); current=level; }
        var art=InversionCue.Art.values()[cue.kind()];
        var pos=cue.center();
        String sound=art.name().toLowerCase(Locale.ROOT);
        if(art==InversionCue.Art.SAKANADE && mc.player.getId()==cue.subject()) sound="sakanade_inner";
        level.playLocalSound(pos.x,pos.y,pos.z,SoundEvent.createVariableRangeEvent(TensuraAnother.id(sound)),SoundSource.PLAYERS,.65f,1,false);
        if(pulses.size()>=8) pulses.removeFirst();
        pulses.add(new Pulse(cue,level.getGameTime()));
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();
        if(mc.level!=current || mc.level==null) { pulses.clear(); current=mc.level; return; }
        if(mc.player==null) return;
        var preset=ClientOptions.FEEDBACK.get();
        int frames=switch(preset) {case MINIMAL->1; case STANDARD->5; case CINEMATIC->9;};
        int strands=switch(preset) {case MINIMAL->2; case STANDARD->4; case CINEMATIC->8;};
        for(var it=pulses.iterator();it.hasNext();) {
            var pulse=it.next();
            int age=(int)(mc.level.getGameTime()-pulse.born);
            if(age>=frames*2 || age<0) { it.remove(); continue; }
            if((age & 1)!=0) continue;
            var cue=pulse.cue;
            var pos=cue.center();
            double t=(age/2+.5)/frames;
            var art=InversionCue.Art.values()[cue.kind()];
            for(int j=0;j<strands;j++) {
                double side=(j%2==0?1:-1);
                double a=2*Math.PI*j/strands+side*t*Math.PI;
                double radius=.5+.6*t, y=.28*side;
                switch(art) {
                    case SAKANADE,PERCEPTION -> { radius=art==InversionCue.Art.SAKANADE?.85:1.4; y=side*(t-.5); }
                    case AUTHORITY -> { radius=.35+.65*Math.abs(2*t-1); y=t*1.8-.9; }
                    case LAW -> { a=Math.PI*.25+Math.floor(4.0*j/strands)*Math.PI*.5+t*.35; y=side*.4; }
                    case VECTOR -> { a=side*(.85-t*.6); radius=1.5*Math.abs(2*t-1); y=.15; }
                    case CAUSAL -> { radius=1.6*Math.abs(2*t-1); y=side*.4*(1-t); }
                    case WORLD -> {
                        radius=Math.clamp(cue.radius(),16,128);
                        var viewer=mc.player.position();
                        if(viewer.distanceTo(pos)<radius*.55 && j%2==0) radius=1+t;
                        else a=Math.atan2(viewer.z-pos.z,viewer.x-pos.x)+(j-strands*.5+t)*2/radius;
                        y=-.5;
                    }
                    case RELEASE -> { radius=.25+1.6*t; y=.65*t; }
                    case DENIED -> { radius=.55*(1-t); y=side*.35*(1-t); }
                }
                mc.level.addParticle(side>0?VIOLET:PALE,pos.x+radius*Math.cos(a),pos.y+y,pos.z+radius*Math.sin(a),0,0,0);
            }
        }
    }
}
