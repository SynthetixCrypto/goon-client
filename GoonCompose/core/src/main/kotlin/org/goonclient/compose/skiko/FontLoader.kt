@file:OptIn(InternalComposeUiApi::class)

package org.goonclient.compose.skiko

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontResourceLoaderWithResolver
import org.goonclient.compose.backend.GoonText

@Suppress("DEPRECATION")
public class FontLoader : Font.ResourceLoader, FontResourceLoaderWithResolver {
    override val fontFamilyResolver: FontFamily.Resolver = GoonText.createFontFamilyResolver()

    @Deprecated("Replaced by FontFamily.Resolver")
    override fun load(font: Font): Any = GoonText.typefaces.loadBlocking(font) ?: error("cannot load $font")
}
