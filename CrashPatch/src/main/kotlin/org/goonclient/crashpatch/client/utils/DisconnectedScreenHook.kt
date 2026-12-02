@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.crashpatch.client.utils

import net.minecraft.client.gui.screens.DisconnectedScreen
import net.minecraft.client.gui.screens.Screen
import org.goonclient.crashpatch.client.CrashPatchConfig
import org.goonclient.crashpatch.client.crashes.CrashScanner
import org.goonclient.crashpatch.client.gui.CrashUI
import org.goonclient.crashpatch.mixin.Mixin_AccessDisconnectReason
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.platform.GoonConfigScreens
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

object DisconnectedScreenHook {
    @JvmStatic
    fun onScreenDisplayed(screen: Screen?, ci: CallbackInfo) {
        if (screen is DisconnectedScreen && CrashPatchConfig.disconnectCrashPatch) {
            val reason = reason(screen)
            val scan = CrashScanner.scan(reason, true)
            if (scan != null && scan.solutions.size > 1) {
                val ui = CrashUI(reason, null, reason, CrashUI.GuiType.DISCONNECT).create()
                GoonConfigScreens.display(ui)
                if (GoonConfigScreens.current() === ui) ci.cancel()
            }
        }
    }

    private fun reason(screen: Screen): String {
        //? if > 1.8.9 {
        return (screen as Mixin_AccessDisconnectReason).info.reason.string
        //?} else
        //return (screen as Mixin_AccessDisconnectReason).reason.string
    }
}
