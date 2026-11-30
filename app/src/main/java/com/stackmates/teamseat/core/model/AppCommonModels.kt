package com.stackmates.teamseat.core.model

enum class NotificationType {
    ACCEPTED,       // تم القبول في مقعد التيم ✅
    REJECTED,       // تم رفض الطلب ❌
    NEW_REQUEST,    // طلب حجز جديد ورد للقائد 📩
    TEAM_LOCKED,    // تم إغلاق التيم واعتماده 🔒
    ADMIN_BROADCAST // إشعار جماعي من إدارة التطبيق 📢
}

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val type: NotificationType,
    val isRead: Boolean = false,
    val teamId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class AdminBroadcast(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val senderEmail: String = "",
    val recipientCount: Int = 0,
    val timeAgo: String = "الآن",
    val createdAt: Long = System.currentTimeMillis()
)

data class CalendarEvent(
    val id: String,
    val teamId: String,
    val title: String,
    val date: String,
    val time: String,
    val type: String // "مناقشة", "تسليم ديدلاين", "ميتنج"
)

data class TeamChatMessage(
    val id: String = "",
    val teamId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderAvatarEmoji: String = "👩‍💻",
    val senderPhotoBase64: String = "",
    val text: String = "",
    val timeLabel: String = "",
    val timestampMs: Long = System.currentTimeMillis(),
    val readBy: List<String> = emptyList(),
    val audioBase64: String = "",
    val audioDurationSec: Int = 0
)
