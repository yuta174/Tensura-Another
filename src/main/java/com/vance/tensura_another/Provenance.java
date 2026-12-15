package com.vance.tensura_another;

import java.util.UUID;
import java.util.IdentityHashMap;
import java.util.function.Supplier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import io.github.manasmods.manascore.skill.api.SkillAPI;

/** Marks the specific entity that was transformed, never its owner's other attacks. */
public final class Provenance {
    private static final ThreadLocal<IdentityHashMap<DamageSource, Entity>> scopedCarriers = new ThreadLocal<>();

    public static <T> T withCarrier(DamageSource source, Entity entity, Supplier<T> action) {
        var carriers = scopedCarriers.get();
        if (carriers == null) {
            carriers = new IdentityHashMap<>();
            scopedCarriers.set(carriers);
        }
        var previous = carriers.put(source, entity);
        try {
            return action.get();
        } finally {
            if (previous == null) carriers.remove(source);
            else carriers.put(source, previous);
            if (carriers.isEmpty()) scopedCarriers.remove();
        }
    }

    public static Entity carrier(DamageSource source) {
        var carriers = scopedCarriers.get();
        return carriers == null ? source.getDirectEntity() : carriers.getOrDefault(source, source.getDirectEntity());
    }

    private static final String KEY = "tensura_another:provenance";
    private static final String REPLIES="tensura_another:retaliated";
    static String retaliationKey(Entity victim,net.minecraft.world.damagesource.DamageSource source) {
        return source.typeHolder().unwrapKey().map(k->victim.getStringUUID()+"/"+k.location()).orElse(null);
    }
    static boolean alreadyReplied(Projectile p,String key) {
        return key!=null && p.getPersistentData().getCompound(REPLIES).contains(key);
    }
    static boolean hasReplyRoom(Projectile p,String key) {
        return key!=null && p.getPersistentData().getCompound(REPLIES).size()<32;
    }
    static void rememberReply(Projectile p,String key) {
        var replies=p.getPersistentData().getCompound(REPLIES);
        replies.putBoolean(key,true);
        p.getPersistentData().put(REPLIES,replies);
    }
    public static boolean blocksInstantPotion(Entity carrier, net.minecraft.world.effect.MobEffect effect, LivingEntity target) {
        var damaging = target.isInvertedHealAndHarm() ? net.minecraft.world.effect.MobEffects.HEAL : net.minecraft.world.effect.MobEffects.HARM;
        return effect == damaging.value() && protects(carrier, target);
    }

    public static boolean protects(Entity carrier, Entity target) {
        if(carrier==null || !carrier.getPersistentData().contains(KEY)) return false;
        var owners=carrier.getPersistentData().getCompound(KEY).getCompound("owners");
        if(owners.size()>12) return false;
        if(owners.contains(target.getStringUUID())) return true;
        if(target instanceof LivingEntity living && target.level() instanceof ServerLevel level) {
            for(String key:owners.getAllKeys()) {
                UUID owner;
                try { owner=UUID.fromString(key); } catch(IllegalArgumentException malformed) { continue; }
                if(level.getEntity(owner) instanceof LivingEntity actor && Rules.ally(actor,living)) return true;
            }
        }
        return false;
    }
    public static boolean transform(Entity carrier, UUID owner) {
        if (!(carrier.level() instanceof ServerLevel)) return false;
        var tag = carrier.getPersistentData().getCompound(KEY);
        var owners = tag.getCompound("owners");
        if (owners.size() >= 12 || owners.contains(owner.toString())) return false;
        if (!tag.hasUUID("root")) tag.putUUID("root", UUID.randomUUID());
        tag.putUUID("branch", UUID.randomUUID());
        carrier.getPersistentData().remove(REPLIES);
        owners.putBoolean(owner.toString(), true);
        tag.put("owners", owners);
        carrier.getPersistentData().put(KEY, tag);
        return true;
    }
    public static void child(Entity parent, Entity child) {
        if (parent.level().isClientSide || !parent.getPersistentData().contains(KEY)) return;
        CompoundTag tag = parent.getPersistentData().getCompound(KEY).copy();
        if(!tag.hasUUID("branch") || !tag.hasUUID("root")) return;
        tag.putUUID("parent",tag.getUUID("branch"));
        tag.putUUID("branch", UUID.randomUUID());
        child.getPersistentData().put(KEY, tag);
    }
    public static void nativeCast(Entity spawned) {
        if (spawned instanceof Projectile p && p.level() instanceof ServerLevel && p.getOwner() instanceof LivingEntity owner
            && SkillAPI.getSkillsFrom(owner).getSkill(TensuraAnother.AMATSU.get()).isPresent()) transform(p, owner.getUUID());
    }
}
