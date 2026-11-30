package com.stackmates.teamseat.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class NotificationSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return Result.success()
        TeamSeatNotificationHelper.ensureBaselineInitialized(applicationContext, uid)
        val firestore = FirebaseFirestore.getInstance()

        var latestNotifMs = TeamSeatNotificationHelper.getLastNotifMs(applicationContext, uid)
        runCatching {
            val snap = firestore.collection("users")
                .document(uid)
                .collection("notifications")
                .whereGreaterThan("createdAt", latestNotifMs)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(10)
                .get()
                .await()

            snap.documents.forEach { doc ->
                val isRead = doc.getBoolean("isRead") ?: false
                val createdAt = doc.getLong("createdAt") ?: 0L
                if (!isRead && createdAt > latestNotifMs) {
                    val title = doc.getString("title") ?: "إشعار جديد"
                    val message = doc.getString("message") ?: ""
                    TeamSeatNotificationHelper.showNotification(
                        context = applicationContext,
                        notificationId = doc.id.hashCode(),
                        title = title,
                        body = message
                    )
                }
                if (createdAt > latestNotifMs) {
                    latestNotifMs = createdAt
                }
            }
            TeamSeatNotificationHelper.setLastNotifMs(applicationContext, uid, latestNotifMs)
        }

        var latestChatMs = TeamSeatNotificationHelper.getLastChatMs(applicationContext, uid)
        runCatching {
            val leaderTeams = firestore.collection("teams")
                .whereEqualTo("leaderId", uid)
                .get()
                .await()
                .documents
                .map { it.id }

            val bookedTeamIds = firestore.collection("seats")
                .whereEqualTo("applicantId", uid)
                .get()
                .await()
                .documents
                .filter { it.getString("status") == "BOOKED" }
                .mapNotNull { it.getString("teamId") }

            val teamIds = (leaderTeams + bookedTeamIds).distinct()
            var maxSeenChat = latestChatMs

            teamIds.forEach { teamId ->
                val msgSnap = firestore.collection("teams")
                    .document(teamId)
                    .collection("messages")
                    .whereGreaterThan("timestampMs", latestChatMs)
                    .orderBy("timestampMs", Query.Direction.ASCENDING)
                    .limit(5)
                    .get()
                    .await()

                val incoming = msgSnap.documents.filter { it.getString("senderId") != uid }
                if (incoming.isNotEmpty()) {
                    val lastMsg = incoming.last()
                    val senderName = lastMsg.getString("senderName") ?: "أحد الأعضاء"
                    val text = lastMsg.getString("text") ?: "رسالة جديدة"
                    TeamSeatNotificationHelper.showNotification(
                        context = applicationContext,
                        notificationId = "chat_$teamId".hashCode(),
                        title = "رسالة جديدة في شات الفريق",
                        body = "$senderName: $text"
                    )
                }
                msgSnap.documents.forEach { doc ->
                    val ts = doc.getLong("timestampMs") ?: 0L
                    if (ts > maxSeenChat) maxSeenChat = ts
                }
            }
            if (maxSeenChat > latestChatMs) {
                TeamSeatNotificationHelper.setLastChatMs(applicationContext, uid, maxSeenChat)
            }
        }

        return Result.success()
    }
}
