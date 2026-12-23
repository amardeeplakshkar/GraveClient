package io.github.amardeeplakshkar.graveclient.mixin.client;

//? if >= 26.3 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.WorldOptionsScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import io.github.amardeeplakshkar.graveclient.client.PolyPlusPauseConfig;
import io.github.amardeeplakshkar.graveclient.client.social.SocialOverlay;
import io.github.amardeeplakshkar.graveclient.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
//?}

/**
 * 26.3 moved the Open to LAN flow into World Options, so that screen's Multiplayer section is swapped for
 * the GraveClient host flow.
 */
//? if >= 26.3 {
@Mixin(WorldOptionsScreen.class)
//?}
public class MixinWorldOptionsScreen {
    //? if >= 26.3 {
    @WrapMethod(method = "multiplayerOptions")
    private void graveclient$replaceMultiplayerOptions(LinearLayout content, IntegratedServer server, Operation<Void> original) {
        // once published, vanilla's section is the only way to change the port, guest access, or stop hosting
        if (!PolyPlusPauseConfig.getReplacePauseLanButton() || server.isPublished()) {
            original.call(content, server);
            return;
        }
        content.addChild(
            Button.builder(
                    Component.translatable("graveclient.hostWorld"),
                    button -> SocialOverlay.INSTANCE.openHostCurrentWorld(ClientPlatform.INSTANCE.currentScreen())
                )
                .width(308)
                .build()
        );
    }
    //?}
}
