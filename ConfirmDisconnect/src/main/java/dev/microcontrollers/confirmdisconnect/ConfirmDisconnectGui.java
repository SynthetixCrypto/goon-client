package dev.microcontrollers.confirmdisconnect;

import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.menu.TitleScreen;
import net.minecraft.client.gui.screen.menu.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;

import java.io.IOException;

public class ConfirmDisconnectGui extends Screen {

    private final Screen parentScreen;

    public ConfirmDisconnectGui(Screen parentScreen) {
        this.parentScreen = parentScreen;
    }

    @Override
    public void init() {
        this.buttons.add(new ButtonWidget(0, width / 2 - 100, height / 2, 206, 20, "Disconnect"));
        this.buttons.add(new ButtonWidget(2, width / 2 - 100, height / 2 + 24, 206, 20, "Return"));
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTicks) {
        this.renderBackground();
        this.drawCenteredString(this.minecraft.textRenderer, "Would you like to disconnect?", width / 2, height / 2 - 24, -1);
        this.drawCenteredString(this.minecraft.textRenderer, "§eThis can be disabled in the config.", width / 2, height / 2 - 12, -1);
        super.render(mouseX, mouseY, partialTicks);
    }

    @SuppressWarnings("ConstantConditions")
    @Override
    protected void buttonClicked(ButtonWidget button)
    {
        switch (button.id) {
            case 0:
                button.active = false;
                this.minecraft.world.disconnect();
                this.minecraft.setWorld(null);
                this.minecraft.openScreen(new MultiplayerScreen(new TitleScreen()));
                break;

            case 2:
                this.minecraft.openScreen(this.parentScreen);
                break;
        }

        super.buttonClicked(button);
    }

    @Override
    protected void keyPressed(char typedChar, int keyCode)
    {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            this.minecraft.openScreen(this.parentScreen);
        }

        super.keyPressed(typedChar, keyCode);
    }
}

