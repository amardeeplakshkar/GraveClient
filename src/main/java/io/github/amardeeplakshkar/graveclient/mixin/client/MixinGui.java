package io.github.amardeeplakshkar.graveclient.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import io.github.amardeeplakshkar.graveclient.client.gui.MainMenuReplacement;
import io.github.amardeeplakshkar.graveclient.client.gui.pausescreen.PauseRouter;
import io.github.amardeeplakshkar.graveclient.client.gui.pausescreen.PauseStage;
import io.github.amardeeplakshkar.graveclient.client.gui.screens.Routed;
import io.github.amardeeplakshkar.graveclient.client.gui.screens.ScreenRouter;
import io.github.amardeeplakshkar.graveclient.client.gui.screens.settings.SettingsMemory;
import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyScene;
import io.github.amardeeplakshkar.graveclient.mixin.client.access.MinecraftAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

//? if >= 26.2 {
import net.minecraft.client.gui.Gui;
//?}

//? if = 26.2 {
/*import net.minecraft.client.gui.screens.MultiplayerOptionsScreen;
*///?}

//? if < 26.3 {
/*import io.github.amardeeplakshkar.graveclient.client.PolyPlusPauseConfig;
import io.github.amardeeplakshkar.graveclient.client.social.SocialOverlay;
import io.github.amardeeplakshkar.graveclient.client.utils.ClientPlatform;
import io.github.amardeeplakshkar.graveclient.privacy.PrivacyConsent;
*///?}

//? if < 26.2 && > 1.8.9 {
/*import net.minecraft.client.gui.screens.ShareToLanScreen;
*///?} elif = 1.8.9 {
/*import net.minecraft.client.gui.screen.menu.world.OpenToLanScreen;
*///?}

//? if >= 26.2 {
@Mixin(Gui.class)
//?} else {
/*@Mixin(Minecraft.class)
*///?}
public class MixinGui {
    //? if > 1.8.9 {
    @WrapMethod(method = "setScreen")
    //?} else {
    /*@WrapMethod(method = "openScreen")
    *///?}
    private void graveclient$replaceScreen(Screen screen, Operation<Void> original) {
        // on 26.3+ the LAN controls live inside World Options, so MixinWorldOptionsScreen handles them instead
        //? if = 26.2 {
        /*if (PolyPlusPauseConfig.getReplacePauseLanButton() && PrivacyConsent.allowsOnlineServices() && screen instanceof MultiplayerOptionsScreen) {
            SocialOverlay.INSTANCE.openHostCurrentWorld(ClientPlatform.INSTANCE.currentScreen());
            return;
        }
        *///?} elif < 26.2 && > 1.8.9 {
        /*if (PolyPlusPauseConfig.getReplacePauseLanButton() && PrivacyConsent.allowsOnlineServices() && screen instanceof ShareToLanScreen) {
            SocialOverlay.INSTANCE.openHostCurrentWorld(ClientPlatform.INSTANCE.currentScreen());
            return;
        }
        *///?} elif = 1.8.9 {
        /*if (PolyPlusPauseConfig.getReplacePauseLanButton() && PrivacyConsent.allowsOnlineServices() && screen instanceof OpenToLanScreen) {
            SocialOverlay.INSTANCE.openHostCurrentWorld(ClientPlatform.INSTANCE.currentScreen());
            return;
        }
        *///?}
        if (screen == null) screen = SettingsMemory.returning();
        screen = PauseRouter.replace(screen);
        PauseStage.onScreen(screen);
        screen = MainMenuReplacement.replaceLists(screen);
        Routed routed = ScreenRouter.route(screen);
        if (routed.getConsumed()) return;
        screen = routed.getScreen();
        if (MainMenuReplacement.enabled() && graveclient$opensTitleScreen(screen)) {
            if (!MainMenuReplacement.alreadyOpen()) {
                original.call(MainMenuReplacement.create());
            }
            return;
        }
        boolean leavingPause = PauseRouter.leaving(screen);
        original.call(screen);
        if (leavingPause) ((MinecraftAccessor) Minecraft.getInstance()).graveclient$setAttackDelay(0);
    }

    @Unique
    private static boolean graveclient$opensTitleScreen(Screen screen) {
        return screen instanceof TitleScreen || (screen == null && !LobbyScene.hasRealPlayer());
    }
}
