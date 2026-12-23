package io.github.amardeeplakshkar.graveclient.mixin.compat.polytime;

//? if >= 26.3 {
import net.minecraft.client.ClientClockManager;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientClockManager.ClientClockInstance.class)
public class MixinPolyTimeClockInstance {
    @Shadow private long totalTicks;

    @Inject(method = "totalTicks", at = @At("HEAD"), cancellable = true)
    private void graveclient$lobbyClock(CallbackInfoReturnable<Long> cir) {
        if (LobbyScene.terrainActive()) cir.setReturnValue(this.totalTicks);
    }
}
//?}
