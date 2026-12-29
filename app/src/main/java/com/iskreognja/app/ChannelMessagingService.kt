package com.iskreognja.app

import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class ChannelMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val sender = remoteMessage.data["sender"] ?: "Искре Огња"
        val title = remoteMessage.data["title"] ?: "Искре Огња"
        val body = remoteMessage.data["body"] ?: remoteMessage.notification?.body ?: return

        val prefs = getSharedPreferences("iskre_ognja_prefs", MODE_PRIVATE)
        val isAdmin = prefs.getBoolean("is_admin", false)

        if (isAdmin && sender == "Искре Огња") {
            return
        }

        NotificationHelper.showIncomingMessageNotification(
            context = this,
            title = title,
            body = body
        )
    }

    companion object {
        const val TOPIC_CHANNEL = "iskre_ognja_channel"

        fun subscribeToChannel() {
            FirebaseMessaging.getInstance().subscribeToTopic(TOPIC_CHANNEL)
        }
    }
}
