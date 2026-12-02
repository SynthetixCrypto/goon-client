package org.goonclient.goonconfig.internal.ui.compose

import org.goonclient.compose.render.FontManager

object McFontService {
    fun init() {
        FontManager.loadFromResource("assets/goonconfig/fonts/Poppins/Poppins-Thin.ttf", "poppins-thin")
        FontManager.loadFromResource("assets/goonconfig/fonts/Poppins/Poppins-ThinItalic.ttf", "poppins-thin-italic")
        FontManager.loadFromResource("assets/goonconfig/fonts/Poppins/Poppins-Regular.ttf", "poppins")
        FontManager.loadFromResource("assets/goonconfig/fonts/Poppins/Poppins-Italic.ttf", "poppins-italic")
        FontManager.loadFromResource("assets/goonconfig/fonts/Poppins/Poppins-Medium.ttf", "poppins-medium")
        FontManager.loadFromResource("assets/goonconfig/fonts/Poppins/Poppins-SemiBold.ttf", "poppins-semibold")
        FontManager.loadFromResource("assets/goonconfig/fonts/Poppins/Poppins-MediumItalic.ttf", "poppins-medium-italic")
        FontManager.loadFromResource("assets/goonconfig/fonts/Poppins/Poppins-Bold.ttf", "poppins-bold")
        FontManager.loadFromResource("assets/goonconfig/fonts/Poppins/Poppins-BoldItalic.ttf", "poppins-bold-italic")
        FontManager.loadFromResource("assets/goonconfig/fonts/Poppins/Poppins-Black.ttf", "poppins-black")
        FontManager.loadFromResource("assets/goonconfig/fonts/Poppins/Poppins-BlackItalic.ttf", "poppins-black-italic")
        // used by toasts when a Minecraft theme is active
        FontManager.loadFromResource("assets/goonconfig/fonts/minecraft/Minecraft-Regular.otf", "minecraft", pixelAligned = true)
        FontManager.loadFromResource("assets/goonconfig/fonts/minecraft/Minecraft-Bold.otf", "minecraft-bold", pixelAligned = true)
        FontManager.loadFromResource("assets/goonconfig/fonts/unifont/unifont.otf", "unifont", pixelAligned = true)
        FontManager.setDefault("poppins")
    }
}
