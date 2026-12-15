package com.vance.tensura_another;

import io.github.manasmods.tensura.ability.TensuraSkill;
import net.minecraft.world.entity.player.Player;

public final class SakanadeAcquisitionChecks {
    public static void main(String[] args) throws ReflectiveOperationException {
        var hook = Sakanade.class.getMethod("checkAcquiringRequirement", Player.class, double.class);
        assert hook.getDeclaringClass() == TensuraSkill.class
                : "Sakanade must inherit Tensura's disabled automatic acquisition hook";
        System.out.println("Sakanade inherits the disabled native automatic acquisition hook");
    }
}
