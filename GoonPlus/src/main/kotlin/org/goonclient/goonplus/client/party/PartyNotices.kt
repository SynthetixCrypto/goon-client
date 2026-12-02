package org.goonclient.goonplus.client.party

import org.goonclient.goonconfig.api.notifications.v1.Notification
import org.goonclient.goonconfig.api.notifications.v1.NotificationAction
import org.goonclient.goonconfig.api.notifications.v1.Notifications
import org.goonclient.goonconfig.api.notifications.v1.NotificationsManager
import org.goonclient.goonplus.client.gui.GoonPlusLobbyScreen
import org.goonclient.goonplus.client.gui.SocialOverlayScreen
import org.goonclient.goonplus.client.social.SocialOverlay
import org.goonclient.goonplus.client.utils.ClientPlatform

internal object PartyNotices {
    const val INVITE_MS = 30_000f
    const val MOVE_MS = 60_000f

    fun send(
        message: String,
        duration: Float,
        join: String,
        onJoin: () -> Unit,
        dismiss: String? = null,
        onDismiss: () -> Unit = {},
    ): Notification {
        val builder = Notifications.builder("GoonPlus", message)
            .duration(duration)
            .action(NotificationAction(join, primary = true, onClick = { ClientPlatform.runOnMain(onJoin) }))
        if (dismiss != null) builder.action(NotificationAction(dismiss, onClick = { ClientPlatform.runOnMain(onDismiss) }))
        return builder.send()
    }

    fun retire(notification: Notification) = NotificationsManager.remove(notification)

    fun showDialogs() = ClientPlatform.runOnMain {
        when (ClientPlatform.currentScreen()) {
            is SocialOverlayScreen, is GoonPlusLobbyScreen -> Unit
            else -> SocialOverlay.open()
        }
    }
}
