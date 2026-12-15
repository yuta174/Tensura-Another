package com.vance.tensura_another.mixin;

import com.vance.tensura_another.StarterSakanade;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerList.class)
abstract class FirstPlayerLoadMixin {
    @Inject(method = "load", at = @At("RETURN"))
    private void checkStarter(ServerPlayer player, CallbackInfoReturnable<Optional<CompoundTag>> result) {
        if (result.getReturnValue().isEmpty()) StarterSakanade.firstLoad(player);
    }
}
