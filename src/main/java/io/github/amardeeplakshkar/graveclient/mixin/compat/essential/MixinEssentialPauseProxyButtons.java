package io.github.amardeeplakshkar.graveclient.mixin.compat.essential;

import com.bawnorton.mixinsquared.TargetHandler;
import net.minecraft.client.gui.screens.PauseScreen;
import io.github.amardeeplakshkar.graveclient.client.gui.pausescreen.PauseCaptureInit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PauseScreen.class, priority = 1500)
public class MixinEssentialPauseProxyButtons {
    @TargetHandler(mixin = "gg.essential.mixins.transformers.client.gui.MixinGuiPauseMenu_ProxyButtons", name = "addProxyButtons")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, require = 0, expect = 0)
    private void graveclient$skipOnPauseCapture(CallbackInfo ci) {
        if (PauseCaptureInit.getRunning()) ci.cancel();
    }
}
