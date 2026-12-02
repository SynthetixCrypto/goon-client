package org.goonclient.compose.minecraft.font

import org.goonclient.compose.minecraft.platform.BackgroundTasks
import org.goonclient.compose.render.GoonFont
import org.goonclient.compose.render.GoonGlyphPage
//? if >= 1.21.11 {
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Style
import net.minecraft.util.FormattedCharSequence
import org.goonclient.compose.host.ComposeHost
import org.goonclient.compose.host.HostCallbacks
import org.goonclient.compose.mc.McFontQueue
import org.goonclient.compose.minecraft.platform.HostEvents
import org.goonclient.compose.minecraft.render.blaze.BitmapTextures
import org.goonclient.compose.render.FontManager
import org.goonclient.compose.render.GoonBitmap
//?}

object McFontService {
    @JvmStatic
    fun init() {
        installEngines()
        //? if >= 1.21.11 {
        McResourceFont.initGlyphs()
        McFontQueue.measureWidth = { text, scale -> Minecraft.getInstance().font.width(text) * scale }
        McFontQueue.measureLiteralWidth = { text, scale ->
            Minecraft.getInstance().font.width(FormattedCharSequence.forward(text, Style.EMPTY)) * scale
        }
        HostEvents.onResourcesReloaded {
            FontManager.invalidateMetrics()
            HostCallbacks.each(ComposeHost.fontListeners, "fonts changed listener") { it.run() }
        }
        //?} else {
        /*McResourceFont.init()
        *///?}
    }

    private fun installEngines() {
        GoonFont.engine = StbFonts
        GoonGlyphPage.rasterizer = StbFonts
        BackgroundTasks.submit(StbFonts::warmEmoji)
        //? if >= 1.21.11
        GoonBitmap.decoder = BitmapTextures.decoder
    }
}
