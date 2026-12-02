package org.goonclient.compose.minecraft

import net.fabricmc.api.ClientModInitializer
import org.goonclient.compose.backend.GoonCompose
import org.goonclient.compose.host.BackStack
import org.goonclient.compose.minecraft.font.McFontService
import org.goonclient.compose.minecraft.platform.ComposeClasspathCheck
import org.goonclient.compose.minecraft.platform.McScreens
import org.goonclient.compose.minecraft.profile.ProfilerHooks
import org.goonclient.compose.minecraft.warmup.Warmup
import org.goonclient.compose.render.FontManager

object GoonComposeClient : ClientModInitializer {
    private const val INTER = "assets/gooncompose/fonts/inter"

    override fun onInitializeClient() {
        ComposeClasspathCheck.verify()
        GoonCompose.install()
        registerFonts()
        McFontService.init()
        BackStack.owner = { McScreens.current() }
        ProfilerHooks.install()
        Warmup.start()
    }

    private fun registerFonts() {
        val loader = GoonComposeClient::class.java.classLoader
        FontManager.loadFromResource("$INTER/Inter-Regular.ttf", "inter", loader)
        FontManager.loadFromResource("$INTER/Inter-Medium.ttf", "inter-medium", loader)
        FontManager.loadFromResource("$INTER/Inter-SemiBold.ttf", "inter-semibold", loader)
        FontManager.loadFromResource("$INTER/Inter-Bold.ttf", "inter-bold", loader)
        FontManager.registerWeight("inter", 500, "inter-medium")
        FontManager.registerWeight("inter", 600, "inter-semibold")
        FontManager.registerWeight("inter", 700, "inter-bold")
        if (FontManager.fontData(FontManager.DEFAULT_KEY) == null) FontManager.setDefault("inter")
    }
}
