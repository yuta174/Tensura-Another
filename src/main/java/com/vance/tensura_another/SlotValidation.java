package com.vance.tensura_another;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

final class SlotValidation {
    static void register() {
        SkillEvents.ACTIVATE_SKILL.register((selected, owner, key, mode) -> {
            if (!(owner instanceof ServerPlayer) || selected.isEmpty()) return EventResult.pass();
            var instance = selected.get();
            var skill = instance.getSkill();
            if (!(skill instanceof Sakanade || skill instanceof Amatsu || skill instanceof LimitBreaker)) return EventResult.pass();
            return matches(owner, instance, key, mode) ? EventResult.pass() : EventResult.interruptFalse();
        });
        SkillEvents.RELEASE_SKILL.register((selected, owner, key, mode, duration) -> {
            if (!(owner instanceof ServerPlayer) || selected.isEmpty() || !(selected.get().getSkill() instanceof Amatsu))
                return EventResult.pass();
            var skill = selected.get().getSkill();
            for (var ticking : SkillAPI.getSkillsFrom(owner).getHeldSkills()) {
                if (ticking.matches(skill, mode) && ticking.getKeyNumber() != key) return EventResult.interruptFalse();
            }
            return EventResult.pass();
        });
    }

    static boolean matches(LivingEntity owner, ManasSkillInstance instance, int key, int mode) {
        var skill = instance.getSkill();
        if (SkillAPI.getSkillsFrom(owner).getSkill(skill).orElse(null) != instance) return false;
        if (!(owner instanceof ServerPlayer)) return true;
        var slots = TensuraStorages.getAbilityFrom(owner).getAbilitySlots();
        if (key < 0 || key >= slots.size()) return false;
        var slot = slots.get(key);
        return slot.getSkill() == skill && slot.getMode() == mode;
    }
}
