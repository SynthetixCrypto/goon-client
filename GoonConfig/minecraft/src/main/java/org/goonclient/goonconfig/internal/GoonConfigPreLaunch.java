package org.goonclient.goonconfig.internal;

import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.goonclient.compose.render.GoonBitmap;
import org.slf4j.LoggerFactory;

public final class GoonConfigPreLaunch implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        try {
            GoonBitmap.registerImageReaders();
        } catch (Throwable t) {
            LoggerFactory.getLogger(GoonConfigPreLaunch.class).error("Failed to register WebP/ICO image readers; AWT is unavailable", t);
        }
    }
}
