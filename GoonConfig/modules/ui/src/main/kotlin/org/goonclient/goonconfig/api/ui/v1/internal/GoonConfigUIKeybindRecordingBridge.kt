package org.goonclient.goonconfig.api.ui.v1.internal

import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.InternalGoonConfigUiApi

@ExperimentalGoonConfigUiApi
@InternalGoonConfigUiApi
public interface GoonConfigUIKeybindRecordingBridge {
    public fun startRecording(onEscape: () -> Unit, onMouse: (button: Int, pressed: Boolean) -> Unit)

    public fun stopRecording(onEscape: () -> Unit, onMouse: (button: Int, pressed: Boolean) -> Unit)

    public val isRecording: Boolean
}

@ExperimentalGoonConfigUiApi
private val loadedKeybindRecordingBridge: GoonConfigUIKeybindRecordingBridge? by lazy {
    loadBridge(GoonConfigUIKeybindRecordingBridge::class.java, "keybind fields cannot record mouse buttons and Escape may close the screen while recording")
}

@ExperimentalGoonConfigUiApi
internal fun keybindRecordingBridge(): GoonConfigUIKeybindRecordingBridge? = loadedKeybindRecordingBridge
