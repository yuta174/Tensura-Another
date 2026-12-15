package com.vance.tensura_another;

import dev.architectury.registry.registries.RegistrySupplier;
import io.github.manasmods.manascore.skill.impl.SkillRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(TensuraAnother.ID)
public final class TensuraAnother {
    public static final String ID = "tensura_another";
    static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, ID);
    public static final DeferredHolder<MobEffect, MobEffect> SENSE = effect("sensory_inversion");
    public static final DeferredHolder<MobEffect, MobEffect> COGNITION = effect("cognitive_inversion");
    public static final DeferredHolder<MobEffect, MobEffect> LANGUAGE = effect("linguistic_inversion");
    public static final RegistrySupplier<Sakanade> SAKANADE = SkillRegistry.SKILLS.register(id("sakanade"), Sakanade::new);
    public static final RegistrySupplier<Amatsu> AMATSU = SkillRegistry.SKILLS.register(id("amatsu_mikaboshi"), Amatsu::new);
    public static final RegistrySupplier<LimitBreaker> LIMIT_BREAKER = SkillRegistry.SKILLS.register(id("limit_breaker"), LimitBreaker::new);
    public TensuraAnother(IEventBus bus, net.neoforged.fml.ModContainer container) { container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER,Rules.SPEC); container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT,ClientOptions.SPEC); bus.addListener(InversionCue::register); EFFECTS.register(bus); RuntimeLaws.registerEnergy(); Defense.register(); SlotValidation.register(); }
    static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }
    private static DeferredHolder<MobEffect, MobEffect> effect(String id) {
        return EFFECTS.register(id, () -> new MobEffect(MobEffectCategory.HARMFUL, 0x8146ad) {});
    }
}
