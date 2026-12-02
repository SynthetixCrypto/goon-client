package org.goonclient.windowedfullscreen.config;

import org.goonclient.windowedfullscreen.WindowedFullscreen;
import org.goonclient.goonconfig.api.config.v1.Config;
import org.goonclient.goonconfig.api.config.v1.annotations.Switch;

public class WindowedFullscreenConfig extends Config {
    public WindowedFullscreenConfig() {
        super(WindowedFullscreen.ID + ".json", WindowedFullscreen.NAME, Category.QOL);

        loadFrom("patcher.toml");
    }

    @Switch(
            title = "Windowed Fullscreen",
            description = "Implement Windowed Fullscreen in Minecraft, allowing you to drag your mouse outside the window."
    )
    public boolean windowedFullscreen = false;
}
