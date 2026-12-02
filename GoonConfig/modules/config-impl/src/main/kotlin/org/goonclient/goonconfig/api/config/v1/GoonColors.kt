@file:JvmName("GoonColors")

package org.goonclient.goonconfig.api.config.v1

import com.electronwill.nightconfig.json.JsonFormat
import com.electronwill.nightconfig.json.JsonParser
import org.goonclient.compose.render.GoonColor
import org.goonclient.goonconfig.api.config.v1.serialize.adapter.impl.GoonColorAdapter
import org.jetbrains.annotations.ApiStatus
import java.io.StringWriter

@ApiStatus.Experimental
@JvmOverloads
public fun GoonColor.copy(
    argb: Int = rawArgb,
    chroma: Boolean = this.chroma,
    chromaSpeed: Float = this.chromaSpeed,
    gradientEnabled: Boolean = this.gradientEnabled,
    gradientArgb: Int = this.gradientArgb,
): GoonColor = GoonColor(argb, chroma, chromaSpeed).also {
    it.gradientEnabled = gradientEnabled
    it.gradientArgb = gradientArgb
}

@ApiStatus.Experimental
public object GoonColorJson {
    private val adapter = GoonColorAdapter()

    @JvmStatic
    public fun encode(color: GoonColor): String {
        val out = StringWriter()
        JsonFormat.minimalInstance().createWriter().writeValue(toJsonValue(adapter.serialize(color)), out)
        return out.toString()
    }

    @JvmStatic
    public fun decode(json: String): GoonColor {
        val text = json.trim()
        val value: Any? = try {
            when {
                text.startsWith('{') || text.startsWith('[') -> toPlain(JsonParser().parseDocument(text))
                text.length >= 2 && text.startsWith('"') && text.endsWith('"') -> text.substring(1, text.length - 1)
                else -> text.toLongOrNull() ?: text
            }
        } catch (e: Exception) {
            throw IllegalArgumentException("Not a GoonColor: $json", e)
        }
        return try {
            adapter.deserialize(value)
        } catch (e: IllegalArgumentException) {
            throw e
        } catch (e: Exception) {
            throw IllegalArgumentException("Not a GoonColor: $json", e)
        }
    }

    @JvmStatic
    public fun decodeOrNull(json: String): GoonColor? = runCatching { decode(json) }.getOrNull()
}
