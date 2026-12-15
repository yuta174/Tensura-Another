package com.vance.tensura_another;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.WeakHashMap;

/** Presentation only. There is deliberately no client-to-server handler. */
record InversionCue(int kind, Vec3 center, int subject, int radius) implements CustomPacketPayload {
    enum Art { SAKANADE, PERCEPTION, LAW, AUTHORITY, VECTOR, CAUSAL, WORLD, RELEASE, DENIED }
    static final Type<InversionCue> TYPE=new Type<>(TensuraAnother.id("cue"));
    static final StreamCodec<RegistryFriendlyByteBuf,InversionCue> CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_INT, InversionCue::kind, StreamCodec.of(RegistryFriendlyByteBuf::writeVec3,RegistryFriendlyByteBuf::readVec3), InversionCue::center,
        ByteBufCodecs.VAR_INT, InversionCue::subject, ByteBufCodecs.VAR_INT, InversionCue::radius, InversionCue::new);
    public Type<InversionCue> type() { return TYPE; }
    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE,CODEC,(cue,ctx)->ClientCues.accept(cue));
    }
    private static final WeakHashMap<Entity,Long> recent=new WeakHashMap<>();
    static void emit(Art art,Entity at,int radius) {
        if(!(at.level() instanceof ServerLevel level)) return;
        long now=level.getGameTime();
        if(art==Art.DENIED && (!(at instanceof ServerPlayer) || recent.getOrDefault(at,Long.MIN_VALUE)>now)) return;
        recent.put(at,now+8);
        var pos=at.position().add(0,at.getBbHeight()*.55,0);
        var cue=new InversionCue(art.ordinal(),pos,at.getId(),radius);
        if(art==Art.DENIED) PacketDistributor.sendToPlayer((ServerPlayer)at,cue);
        else PacketDistributor.sendToPlayersNear(level,null,pos.x,pos.y,pos.z,art==Art.WORLD?radius+16:32,cue);
    }
}
