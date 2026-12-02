package org.goonclient.compose.text

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import org.goonclient.compose.backend.GoonFontSource
import java.io.File

public fun Font(resource: String, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    GoonFontSource("res:$resource", {
        val cl = Thread.currentThread().contextClassLoader ?: GoonFontSource::class.java.classLoader
        (cl.getResourceAsStream(resource) ?: GoonFontSource::class.java.classLoader.getResourceAsStream(resource))
            ?.use { it.readBytes() } ?: error("font resource not found: $resource")
    }, weight, style)

public fun Font(file: File, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    GoonFontSource("file:${file.absolutePath}", { file.readBytes() }, weight, style)

public fun Font(identity: String, data: ByteArray, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    GoonFontSource("bytes:$identity", { data }, weight, style)

public fun Font(identity: String, getData: () -> ByteArray, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    GoonFontSource("bytes:$identity", getData, weight, style)
