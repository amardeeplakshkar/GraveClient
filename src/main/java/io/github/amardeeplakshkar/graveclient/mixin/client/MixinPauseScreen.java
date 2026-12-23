package io.github.amardeeplakshkar.graveclient.mixin.client;

//? if < 26.3 && > 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import org.objectweb.asm.Opcodes;
import io.github.amardeeplakshkar.graveclient.client.PolyPlusPauseConfig;
import io.github.amardeeplakshkar.graveclient.privacy.PrivacyConsent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
*///?} elif = 1.8.9 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.menu.GameMenuScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import io.github.amardeeplakshkar.graveclient.client.PolyPlusPauseConfig;
import io.github.amardeeplakshkar.graveclient.client.gui.PauseMenuPanel;
import io.github.amardeeplakshkar.graveclient.mixin.client.access.ScreenAccessor;
import io.github.amardeeplakshkar.graveclient.privacy.PrivacyConsent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * Renames the pause menu's dedicated LAN button, and on 1.8.9 adds the player panel's buttons (see PauseMenuPanel).
 * On 26.3 this is inside the World Options screen (see MixinWorldOptionsScreen).
 */
//? if < 26.3 && > 1.8.9 {
/*@Mixin(PauseScreen.class)
*///?} elif = 1.8.9 {
/*@Mixin(GameMenuScreen.class)
*///?}
public class MixinPauseScreen {
    //? if < 26.3 && > 1.8.9 {
    /*@ModifyExpressionValue(
        method = "createPauseMenu",
        at = @At(
            value = "FIELD",
            //? if >= 26.2 {
            /^target = "Lnet/minecraft/client/gui/screens/PauseScreen;MULTIPLAYER_OPTIONS:Lnet/minecraft/network/chat/Component;",
            ^///?} else {
            target = "Lnet/minecraft/client/gui/screens/PauseScreen;SHARE_TO_LAN:Lnet/minecraft/network/chat/Component;",
            //?}
            opcode = Opcodes.GETSTATIC
        )
    )
    private Component graveclient$hostWorldLabel(Component original) {
        // on a server this button is vanilla's disabled LAN entry; the host flow only ever opens the local world
        return Minecraft.getInstance().hasSingleplayerServer()
            && PolyPlusPauseConfig.getReplacePauseLanButton()
            && PrivacyConsent.allowsOnlineServices()
            ? Component.translatable("graveclient.hostWorld")
            : original;
    }
    *///?} elif = 1.8.9 {
    /*@Inject(method = "init", at = @At("TAIL"))
    private void graveclient$hostWorldLabel(CallbackInfo ci) {
        // on a server this button is vanilla's disabled LAN entry; the host flow only ever opens the local world
        if (Minecraft.getInstance().getServer() == null) return;
        if (!PolyPlusPauseConfig.getReplacePauseLanButton() || !PrivacyConsent.allowsOnlineServices()) return;
        for (ButtonWidget button : ((ScreenAccessor) this).graveclient$buttons()) {
            if (button.id == 7) button.message = I18n.translate("graveclient.hostWorld");
        }
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void graveclient$addPlayerPanel(CallbackInfo ci) {
        PauseMenuPanel.addLegacyButtons((Screen) (Object) this);
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void graveclient$playerPanelButton(ButtonWidget button, CallbackInfo ci) {
        if (PauseMenuPanel.onLegacyButton((Screen) (Object) this, button.id)) ci.cancel();
    }
    *///?}
}
