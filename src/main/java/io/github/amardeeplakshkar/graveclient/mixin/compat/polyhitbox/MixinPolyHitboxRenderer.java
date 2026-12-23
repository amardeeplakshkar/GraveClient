package io.github.amardeeplakshkar.graveclient.mixin.compat.polyhitbox;

import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.polyfrost.polyhitbox.render.HitboxRenderer", remap = false)
public class MixinPolyHitboxRenderer {
    @Inject(method = "beginFrame", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private void graveclient$hideInLobby(CallbackInfoReturnable<Boolean> cir) {
        if (LobbyScene.terrainActive()) cir.setReturnValue(false);
    }
}
