package org.goonclient.windowedfullscreen.hooks;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Utils;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.goonclient.windowedfullscreen.WindowedFullscreen;
import org.goonclient.windowedfullscreen.mixins.IMinecraft;
import org.goonclient.goonconfig.api.event.v1.events.TickEvent;
import org.goonclient.goonconfig.api.event.v1.invoke.impl.Subscribe;

import java.awt.*;

public class FullscreenHook {
    public static final FullscreenHook INSTANCE = new FullscreenHook();
    private static final Minecraft mc = Minecraft.getInstance();
    private static final IMinecraft mca = (IMinecraft) mc;

    private boolean lastFullscreen = false;

    public boolean fullscreen() {
        if (!WindowedFullscreen.config.windowedFullscreen || Utils.getOS() != Utils.OS.WINDOWS) {
            return false;
        }

        mca.setFullScreen(!mc.isFullscreen());

        boolean grabbed = Mouse.isGrabbed();
        if (grabbed)
            Mouse.setGrabbed(false);
        try {
            DisplayMode displayMode = Display.getDesktopDisplayMode();
            if (mc.isFullscreen()) {
                System.setProperty("org.lwjgl.opengl.Window.undecorated", "true");
                Display.setDisplayMode(displayMode);
                Display.setLocation(0, 0);
            } else {
                System.setProperty("org.lwjgl.opengl.Window.undecorated", "false");
                displayMode = new DisplayMode(mca.getTempDisplayWidth(), mca.getTempDisplayHeight());
                Display.setDisplayMode(displayMode);
                displayCommon();
            }
            Display.setFullscreen(false);

            mc.width = displayMode.getWidth();
            mc.height = displayMode.getHeight();
            if (mc.screen != null) {
                mca.invokeResize(mc.width, mc.height);
            } else {
                mca.invokeUpdateFramebufferSize();
            }
            INSTANCE.lastFullscreen = mc.isFullscreen(); // Forward so both behavior isn't ran
            mc.updateDisplay();
            Mouse.setCursorPosition(Display.getWidth() >> 1, Display.getHeight() >> 1); // window-relative centre
            if (grabbed)
                Mouse.setGrabbed(true);
            Display.setResizable(false);
            Display.setResizable(true);
            return true;
        } catch (RuntimeException e) {
            // TODO: Replace with a logger
            System.err.println("Failed to toggle fullscreen. " + e);
        }
        return false;
    }

    private void displayCommon() {
        Display.setResizable(false);
        Display.setResizable(true);
        Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (int) ((dimension.getWidth() - Display.getWidth()) / 2);
        int y = (int) ((dimension.getHeight() - Display.getHeight()) / 2);
        Display.setLocation(x, y);
    }

    @Subscribe
    public void tick(TickEvent event) {
        if (!WindowedFullscreen.config.windowedFullscreen) return;

        boolean fullScreenNow = Minecraft.getInstance().isFullscreen();
        if (lastFullscreen != fullScreenNow) {
            fix(fullScreenNow);
            lastFullscreen = fullScreenNow;
        }
    }

    public void fix(boolean fullscreen) {
        try {
            if (fullscreen) {
                System.setProperty("org.lwjgl.opengl.Window.undecorated", "true");
                Display.setDisplayMode(Display.getDesktopDisplayMode());
                Display.setLocation(0, 0);
                Display.setFullscreen(false);
            } else {
                System.setProperty("org.lwjgl.opengl.Window.undecorated", "false");
                Display.setDisplayMode(new DisplayMode(Minecraft.getInstance().width, Minecraft.getInstance().height));
                displayCommon();
            }

            Display.setResizable(!fullscreen);
        } catch (RuntimeException e) {
            // TODO: Replace with a logger
            System.err.println("Failed to update screen type. " + e);
        }
    }
}
