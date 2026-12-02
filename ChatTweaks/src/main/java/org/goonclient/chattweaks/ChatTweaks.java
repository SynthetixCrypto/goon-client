package org.goonclient.chattweaks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.goonclient.chattweaks.config.ChatTweaksConfig;
import org.goonclient.chattweaks.features.ChatHistory;
import org.goonclient.chattweaks.features.ImagePreview;

public class ChatTweaks implements ClientModInitializer {
    public static final String ID = "chattweaks";
    public static final String NAME = "ChatTweaks";

    public static ChatTweaksConfig config;

    @Override
    public void onInitializeClient() {
        config = new ChatTweaksConfig();
        ChatHistory.init();
        ImagePreview.init();
    }
}
