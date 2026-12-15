package com.vance.tensura_another;

import io.github.manasmods.manascore.skill.api.SkillAPI;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Server-thread query surface for companion skills. A query cannot commit a reversal. */
public final class InversionInsight {
    public record Assessment(boolean hasUltimate, boolean sovereignProtection, boolean allied,
                             String defensivePreference, boolean wouldWinContest,
                             int reflectionCost, int sealDefenseCost, int emergencyCost) {}
    private InversionInsight() {}
    public static Optional<Assessment> assess(LivingEntity wielder, Entity directCarrier, LivingEntity opponent) {
        if (!(wielder.level() instanceof ServerLevel level) || !level.getServer().isSameThread()) return Optional.empty();
        if (directCarrier != null && directCarrier.level() != level || opponent != null && opponent.level() != level) return Optional.empty();
        var skill = SkillAPI.getSkillsFrom(wielder).getSkill(TensuraAnother.AMATSU.get()).orElse(null);
        boolean ally = opponent != null && Rules.ally(wielder,opponent);
        return Optional.of(new Assessment(skill != null, Provenance.protects(directCarrier,wielder), ally,
            skill == null ? "NONE" : Defense.preference(skill).name(),
            skill != null && opponent != null && !ally && Authorities.challenge(wielder,opponent),5000,25000,500000));
    }
}
