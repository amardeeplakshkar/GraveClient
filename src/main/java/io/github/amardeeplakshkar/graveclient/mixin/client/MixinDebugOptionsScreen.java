package io.github.amardeeplakshkar.graveclient.mixin.client;

//? if >= 1.21.10 {
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.debug.DebugOptionsScreen;
import net.minecraft.network.chat.Component;
import io.github.amardeeplakshkar.graveclient.client.gui.PolyPlusLobbyScreen;
import io.github.amardeeplakshkar.graveclient.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// F3+F6 opens this over the lobby; vanilla closes it to no screen, which would rebuild the lobby from scratch.
@Mixin(DebugOptionsScreen.class)
public abstract class MixinDebugOptionsScreen extends Screen {
    @Unique
    private Screen graveclient$lobby;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void graveclient$rememberLobby(CallbackInfo ci) {
        if (ClientPlatform.INSTANCE.currentScreen() instanceof GraveClientLobbyScreen lobby) graveclient$lobby = lobby;
    }

    protected MixinDebugOptionsScreen(Component title) {
        super(title);
    }

    // DebugOptionsScreen inherits onClose, so it is declared here rather than injected.
    @Override
    public void onClose() {
        if (graveclient$lobby != null) ClientPlatform.INSTANCE.setScreen(graveclient$lobby);
        else super.onClose();
    }
}
//?}
