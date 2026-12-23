package io.github.amardeeplakshkar.graveclient.mixin.compat.renderscale;

//? if >= 1.21.4 {
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.zelo.renderscale.RenderScale", remap = false)
public abstract class MixinRenderScaleLobby {
    @Unique private boolean graveclient$lobbyNative;
    @Unique private boolean graveclient$targetReady;
    @Unique private boolean graveclient$skippedScale;

    @Shadow public abstract void resizeRenderTarget();

    @Inject(method = "getRenderScaleFactor", at = @At("HEAD"), cancellable = true, require = 0)
    private void graveclient$nativeLobby(CallbackInfoReturnable<Double> cir) {
        if (LobbyScene.showing()) cir.setReturnValue(1.0);
    }

    @Inject(method = "setShouldScale", at = @At("HEAD"), cancellable = true, require = 0)
    private void graveclient$keepLobbyTarget(boolean shouldScale, CallbackInfo ci) {
        if (shouldScale) {
            graveclient$skippedScale = graveclient$targetReady && LobbyScene.showing();
            graveclient$targetReady = true;
            if (graveclient$skippedScale) ci.cancel();
        } else if (graveclient$skippedScale) {
            graveclient$skippedScale = false;
            ci.cancel();
        }
    }

    @Inject(method = "updateDynamicScale", at = @At("RETURN"), require = 0)
    private void graveclient$resizeForLobby(CallbackInfo ci) {
        boolean lobby = LobbyScene.showing();
        if (lobby == graveclient$lobbyNative) return;
        graveclient$lobbyNative = lobby;
        resizeRenderTarget();
    }
}
//?}
