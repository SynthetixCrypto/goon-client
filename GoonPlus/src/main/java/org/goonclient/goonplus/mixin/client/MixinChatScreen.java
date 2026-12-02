package org.goonclient.goonplus.mixin.client;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.goonclient.goonplus.client.emoji.EmojiChatPicker;
import org.goonclient.goonplus.client.emoji.EmojiRegistry;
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
public abstract class MixinChatScreen {
    @Shadow protected EditBox input;
    @Shadow private CommandSuggestions commandSuggestions;

    @Unique private static final Pattern GOONPLUS_TOKEN = Pattern.compile("(?<![A-Za-z0-9_:/.+\\-]):([a-z0-9_+\\-]{2,})$");
    @Unique private static final int GOONPLUS_MAX = 10;
    @Unique private static final int GOONPLUS_LINE_H = 12;
    @Unique private static final int GOONPLUS_CHAT_BACKGROUND = 0x80000000;

    @Unique private final EmojiChatPicker goonplus$picker = new EmojiChatPicker();

    @Unique private List<String> goonplus$suggestions = Collections.emptyList();
    @Unique private int goonplus$selected = 0;
    @Unique private int goonplus$tokenStart = -1;
    @Unique private String goonplus$token = null;

    @Inject(method = "init", at = @At("TAIL"))
    private void goonplus$installEmojiFormatter(CallbackInfo ci) {
        if (input == null) return;
        //? if >= 1.21.10 {
        input.addFormatter((str, offset) -> goonplus$formatInput(str));
        //?} else {
        /*input.setFormatter((str, offset) -> goonplus$formatInput(str));
        *///?}
    }

    @Unique
    private FormattedCharSequence goonplus$formatInput(String str) {
        if (EmojiRegistry.enabled()) {
            FormattedCharSequence styled = EmojiRegistry.styleInput(str, Style.EMPTY);
            if (styled != null) return styled;
        }
        return FormattedCharSequence.forward(str, Style.EMPTY);
    }

    @Unique
    private void goonplus$refresh() {
        goonplus$suggestions = Collections.emptyList();
        goonplus$tokenStart = -1;
        if (input == null || !EmojiRegistry.enabled()) {
            goonplus$token = null;
            return;
        }
        if (commandSuggestions != null && commandSuggestions.isVisible()) {
            goonplus$token = null;
            return;
        }
        String value = input.getValue();
        int cursor = Math.min(input.getCursorPosition(), value.length());
        Matcher m = GOONPLUS_TOKEN.matcher(value.substring(0, cursor));
        if (!m.find()) {
            goonplus$token = null;
            return;
        }
        String prefix = m.group(1);
        List<String> found = EmojiRegistry.completions(prefix, GOONPLUS_MAX);
        if (found.isEmpty()) {
            goonplus$token = null;
            return;
        }
        if (!prefix.equals(goonplus$token)) {
            goonplus$selected = 0;
            goonplus$token = prefix;
        }
        goonplus$suggestions = found;
        goonplus$tokenStart = m.start();
        if (goonplus$selected >= found.size()) goonplus$selected = 0;
    }

    @Unique
    private boolean goonplus$accept() {
        if (goonplus$suggestions.isEmpty() || goonplus$tokenStart < 0) return false;
        String alias = goonplus$suggestions.get(goonplus$selected);
        String value = input.getValue();
        int cursor = Math.min(input.getCursorPosition(), value.length());
        String before = value.substring(0, goonplus$tokenStart);
        String after = value.substring(cursor);
        String insert = ":" + alias + ":";
        input.setValue(before + insert + after);
        input.setCursorPosition((before + insert).length());
        goonplus$suggestions = Collections.emptyList();
        goonplus$tokenStart = -1;
        goonplus$token = null;
        return true;
    }

    @Unique
    private boolean goonplus$handleKey(int key, boolean shiftDown) {
        if (goonplus$picker.handleKey(key, shiftDown, this::goonplus$insertEmoji)) return true;
        if (goonplus$suggestions.isEmpty()) return false;
        int n = goonplus$suggestions.size();
        switch (key) {
            case InputConstants.KEY_UP:
                goonplus$selected = (goonplus$selected - 1 + n) % n;
                return true;
            case InputConstants.KEY_DOWN:
                goonplus$selected = (goonplus$selected + 1) % n;
                return true;
            case InputConstants.KEY_TAB:
            case InputConstants.KEY_RETURN:
            case InputConstants.KEY_NUMPADENTER:
                return goonplus$accept();
            case InputConstants.KEY_ESCAPE:
                goonplus$suggestions = Collections.emptyList();
                goonplus$tokenStart = -1;
                goonplus$token = null;
                return true;
            default:
                return false;
        }
    }

    @Inject(
        //? if >= 26.1 {
        method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
        //?} else {
        /*method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
        *///?}
        at = @At("TAIL")
    )
    private void goonplus$renderEmoji(
        //? if >= 26.1 {
        GuiGraphicsExtractor graphics,
        //?} else {
        /*GuiGraphics graphics,
        *///?}
        int mouseX, int mouseY, float delta, CallbackInfo ci
    ) {
        Font font = Minecraft.getInstance().font;
        if (input != null && EmojiRegistry.enabled()) {
            goonplus$picker.layout(input.getX(), input.getY(), input.getWidth());
            goonplus$picker.render(graphics, font, mouseX, mouseY);
        }
        goonplus$refresh();
        if (goonplus$suggestions.isEmpty() || goonplus$picker.isOpen()) return;
        int x = input.getX();
        int bottom = input.getY() - 2;
        int top = bottom - goonplus$suggestions.size() * GOONPLUS_LINE_H;
        int width = 0;
        for (String a : goonplus$suggestions) width = Math.max(width, font.width(EmojiRegistry.suggestionRow(a)));
        width += 6;
        graphics.fill(x, top, x + width, bottom, Minecraft.getInstance().options.getBackgroundColor(GOONPLUS_CHAT_BACKGROUND));
        for (int i = 0; i < goonplus$suggestions.size(); i++) {
            int rowY = top + i * GOONPLUS_LINE_H;
            if (i == goonplus$selected) graphics.fill(x, rowY, x + width, rowY + GOONPLUS_LINE_H, 0x40FFFFFF);
            int color = i == goonplus$selected ? 0xFFFFFF00 : 0xFFAAAAAA;
            //? if >= 26.1 {
            graphics.text(font, EmojiRegistry.suggestionRow(goonplus$suggestions.get(i)), x + 3, rowY + 2, color);
            //?} else {
            /*graphics.drawString(font, EmojiRegistry.suggestionRow(goonplus$suggestions.get(i)), x + 3, rowY + 2, color);
            *///?}
        }
    }

    //? if >= 1.21.10 {
    public boolean charTyped(CharacterEvent event) {
        if (goonplus$picker.charTyped(event.codepoint())) return true;
        GuiEventListener focused = ((Screen) (Object) this).getFocused();
        return focused != null && focused.charTyped(event);
    }
    //?} else {
    /*public boolean charTyped(char codepoint, int modifiers) {
        if (goonplus$picker.charTyped(codepoint)) return true;
        GuiEventListener focused = ((Screen) (Object) this).getFocused();
        return focused != null && focused.charTyped(codepoint, modifiers);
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
    private boolean goonplus$keyPressed(KeyEvent event, Operation<Boolean> original) {
        return goonplus$handleKey(event.key(), event.hasShiftDown()) || original.call(event);
    }
    //?} else {
    /*private boolean goonplus$keyPressed(int key, int scan, int mods, Operation<Boolean> original) {
        return goonplus$handleKey(key, Screen.hasShiftDown()) || original.call(key, scan, mods);
    }
    *///?}

    @Unique
    private boolean goonplus$emojiClicked(double mouseX, double mouseY, int button, boolean shiftDown) {
        if (input == null || !EmojiRegistry.enabled()) return false;
        goonplus$picker.layout(input.getX(), input.getY(), input.getWidth());
        return goonplus$picker.mouseClicked(mouseX, mouseY, button, shiftDown, this::goonplus$insertEmoji);
    }

    @Unique
    private boolean goonplus$emojiScrolled(double mouseX, double mouseY, double deltaY) {
        if (input == null || !EmojiRegistry.enabled()) return false;
        goonplus$picker.layout(input.getX(), input.getY(), input.getWidth());
        return goonplus$picker.mouseScrolled(mouseX, mouseY, deltaY);
    }

    @Unique
    private void goonplus$insertEmoji(String alias) {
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
    private boolean goonplus$mouseClicked(MouseButtonEvent event, boolean doubleClick, Operation<Boolean> original) {
        if (goonplus$emojiClicked(event.x(), event.y(), event.button(), event.hasShiftDown())) return true;
        return original.call(event, doubleClick);
    }
    //?} else {
    /*private boolean goonplus$mouseClicked(double mouseX, double mouseY, int button, Operation<Boolean> original) {
        if (goonplus$emojiClicked(mouseX, mouseY, button, Screen.hasShiftDown())) return true;
        return original.call(mouseX, mouseY, button);
    }
    *///?}

    @WrapMethod(method = "mouseScrolled(DDDD)Z")
    private boolean goonplus$mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY, Operation<Boolean> original) {
        if (goonplus$emojiScrolled(mouseX, mouseY, deltaY)) return true;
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
import org.goonclient.goonconfig.internal.legacy.KeyCodes;
import org.goonclient.goonplus.client.emoji.EmojiChatPicker;
import org.goonclient.goonplus.client.emoji.EmojiRegistry;
import org.goonclient.goonplus.client.emoji.PickerGraphics;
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
public abstract class MixinChatScreen extends Screen {
    @Shadow protected TextFieldWidget chatField;

    @Unique private static final Pattern GOONPLUS_TOKEN = Pattern.compile("(?<![A-Za-z0-9_:/.+\\-]):([a-z0-9_+\\-]{2,})$");
    @Unique private static final int GOONPLUS_MAX = 10;
    @Unique private static final int GOONPLUS_LINE_H = 12;
    @Unique private static final int GOONPLUS_CHAT_BACKGROUND = 0x80000000;

    @Unique private final EmojiChatPicker goonplus$picker = new EmojiChatPicker();

    @Unique private List<String> goonplus$suggestions = Collections.emptyList();
    @Unique private int goonplus$selected = 0;
    @Unique private int goonplus$tokenStart = -1;
    @Unique private String goonplus$token = null;

    @Unique
    private void goonplus$layout() {
        goonplus$picker.layout(chatField.x, chatField.y, chatField.getInnerWidth());
    }

    @Unique
    private void goonplus$refresh() {
        goonplus$suggestions = Collections.emptyList();
        goonplus$tokenStart = -1;
        if (chatField == null || !EmojiRegistry.enabled()) {
            goonplus$token = null;
            return;
        }
        String value = chatField.getText();
        int cursor = Math.min(chatField.getCursor(), value.length());
        Matcher m = GOONPLUS_TOKEN.matcher(value.substring(0, cursor));
        if (!m.find()) {
            goonplus$token = null;
            return;
        }
        String prefix = m.group(1);
        List<String> found = EmojiRegistry.completions(prefix, GOONPLUS_MAX);
        if (found.isEmpty()) {
            goonplus$token = null;
            return;
        }
        if (!prefix.equals(goonplus$token)) {
            goonplus$selected = 0;
            goonplus$token = prefix;
        }
        goonplus$suggestions = found;
        goonplus$tokenStart = m.start();
        if (goonplus$selected >= found.size()) goonplus$selected = 0;
    }

    @Unique
    private boolean goonplus$accept() {
        if (goonplus$suggestions.isEmpty() || goonplus$tokenStart < 0) return false;
        String alias = goonplus$suggestions.get(goonplus$selected);
        String value = chatField.getText();
        int cursor = Math.min(chatField.getCursor(), value.length());
        String before = value.substring(0, goonplus$tokenStart);
        String after = value.substring(cursor);
        String insert = ":" + alias + ":";
        chatField.setText(before + insert + after);
        chatField.setCursor((before + insert).length());
        goonplus$suggestions = Collections.emptyList();
        goonplus$tokenStart = -1;
        goonplus$token = null;
        return true;
    }

    @Unique
    private boolean goonplus$handleKey(int key, boolean shiftDown) {
        if (goonplus$picker.handleKey(key, shiftDown, this::goonplus$insertEmoji)) return true;
        if (goonplus$suggestions.isEmpty()) return false;
        int n = goonplus$suggestions.size();
        switch (key) {
            case InputConstants.KEY_UP:
                goonplus$selected = (goonplus$selected - 1 + n) % n;
                return true;
            case InputConstants.KEY_DOWN:
                goonplus$selected = (goonplus$selected + 1) % n;
                return true;
            case InputConstants.KEY_TAB:
            case InputConstants.KEY_RETURN:
            case InputConstants.KEY_NUMPADENTER:
                return goonplus$accept();
            case InputConstants.KEY_ESCAPE:
                goonplus$suggestions = Collections.emptyList();
                goonplus$tokenStart = -1;
                goonplus$token = null;
                return true;
            default:
                return false;
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void goonplus$renderEmoji(int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TextRenderer font = Minecraft.getInstance().textRenderer;
        if (chatField != null && EmojiRegistry.enabled()) {
            goonplus$layout();
            goonplus$picker.render(PickerGraphics.INSTANCE, font, mouseX, mouseY);
        }
        goonplus$refresh();
        if (goonplus$suggestions.isEmpty() || goonplus$picker.isOpen()) return;
        int x = chatField.x;
        int bottom = chatField.y - 2;
        int top = bottom - goonplus$suggestions.size() * GOONPLUS_LINE_H;
        int width = 0;
        for (String a : goonplus$suggestions) width = Math.max(width, font.getWidth(EmojiRegistry.suggestionText(a)));
        width += 6;
        GuiElement.fill(x, top, x + width, bottom, GOONPLUS_CHAT_BACKGROUND);
        for (int i = 0; i < goonplus$suggestions.size(); i++) {
            int rowY = top + i * GOONPLUS_LINE_H;
            if (i == goonplus$selected) GuiElement.fill(x, rowY, x + width, rowY + GOONPLUS_LINE_H, 0x40FFFFFF);
            int color = i == goonplus$selected ? 0xFFFFFF00 : 0xFFAAAAAA;
            font.drawWithShadow(EmojiRegistry.suggestionText(goonplus$suggestions.get(i)), x + 3, rowY + 2, color);
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void goonplus$keyPressed(char chr, int key, CallbackInfo ci) {
        if (goonplus$handleKey(KeyCodes.fromLegacy(key).getValue(), Screen.isShiftDown())
                || (chr >= ' ' && goonplus$picker.charTyped(chr))) {
            ci.cancel();
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void goonplus$mouseClicked(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (chatField == null || !EmojiRegistry.enabled()) return;
        goonplus$layout();
        if (goonplus$picker.mouseClicked(mouseX, mouseY, KeyCodes.mouseFromLegacy(button), Screen.isShiftDown(), this::goonplus$insertEmoji)) ci.cancel();
    }

    @Inject(method = "handleMouse", at = @At("HEAD"), cancellable = true)
    private void goonplus$mouseScrolled(CallbackInfo ci) {
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0 || chatField == null || !EmojiRegistry.enabled()) return;
        int mouseX = Mouse.getEventX() * this.width / this.minecraft.width;
        int mouseY = this.height - Mouse.getEventY() * this.height / this.minecraft.height - 1;
        goonplus$layout();
        if (goonplus$picker.mouseScrolled(mouseX, mouseY, wheel)) ci.cancel();
    }

    @Unique
    private void goonplus$insertEmoji(String alias) {
        String value = chatField.getText();
        int cursor = Math.min(chatField.getCursor(), value.length());
        String insert = ":" + alias + ":";
        chatField.setText(value.substring(0, cursor) + insert + value.substring(cursor));
        chatField.setCursor(cursor + insert.length());
    }
}
*///?}
