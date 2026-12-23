package io.github.amardeeplakshkar.graveclient.mixin.client;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import io.github.amardeeplakshkar.graveclient.client.emoji.EmojiChatPicker;
import io.github.amardeeplakshkar.graveclient.client.emoji.EmojiRegistry;
import io.github.amardeeplakshkar.graveclient.client.emoji.EmojiOverlayAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//? if >= 26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}

//? if >= 1.21.10 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}

//? if < 26.1 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

@Mixin(ChatScreen.class)
public abstract class MixinChatScreen extends Screen implements EmojiOverlayAccess {
    @Shadow protected EditBox input;
    @Shadow private CommandSuggestions commandSuggestions;

    protected MixinChatScreen(Component title) {
        super(title);
    }

    @Unique private static final Pattern POLYPLUS_TOKEN = Pattern.compile("(?<![A-Za-z0-9_:/.+\\-]):([a-z0-9_+\\-]{2,})$");
    @Unique private static final int POLYPLUS_MAX = 10;
    @Unique private static final int POLYPLUS_LINE_H = 12;
    @Unique private static final int POLYPLUS_CHAT_BACKGROUND = 0x80000000;

    @Unique private final EmojiChatPicker graveclient$picker = new EmojiChatPicker();

    @Unique private List<String> graveclient$suggestions = Collections.emptyList();
    @Unique private int graveclient$selected = 0;
    @Unique private int graveclient$tokenStart = -1;
    @Unique private String graveclient$token = null;
    @Unique private int graveclient$dismissedStart = -1;

    @Override
    public boolean graveclient$emojiOverlayOpen() {
        return graveclient$picker.isOpen() || !graveclient$suggestions.isEmpty();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void graveclient$installEmojiFormatter(CallbackInfo ci) {
        if (input == null) return;
        //? if >= 1.21.10 {
        input.addFormatter((str, offset) -> graveclient$formatInput(str));
        //?} else {
        /*input.setFormatter((str, offset) -> graveclient$formatInput(str));
        *///?}
    }

    @Unique
    private FormattedCharSequence graveclient$formatInput(String str) {
        if (EmojiRegistry.enabled()) {
            FormattedCharSequence styled = EmojiRegistry.styleInput(str, Style.EMPTY);
            if (styled != null) return styled;
        }
        return FormattedCharSequence.forward(str, Style.EMPTY);
    }

    @Unique
    private void graveclient$refresh() {
        graveclient$suggestions = Collections.emptyList();
        graveclient$tokenStart = -1;
        if (input == null || !EmojiRegistry.enabled()) {
            graveclient$token = null;
            return;
        }
        if (commandSuggestions != null && commandSuggestions.isVisible()) {
            graveclient$token = null;
            return;
        }
        String value = input.getValue();
        int cursor = Math.min(input.getCursorPosition(), value.length());
        Matcher m = POLYPLUS_TOKEN.matcher(value.substring(0, cursor));
        if (!m.find()) {
            graveclient$dismissedStart = -1;
            graveclient$token = null;
            return;
        }
        if (m.start() == graveclient$dismissedStart) {
            graveclient$token = null;
            return;
        }
        graveclient$dismissedStart = -1;
        String prefix = m.group(1);
        List<String> found = EmojiRegistry.completions(prefix, POLYPLUS_MAX);
        if (found.isEmpty()) {
            graveclient$token = null;
            return;
        }
        if (!prefix.equals(graveclient$token)) {
            graveclient$selected = 0;
            graveclient$token = prefix;
        }
        graveclient$suggestions = found;
        graveclient$tokenStart = m.start();
        if (graveclient$selected >= found.size()) graveclient$selected = 0;
    }

    @Unique
    private boolean graveclient$accept() {
        if (graveclient$suggestions.isEmpty() || graveclient$tokenStart < 0) return false;
        String alias = graveclient$suggestions.get(graveclient$selected);
        String value = input.getValue();
        int cursor = Math.min(input.getCursorPosition(), value.length());
        String before = value.substring(0, graveclient$tokenStart);
        String after = value.substring(cursor);
        String insert = ":" + alias + ":";
        input.setValue(before + insert + after);
        input.setCursorPosition((before + insert).length());
        graveclient$suggestions = Collections.emptyList();
        graveclient$tokenStart = -1;
        graveclient$token = null;
        return true;
    }

    @Unique
    private boolean graveclient$handleKey(int key, boolean shiftDown) {
        if (graveclient$picker.handleKey(key, shiftDown, this::graveclient$insertEmoji)) return true;
        if (graveclient$suggestions.isEmpty()) return false;
        int n = graveclient$suggestions.size();
        switch (key) {
            case InputConstants.KEY_UP:
                graveclient$selected = (graveclient$selected - 1 + n) % n;
                return true;
            case InputConstants.KEY_DOWN:
                graveclient$selected = (graveclient$selected + 1) % n;
                return true;
            case InputConstants.KEY_TAB:
            case InputConstants.KEY_RETURN:
            case InputConstants.KEY_NUMPADENTER:
                return graveclient$accept();
            case InputConstants.KEY_ESCAPE:
                graveclient$dismissedStart = graveclient$tokenStart;
                graveclient$suggestions = Collections.emptyList();
                graveclient$tokenStart = -1;
                graveclient$token = null;
                return true;
            default:
                return false;
        }
    }

    @Inject(
        //? if >= 26.4 {
        method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
        //?} elif >= 26.1 {
        /*method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
        *///?} else {
        /*method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
        *///?}
        at = @At("TAIL")
    )
    private void graveclient$renderEmoji(
        //? if >= 26.1 {
        GuiGraphicsExtractor graphics,
        //?} else {
        /*GuiGraphics graphics,
        *///?}
        //? if < 26.4
        //int mouseX, int mouseY, float delta,
        CallbackInfo ci
    ) {
        // Vanilla draws chat lines in this same stratum, and text renders after all fills in a stratum,
        // so without this the chat text shows on top of the picker panel and suggestion list.
        //? if >= 1.21.6
        graphics.nextStratum();
        Font font = Minecraft.getInstance().font;
        if (input != null && EmojiRegistry.enabled()) {
            graveclient$picker.layout(input.getX(), input.getY(), input.getWidth());
            //? if >= 26.4 {
            graveclient$picker.render(graphics, font, graphics.mouseX(), graphics.mouseY());
            //?} else
            //graveclient$picker.render(graphics, font, mouseX, mouseY);
        }
        graveclient$refresh();
        if (graveclient$suggestions.isEmpty() || graveclient$picker.isOpen()) return;
        int x = input.getX();
        int bottom = input.getY() - 2;
        int top = bottom - graveclient$suggestions.size() * POLYPLUS_LINE_H;
        int width = 0;
        for (String a : graveclient$suggestions) width = Math.max(width, font.width(EmojiRegistry.suggestionRow(a)));
        width += 6;
        graphics.fill(x, top, x + width, bottom, Minecraft.getInstance().options.getBackgroundColor(POLYPLUS_CHAT_BACKGROUND));
        for (int i = 0; i < graveclient$suggestions.size(); i++) {
            int rowY = top + i * POLYPLUS_LINE_H;
            if (i == graveclient$selected) graphics.fill(x, rowY, x + width, rowY + POLYPLUS_LINE_H, 0x40FFFFFF);
            int color = i == graveclient$selected ? 0xFFFFFF00 : 0xFFAAAAAA;
            //? if >= 26.1 {
            graphics.text(font, EmojiRegistry.suggestionRow(graveclient$suggestions.get(i)), x + 3, rowY + 2, color);
            //?} else {
            /*graphics.drawString(font, EmojiRegistry.suggestionRow(graveclient$suggestions.get(i)), x + 3, rowY + 2, color);
            *///?}
        }
    }

    //? if >= 1.21.10 {
    @Override
    public boolean charTyped(CharacterEvent event) {
        return graveclient$picker.charTyped(event.codepoint()) || super.charTyped(event);
    }
    //?} else {
    /*@Override
    public boolean charTyped(char codepoint, int modifiers) {
        return graveclient$picker.charTyped(codepoint) || super.charTyped(codepoint, modifiers);
    }
    *///?}

    @WrapMethod(
        //? if >= 1.21.10 {
        method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"
        //?} else {
        /*method = "keyPressed(III)Z"
        *///?}
    )
    //? if >= 1.21.10 {
    private boolean graveclient$keyPressed(KeyEvent event, Operation<Boolean> original) {
        return graveclient$handleKey(event.key(), event.hasShiftDown()) || original.call(event);
    }
    //?} else {
    /*private boolean graveclient$keyPressed(int key, int scan, int mods, Operation<Boolean> original) {
        return graveclient$handleKey(key, Screen.hasShiftDown()) || original.call(key, scan, mods);
    }
    *///?}

    @Unique
    private boolean graveclient$emojiClicked(double mouseX, double mouseY, int button, boolean shiftDown) {
        if (input == null || !EmojiRegistry.enabled()) return false;
        graveclient$picker.layout(input.getX(), input.getY(), input.getWidth());
        return graveclient$picker.mouseClicked(mouseX, mouseY, button, shiftDown, this::graveclient$insertEmoji);
    }

    @Unique
    private boolean graveclient$emojiScrolled(double mouseX, double mouseY, double deltaY) {
        if (input == null || !EmojiRegistry.enabled()) return false;
        graveclient$picker.layout(input.getX(), input.getY(), input.getWidth());
        return graveclient$picker.mouseScrolled(mouseX, mouseY, deltaY);
    }

    @Unique
    private void graveclient$insertEmoji(String alias) {
        String value = input.getValue();
        int cursor = Math.min(input.getCursorPosition(), value.length());
        String insert = ":" + alias + ":";
        input.setValue(value.substring(0, cursor) + insert + value.substring(cursor));
        input.setCursorPosition(cursor + insert.length());
    }

    @WrapMethod(
        //? if >= 1.21.10 {
        method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"
        //?} else {
        /*method = "mouseClicked(DDI)Z"
        *///?}
    )
    //? if >= 1.21.10 {
    private boolean graveclient$mouseClicked(MouseButtonEvent event, boolean doubleClick, Operation<Boolean> original) {
        if (graveclient$emojiClicked(event.x(), event.y(), event.button(), event.hasShiftDown())) return true;
        return original.call(event, doubleClick);
    }
    //?} else {
    /*private boolean graveclient$mouseClicked(double mouseX, double mouseY, int button, Operation<Boolean> original) {
        if (graveclient$emojiClicked(mouseX, mouseY, button, Screen.hasShiftDown())) return true;
        return original.call(mouseX, mouseY, button);
    }
    *///?}

    @WrapMethod(method = "mouseScrolled(DDDD)Z")
    private boolean graveclient$mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY, Operation<Boolean> original) {
        if (graveclient$emojiScrolled(mouseX, mouseY, deltaY)) return true;
        return original.call(mouseX, mouseY, deltaX, deltaY);
    }
}
//?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.game.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.TextRenderer;
import org.lwjgl.input.Mouse;
import com.mojang.blaze3d.platform.InputConstants;
import org.polyfrost.oneconfig.internal.legacy.KeyCodes;
import io.github.amardeeplakshkar.graveclient.client.emoji.EmojiChatPicker;
import io.github.amardeeplakshkar.graveclient.client.emoji.EmojiRegistry;
import io.github.amardeeplakshkar.graveclient.client.emoji.EmojiOverlayAccess;
import io.github.amardeeplakshkar.graveclient.client.emoji.PickerGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Mixin(ChatScreen.class)
public abstract class MixinChatScreen extends Screen implements EmojiOverlayAccess {
    @Shadow protected TextFieldWidget chatField;

    @Unique private static final Pattern POLYPLUS_TOKEN = Pattern.compile("(?<![A-Za-z0-9_:/.+\\-]):([a-z0-9_+\\-]{2,})$");
    @Unique private static final int POLYPLUS_MAX = 10;
    @Unique private static final int POLYPLUS_LINE_H = 12;
    @Unique private static final int POLYPLUS_CHAT_BACKGROUND = 0x80000000;

    @Unique private final EmojiChatPicker graveclient$picker = new EmojiChatPicker();

    @Unique private List<String> graveclient$suggestions = Collections.emptyList();
    @Unique private int graveclient$selected = 0;
    @Unique private int graveclient$tokenStart = -1;
    @Unique private String graveclient$token = null;
    @Unique private int graveclient$dismissedStart = -1;

    @Override
    public boolean graveclient$emojiOverlayOpen() {
        return graveclient$picker.isOpen() || !graveclient$suggestions.isEmpty();
    }

    @Unique
    private void graveclient$layout() {
        graveclient$picker.layout(chatField.x, chatField.y, chatField.getInnerWidth());
    }

    @Unique
    private void graveclient$refresh() {
        graveclient$suggestions = Collections.emptyList();
        graveclient$tokenStart = -1;
        if (chatField == null || !EmojiRegistry.enabled()) {
            graveclient$token = null;
            return;
        }
        String value = chatField.getText();
        int cursor = Math.min(chatField.getCursor(), value.length());
        Matcher m = POLYPLUS_TOKEN.matcher(value.substring(0, cursor));
        if (!m.find()) {
            graveclient$dismissedStart = -1;
            graveclient$token = null;
            return;
        }
        if (m.start() == graveclient$dismissedStart) {
            graveclient$token = null;
            return;
        }
        graveclient$dismissedStart = -1;
        String prefix = m.group(1);
        List<String> found = EmojiRegistry.completions(prefix, POLYPLUS_MAX);
        if (found.isEmpty()) {
            graveclient$token = null;
            return;
        }
        if (!prefix.equals(graveclient$token)) {
            graveclient$selected = 0;
            graveclient$token = prefix;
        }
        graveclient$suggestions = found;
        graveclient$tokenStart = m.start();
        if (graveclient$selected >= found.size()) graveclient$selected = 0;
    }

    @Unique
    private boolean graveclient$accept() {
        if (graveclient$suggestions.isEmpty() || graveclient$tokenStart < 0) return false;
        String alias = graveclient$suggestions.get(graveclient$selected);
        String value = chatField.getText();
        int cursor = Math.min(chatField.getCursor(), value.length());
        String before = value.substring(0, graveclient$tokenStart);
        String after = value.substring(cursor);
        String insert = ":" + alias + ":";
        chatField.setText(before + insert + after);
        chatField.setCursor((before + insert).length());
        graveclient$suggestions = Collections.emptyList();
        graveclient$tokenStart = -1;
        graveclient$token = null;
        return true;
    }

    @Unique
    private boolean graveclient$handleKey(int key, boolean shiftDown) {
        if (graveclient$picker.handleKey(key, shiftDown, this::graveclient$insertEmoji)) return true;
        if (graveclient$suggestions.isEmpty()) return false;
        int n = graveclient$suggestions.size();
        switch (key) {
            case InputConstants.KEY_UP:
                graveclient$selected = (graveclient$selected - 1 + n) % n;
                return true;
            case InputConstants.KEY_DOWN:
                graveclient$selected = (graveclient$selected + 1) % n;
                return true;
            case InputConstants.KEY_TAB:
            case InputConstants.KEY_RETURN:
            case InputConstants.KEY_NUMPADENTER:
                return graveclient$accept();
            case InputConstants.KEY_ESCAPE:
                graveclient$dismissedStart = graveclient$tokenStart;
                graveclient$suggestions = Collections.emptyList();
                graveclient$tokenStart = -1;
                graveclient$token = null;
                return true;
            default:
                return false;
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void graveclient$renderEmoji(int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TextRenderer font = Minecraft.getInstance().textRenderer;
        if (chatField != null && EmojiRegistry.enabled()) {
            graveclient$layout();
            graveclient$picker.render(PickerGraphics.INSTANCE, font, mouseX, mouseY);
        }
        graveclient$refresh();
        if (graveclient$suggestions.isEmpty() || graveclient$picker.isOpen()) return;
        int x = chatField.x;
        int bottom = chatField.y - 2;
        int top = bottom - graveclient$suggestions.size() * POLYPLUS_LINE_H;
        int width = 0;
        for (String a : graveclient$suggestions) width = Math.max(width, font.getWidth(EmojiRegistry.suggestionText(a)));
        width += 6;
        GuiElement.fill(x, top, x + width, bottom, POLYPLUS_CHAT_BACKGROUND);
        for (int i = 0; i < graveclient$suggestions.size(); i++) {
            int rowY = top + i * POLYPLUS_LINE_H;
            if (i == graveclient$selected) GuiElement.fill(x, rowY, x + width, rowY + POLYPLUS_LINE_H, 0x40FFFFFF);
            int color = i == graveclient$selected ? 0xFFFFFF00 : 0xFFAAAAAA;
            font.drawWithShadow(EmojiRegistry.suggestionText(graveclient$suggestions.get(i)), x + 3, rowY + 2, color);
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void graveclient$keyPressed(char chr, int key, CallbackInfo ci) {
        if (graveclient$handleKey(KeyCodes.fromLegacy(key).getValue(), Screen.isShiftDown())
                || (chr >= ' ' && graveclient$picker.charTyped(chr))) {
            ci.cancel();
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void graveclient$mouseClicked(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (chatField == null || !EmojiRegistry.enabled()) return;
        graveclient$layout();
        if (graveclient$picker.mouseClicked(mouseX, mouseY, KeyCodes.mouseFromLegacy(button), Screen.isShiftDown(), this::graveclient$insertEmoji)) ci.cancel();
    }

    @Inject(method = "handleMouse", at = @At("HEAD"), cancellable = true)
    private void graveclient$mouseScrolled(CallbackInfo ci) {
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0 || chatField == null || !EmojiRegistry.enabled()) return;
        int mouseX = Mouse.getEventX() * this.width / this.minecraft.width;
        int mouseY = this.height - Mouse.getEventY() * this.height / this.minecraft.height - 1;
        graveclient$layout();
        if (graveclient$picker.mouseScrolled(mouseX, mouseY, wheel)) ci.cancel();
    }

    @Unique
    private void graveclient$insertEmoji(String alias) {
        String value = chatField.getText();
        int cursor = Math.min(chatField.getCursor(), value.length());
        String insert = ":" + alias + ":";
        chatField.setText(value.substring(0, cursor) + insert + value.substring(cursor));
        chatField.setCursor(cursor + insert.length());
    }
}
*///?}
