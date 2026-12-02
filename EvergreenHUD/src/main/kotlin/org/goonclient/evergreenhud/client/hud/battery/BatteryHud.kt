@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.evergreenhud.client.hud.battery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import org.goonclient.compose.composables.NodeBox
import org.goonclient.compose.composables.NodeMcText
import org.goonclient.compose.composables.NodeRow
import org.goonclient.compose.composables.NodeText
import org.goonclient.compose.composables.GoonModifier
import org.goonclient.compose.composables.align
import org.goonclient.compose.composables.height
import org.goonclient.compose.composables.margin
import org.goonclient.compose.composables.padding
import org.goonclient.compose.composables.size
import org.goonclient.compose.layout.GoonAlign
import org.goonclient.compose.render.GoonFont
import org.goonclient.compose.render.GoonColor
import org.goonclient.evergreenhud.client.utils.applyCase
import org.goonclient.evergreenhud.client.utils.capHeight
import org.goonclient.evergreenhud.client.utils.battery.Battery
import org.goonclient.goonconfig.api.config.v1.copy
import org.goonclient.goonconfig.api.config.v1.annotations.Color
import org.goonclient.goonconfig.api.config.v1.annotations.Slider
import org.goonclient.goonconfig.api.config.v1.annotations.Switch
import org.goonclient.goonconfig.api.hud.v1.Font
import org.goonclient.goonconfig.api.hud.v1.Hud
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.hud.v1.HudManager
import kotlin.time.Duration.Companion.seconds

private const val TEXT_GAP = 3f
private const val FONT_SIZE = 8f
private const val MC_INK_HEIGHT = 7f
private const val MC_TRAILING_SPACE = 1f
private const val BASE_PADDING = 1f
private const val OUTLINE_ALPHA = 0.5f

private val EXAMPLE = Battery.ManualBattery(
    percentage = 72,
    isCharging = false,
    lifetimeRemaining = 2 * 3600 + 14 * 60,
    isBatterySaverEnabled = false,
)

class BatteryHud : Hud(
    id = "battery.json",
    title = "Battery",
    category = Category.INFO,
) {
    @Switch(title = "Show Percentage")
    var showPercentage = true

    @Switch(title = "Show Time Remaining", description = "Estimated time left while running on battery.")
    var showTimeRemaining = false

    @Switch(title = "Hide While Charging")
    var hideWhileCharging = false

    @Slider(title = "Low Battery Threshold", min = 5f, max = 50f, step = 5f)
    var lowThreshold = 20

    @Color(title = "Charging Color")
    var chargingColor = GoonColor(0xFF34C759.toInt())

    @Color(title = "Battery Saver Color")
    var saverColor = GoonColor(0xFFFFCC00.toInt())

    @Color(title = "Low Battery Color")
    var lowColor = GoonColor(0xFFFF453A.toInt())

    private data class Display(
        val percent: Int,
        val charging: Boolean,
        val fill: GoonColor?,
        val text: String,
    )

    private var display = mutableStateOf<Display?>(null)

    private var acquired = false

    override fun defaultPosition(): Pair<Float, Float> = 0f to 0f

    override fun canMergeBackground(): Boolean = true

    override fun setup() {
        super.setup()
        if (!isReal) return
        for (option in listOf("showPercentage", "showTimeRemaining", "hideWhileCharging", "lowThreshold", "chargingColor", "saverColor", "lowColor")) {
            updateWhenChanged(option)
        }
        if (acquired) return
        acquired = true
        Battery.acquire()
    }

    override fun remove() {
        if (acquired) Battery.release()
        acquired = false
    }

    override fun update(): Boolean {
        if (isReal && Battery.latest == null) return false
        val next = read()
        if (next == display.value) return false
        display.value = next
        return true
    }

    override fun updateFrequency(): Long = if (isReal && Battery.latest == null) -1L else 1.seconds.inWholeNanoseconds

    override fun shouldShow(): Boolean = display.value != null

    private fun read(): Display? {
        val live = if (isReal) Battery.latest ?: Battery.UnknownBattery else EXAMPLE
        val battery = when {
            live !is Battery.UnknownBattery -> live
            HudManager.isEditing -> EXAMPLE
            else -> return null
        }
        if (hideWhileCharging && battery.isCharging && !HudManager.isEditing) return null

        val percent = battery.percentage.coerceIn(0, 100)
        val fill = when {
            battery.isCharging -> chargingColor
            percent <= lowThreshold -> lowColor
            battery.isBatterySaverEnabled -> saverColor
            else -> null
        }
        val text = buildString {
            if (showPercentage) append(percent).append('%')
            val remaining = battery.lifetimeRemaining
            if (showTimeRemaining && !battery.isCharging && remaining > 0) {
                if (isNotEmpty()) append(' ')
                append(formatRemaining(remaining))
            }
        }
        return Display(percent, battery.isCharging, fill, text)
    }

    private fun formatRemaining(seconds: Int): String {
        val hours = seconds / 3600
        val minutes = seconds % 3600 / 60
        return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
    }

    @Composable
    override fun Content() {
        val current = display.value ?: return
        val scale = textScale.coerceAtLeast(0.01f)
        val hasText = current.text.isNotEmpty()
        val isStatic = staticWidth && staticW > 0f && staticH > 0f
        val background = if (isStatic) hudBackground().size(staticW, staticH) else hudBackground()
        val modifier = background.padding(
            padLeft + BASE_PADDING * scale,
            padTop + BASE_PADDING * scale,
            padRight + (if (hasText && font == Font.Minecraft) BASE_PADDING - MC_TRAILING_SPACE else BASE_PADDING) * scale,
            padBottom + BASE_PADDING * scale,
        )
        val color = textGoonColor
        val rowModifier = GoonModifier.height(CELL_HEIGHT * scale).align(if (isStatic) alignment else GoonAlign.Center)

        NodeBox(modifier = modifier) {
            NodeRow(gap = if (hasText) TEXT_GAP * scale else 0f, modifier = rowModifier) {
                BatteryCell(
                    percent = current.percent,
                    fill = current.fill ?: color,
                    outline = color.multiplyAlpha(OUTLINE_ALPHA),
                    bolt = if (current.charging) color else null,
                    scale = scale,
                )
                if (hasText) Label(current.text, color, scale)
            }
        }
    }

    @Composable
    private fun Label(raw: String, color: GoonColor, scale: Float) {
        val text = applyCase(raw)
        val rowHeight = CELL_HEIGHT * scale
        if (font == Font.Minecraft) {
            val modifier = topAlign(inkOffset(rowHeight, 0f, MC_INK_HEIGHT * scale))
            NodeMcText(text, color = color, shadow = showShadow, scale = scale, modifier = modifier)
        } else {
            val goonFont = GoonFont(getPoppinsFontName(), FONT_SIZE * scale)
            val inkTop = -goonFont.metrics.ascent - goonFont.capHeight
            val modifier = topAlign(inkOffset(rowHeight, inkTop, goonFont.capHeight))
            NodeText(
                text,
                color = color,
                fontSize = FONT_SIZE * scale,
                shadow = showShadow,
                shadowColor = shadowGoonColor,
                shadowOffset = shadowOffsetX,
                font = getPoppinsFontName(),
                modifier = modifier,
            )
        }
    }

    private fun topAlign(offset: Float): GoonModifier =
        GoonModifier.align(GoonAlign.Top).margin(top = offset)

    private fun inkOffset(rowHeight: Float, inkTop: Float, inkHeight: Float): Float =
        ((rowHeight - inkHeight) / 2f - inkTop).coerceAtLeast(0f)

    override fun onCloned() {
        display = mutableStateOf(null)
        acquired = false
    }
}
