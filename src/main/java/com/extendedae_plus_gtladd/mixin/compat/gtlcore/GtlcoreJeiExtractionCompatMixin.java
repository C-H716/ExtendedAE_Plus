package com.extendedae_plus_gtladd.mixin.compat.gtlcore;

import net.minecraftforge.client.event.ScreenEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.gtlcore.gtlcore.client.forge.ForgeClientEventListener", remap = false)
public abstract class GtlcoreJeiExtractionCompatMixin {

    @Inject(
        method = "onJeiWirelessExtractMousePressed",
        at = @At("HEAD"),
        cancellable = true,
        require = 0,
        remap = false
    )
    private static void eap$disableGtlcoreJeiExtraction(ScreenEvent.MouseButtonPressed.Pre event, CallbackInfo ci) {
        ci.cancel();
    }
}
