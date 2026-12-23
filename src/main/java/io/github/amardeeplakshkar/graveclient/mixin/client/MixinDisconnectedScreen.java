package io.github.amardeeplakshkar.graveclient.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import io.github.amardeeplakshkar.graveclient.client.launcher.SessionRefresh;
import io.github.amardeeplakshkar.graveclient.client.launcher.SessionRefreshPrompt;
import io.github.amardeeplakshkar.graveclient.client.network.p2p.P2PSessionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class MixinDisconnectedScreen extends Screen {
    private MixinDisconnectedScreen(Component title) {
        super(title);
    }

    @Shadow
    @Final
    private LinearLayout layout;

    @Unique
    private boolean graveclient$promptResolved;

    @Unique
    private SessionRefreshPrompt graveclient$prompt;

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;allowsMultiplayer()Z"))
    private void graveclient$addRefreshSessionButton(CallbackInfo ci) {
        if (!this.graveclient$promptResolved) {
            this.graveclient$promptResolved = true;
            this.graveclient$prompt = SessionRefresh.createPrompt();
        }
        SessionRefreshPrompt prompt = this.graveclient$prompt;
        if (prompt == null) {
            return;
        }
        Button button = Button.builder(prompt.label(), pressed -> prompt.onPress()).width(200).build();
        this.layout.addChild(button);
        prompt.attach(button, this);
    }

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;allowsMultiplayer()Z"))
    private void graveclient$addRejoinButton(CallbackInfo ci) {
        if (!P2PSessionManager.canRejoin()) {
            return;
        }
        this.layout.addChild(Button.builder(Component.literal("Rejoin world"), pressed -> {
            P2PSessionManager.rejoin();
        }).width(200).build());
    }
}
//?} else {
/*import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import io.github.amardeeplakshkar.graveclient.client.launcher.SessionRefresh;
import io.github.amardeeplakshkar.graveclient.client.launcher.SessionRefreshPrompt;
import io.github.amardeeplakshkar.graveclient.client.network.p2p.P2PSessionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class MixinDisconnectedScreen extends Screen {
    @Unique
    private static final int POLYPLUS_REFRESH_BUTTON_ID = 0x504C5553;

    @Unique
    private static final int POLYPLUS_REJOIN_BUTTON_ID = 0x504C5554;

    @Shadow
    private int textHeight;

    @Unique
    private boolean graveclient$promptResolved;

    @Unique
    private SessionRefreshPrompt graveclient$prompt;

    @Inject(method = "init", at = @At("TAIL"))
    private void graveclient$addRefreshSessionButton(CallbackInfo ci) {
        if (!this.graveclient$promptResolved) {
            this.graveclient$promptResolved = true;
            this.graveclient$prompt = SessionRefresh.createPrompt();
        }
        SessionRefreshPrompt prompt = this.graveclient$prompt;
        if (prompt == null) {
            return;
        }
        int y = this.height / 2 + this.textHeight / 2 + this.textRenderer.fontHeight + 24;
        ButtonWidget button = new ButtonWidget(POLYPLUS_REFRESH_BUTTON_ID, this.width / 2 - 100, y, prompt.label().getString());
        this.buttons.add(button);
        prompt.attach(button, this);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void graveclient$addRejoinButton(CallbackInfo ci) {
        if (!P2PSessionManager.canRejoin()) {
            return;
        }
        int rows = this.graveclient$prompt == null ? 1 : 2;
        int y = this.height / 2 + this.textHeight / 2 + this.textRenderer.fontHeight + 24 * rows;
        this.buttons.add(new ButtonWidget(POLYPLUS_REJOIN_BUTTON_ID, this.width / 2 - 100, y, "Rejoin world"));
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void graveclient$pressRejoinButton(ButtonWidget button, CallbackInfo ci) {
        if (button.id == POLYPLUS_REJOIN_BUTTON_ID) {
            P2PSessionManager.rejoin();
            ci.cancel();
        }
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void graveclient$pressRefreshSessionButton(ButtonWidget button, CallbackInfo ci) {
        if (button.id == POLYPLUS_REFRESH_BUTTON_ID && this.graveclient$prompt != null) {
            this.graveclient$prompt.onPress();
            ci.cancel();
        }
    }
}
*///?}
