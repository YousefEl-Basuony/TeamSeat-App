package com.stackmates.teamseat.notifications

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class TeamSeatMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "TeamSeat"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: return

        val notificationId = (message.messageId?.hashCode() ?: System.currentTimeMillis().toInt())
        TeamSeatNotificationHelper.showNotification(
            context = applicationContext,
            notificationId = notificationId,
            title = title,
            body = body
        )
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        if (token.isNotBlank()) {
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .update("fcmToken", token)
        }
    }
}
