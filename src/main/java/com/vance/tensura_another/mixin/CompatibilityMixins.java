package com.vance.tensura_another.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class CompatibilityMixins implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return switch (mixinClassName) {
            case "com.vance.tensura_another.mixin.LuminousDisintegrationMixin" -> loaded("tensura_neb", "2.0.0.3");
            case "com.vance.tensura_another.mixin.StellarMimicMixin" -> loaded("trbeyond", "0.5.5-alpha-port2");
            case "com.vance.tensura_another.mixin.NightmareMemorySealMixin",
                    "com.vance.tensura_another.mixin.NightmareBouncingBulletMixin",
                    "com.vance.tensura_another.mixin.NightmareTimePulseMixin",
                    "com.vance.tensura_another.mixin.NightmareTimeFreezeMixin",
                    "com.vance.tensura_another.mixin.NightmareTargetedFreezeMixin",
                    "com.vance.tensura_another.mixin.NightmareNativeTimeImmunity",
                    "com.vance.tensura_another.mixin.NightmareTantalusMixin",
                    "com.vance.tensura_another.mixin.NightmareSoulStealMixin",
                    "com.vance.tensura_another.mixin.NightmareSyntheticMammonMixin",
                    "com.vance.tensura_another.mixin.NightmareAsmodeusMixin" -> loaded("trnightmare", "1.0.6.6-neoforge-1.21.1");
            default -> true;
        };
    }

    private static boolean loaded(String id, String version) {
        return FMLLoader.getLoadingModList().getMods().stream()
                .anyMatch(mod -> mod.getModId().equals(id) && mod.getVersion().toString().equals(version));
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
