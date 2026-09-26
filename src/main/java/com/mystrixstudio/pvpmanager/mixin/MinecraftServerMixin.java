package com.mystrixstudio.pvpmanager.mixin;

import com.mystrixstudio.pvpmanager.GlobalPvpManager;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hace que el estado runtime del mod sea la autoridad global para las
 * comprobaciones vanilla de PvP, sin reescribir server.properties.
 */
@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {

    @Inject(method = "isPvpAllowed", at = @At("HEAD"), cancellable = true)
    private void pvpmanagerMystrix$overridePvpState(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(GlobalPvpManager.isEnabled());
    }
}
