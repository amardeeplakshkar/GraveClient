package io.github.amardeeplakshkar.graveclient.mixin.client;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screen.menu.options.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import io.github.amardeeplakshkar.graveclient.client.PolyPlusScreensConfig;
import io.github.amardeeplakshkar.graveclient.compat.CeraCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class MixinOptionsScreen extends Screen {
    @Unique
    private static final int[] graveclient$REMOVED_BUTTONS = {107, 104};

    @Unique
    private static final int[] graveclient$GRID_BUTTONS = {110, 106, 101, 100, 102, 103, 105, CeraCompat.SHADER_PACKS_BUTTON_ID, 8675309};

    @Unique
    private static final int graveclient$BROADCAST_BUTTON = 107;

    @Unique
    private static final int graveclient$DONE_BUTTON = 200;

    @Unique
    private static final int graveclient$HEADER = 61;

    @Unique
    private static final int graveclient$FOOTER = 33;

    @Unique
    private static final int graveclient$TITLE_Y = (graveclient$HEADER - (9 + 8 + 20)) / 2;

    @Unique
    private static final int graveclient$TOP_ROW_Y = graveclient$TITLE_Y + 9 + 8;

    @ModifyExpressionValue(method = "render", at = @At(value = "CONSTANT", args = "intValue=15"))
    private int graveclient$modernTitleY(int y) {
        return PolyPlusScreensConfig.getModernOptionsLayout() ? graveclient$TITLE_Y : y;
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void graveclient$removeDeadSettings(CallbackInfo ci) {
        graveclient$addShaderPacksButton();
        if (!PolyPlusScreensConfig.getModernOptionsLayout()) return;
        for (int id : graveclient$REMOVED_BUTTONS) {
            for (int i = 0; i < this.buttons.size(); i++) {
                if (this.buttons.get(i).id == id) {
                    this.buttons.remove(i);
                    break;
                }
            }
        }

        for (ButtonWidget button : this.buttons) {
            if (button.y == this.height / 6 - 12) {
                button.x += button.x < this.width / 2 ? 1 : -1;
                button.y = graveclient$TOP_ROW_Y;
            }
        }

        int count = 0;
        for (ButtonWidget button : this.buttons) {
            for (int id : graveclient$GRID_BUTTONS) {
                if (button.id == id) count++;
            }
        }
        int gridTop = Math.min(graveclient$HEADER + 30, this.height - graveclient$FOOTER - 24 * ((count + 1) / 2));

        int slot = 0;
        for (int id : graveclient$GRID_BUTTONS) {
            for (ButtonWidget button : this.buttons) {
                if (button.id != id) continue;
                button.x = this.width / 2 - 154 + slot % 2 * 158;
                button.y = gridTop + 24 * (slot / 2);
                slot++;
                break;
            }
        }

        for (ButtonWidget button : this.buttons) {
            if (button.id == graveclient$DONE_BUTTON) {
                button.y = this.height - graveclient$FOOTER + (graveclient$FOOTER - 20) / 2;
                break;
            }
        }
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"))
    private void graveclient$openShaderPacks(ButtonWidget button, CallbackInfo ci) {
        if (button.id != CeraCompat.SHADER_PACKS_BUTTON_ID || !button.active) return;
        Screen screen = CeraCompat.shaderPacksScreen(this);
        if (screen != null) this.minecraft.openScreen(screen);
    }

    @Unique
    private void graveclient$addShaderPacksButton() {
        if (!CeraCompat.hasShaderPacks()) return;
        int x = this.width / 2 + 5;
        int y = this.height / 6 + 72 - 6;
        for (int i = 0; i < this.buttons.size(); i++) {
            ButtonWidget button = this.buttons.get(i);
            if (button.id == graveclient$BROADCAST_BUTTON) {
                x = button.x;
                y = button.y;
                this.buttons.remove(i);
                break;
            }
        }
        this.buttons.add(new ButtonWidget(CeraCompat.SHADER_PACKS_BUTTON_ID, x, y, 150, 20, I18n.translate("graveclient.options.shaderPacks")));
    }
}
*///?}
