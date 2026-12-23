package io.github.amardeeplakshkar.graveclient.mixin.client;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screen.menu.options.ControlsOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.GameOptions;
import io.github.amardeeplakshkar.graveclient.client.features.PylonRawInput;
import io.github.amardeeplakshkar.graveclient.client.features.SensitivityConverter;
import io.github.amardeeplakshkar.graveclient.client.gui.SensitivityConverterScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ControlsOptionsScreen.class)
public abstract class MixinControlsOptionsScreen extends Screen {
    @Unique
    private static final int graveclient$CONVERT_BUTTON = 8675310;

    @Shadow
    private GameOptions options;

    @Inject(method = "init", at = @At("RETURN"))
    private void graveclient$addConvertButton(CallbackInfo ci) {
        if (PylonRawInput.isAvailable()) {
            this.buttons.add(new ButtonWidget(graveclient$CONVERT_BUTTON, this.width / 2 + 5, 18 + 24, 150, 20, graveclient$rawInputLabel()));
            return;
        }
        if (!SensitivityConverter.INSTANCE.isWindows()) return;
        this.buttons.add(new ButtonWidget(graveclient$CONVERT_BUTTON, this.width / 2 + 5, 18 + 24, 150, 20, "Convert Sensitivity..."));
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void graveclient$openConverter(ButtonWidget button, CallbackInfo ci) {
        if (button.id != graveclient$CONVERT_BUTTON) return;
        ci.cancel();

        if (PylonRawInput.isAvailable()) {
            PylonRawInput.setEnabled(!PylonRawInput.getEnabled());
            button.message = graveclient$rawInputLabel();
            return;
        }
        this.minecraft.openScreen(new SensitivityConverterScreen(this, this.options));
    }

    @Unique
    private static String graveclient$rawInputLabel() {
        return "Raw Input: " + (PylonRawInput.getEnabled() ? "ON" : "OFF");
    }
}
*///?}
