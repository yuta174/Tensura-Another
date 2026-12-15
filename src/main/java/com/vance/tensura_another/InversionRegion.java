package com.vance.tensura_another;

import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/** Reuse Tensura's dimension, cuboid, and ability-mode rules at an affected endpoint. */
final class InversionRegion {
    private InversionRegion() {}

    static boolean permits(Entity endpoint, ManasSkill skill, int mode) {
        return endpoint.level() instanceof ServerLevel level && permits(level, endpoint.blockPosition(), skill, mode);
    }

    static boolean permits(ServerLevel level, BlockPos pos, ManasSkill skill, int mode) {
        var restrictions = TensuraStorages.getWorldRestrictionFrom(level.getServer().overworld()).getRestrictions();
        for (var restriction : restrictions.values()) {
            if (restriction.getDimension().equals(level.dimension()) && restriction.isAbilityBanned(skill, mode)
                && restriction.contains(pos)) return false;
        }
        return true;
    }

    static boolean permitsAmatsu(Entity endpoint, int mode) {
        return permits(endpoint, TensuraAnother.AMATSU.get(), mode);
    }
}
