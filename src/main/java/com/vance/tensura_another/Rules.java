package com.vance.tensura_another;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.*;
public final class Rules {
    enum Power { BALANCED, LORE_ACCURATE, UNRESTRICTED }
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.EnumValue<Power> POWER;
    static final ModConfigSpec.BooleanValue TEAM,SUBORDINATES,PLAYER_LIFT;
    static final ModConfigSpec.DoubleValue STARTER_SAKANADE;
    static final ModConfigSpec.ConfigValue<List<? extends String>> EXEMPT;
    static {
        var b=new ModConfigSpec.Builder();
        POWER=b.defineEnum("power",Power.LORE_ACCURATE);
        TEAM=b.define("protectAllies",true);
        SUBORDINATES=b.define("protectSubordinates",true);
        EXEMPT=b.defineListAllowEmpty("exemptUUIDs",List.<String>of(),()->"00000000-0000-0000-0000-000000000000",
            o->{try { UUID.fromString(String.valueOf(o)); return true; } catch(IllegalArgumentException invalid) { return false; }});
        STARTER_SAKANADE=b.comment("One-time percentage chance for a new player to receive Sakanade after character setup. 0 disables it.")
            .defineInRange("starterSakanadeChancePercent",1.0,0.0,100.0);
        PLAYER_LIFT=b.comment("Experimental Gravity Law player movement using native Levitation instead of velocity.").define("experimentalGravityPlayerLift",false);
        SPEC=b.build();
    }
    static boolean ally(LivingEntity owner,LivingEntity e) {
        if(EXEMPT.get().contains(e.getStringUUID()) || TEAM.get() && e.isAlliedTo(owner)) return true;
        if(!SUBORDINATES.get()) return false;
        var info=TensuraStorages.getExistenceFrom(e);
        return owner.getUUID().equals(info.getPermanentOwner()) || owner.getUUID().equals(info.getTemporaryOwner()) ||
            e instanceof TamableAnimal pet && owner.getUUID().equals(pet.getOwnerUUID());
    }
    static double specialization() { return switch(POWER.get()) {case BALANCED -> .5; case LORE_ACCURATE -> 1; case UNRESTRICTED -> 4;}; }
}
