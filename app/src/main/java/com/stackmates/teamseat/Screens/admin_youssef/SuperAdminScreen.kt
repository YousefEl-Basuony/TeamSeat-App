package com.stackmates.teamseat.Screens.admin_youssef

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stackmates.teamseat.core.model.AdminBroadcast
import com.stackmates.teamseat.core.model.Team
import com.stackmates.teamseat.core.model.User
import com.stackmates.teamseat.core.theme.TajawalFontFamily
import com.stackmates.teamseat.ui.components.TeamSeatBodyMuted
import com.stackmates.teamseat.ui.components.TeamSeatCard
import com.stackmates.teamseat.ui.components.TeamSeatCardBorderTeal
import com.stackmates.teamseat.ui.components.TeamSeatDangerRed
import com.stackmates.teamseat.ui.components.TeamSeatPrimaryTeal
import com.stackmates.teamseat.ui.components.TeamSeatScreenContainer
import com.stackmates.teamseat.ui.components.TeamSeatSoftTealPill
import com.stackmates.teamseat.ui.components.TeamSeatSurfaceColor
import com.stackmates.teamseat.ui.components.TeamSeatTitleDark
import com.stackmates.teamseat.ui.components.TeamSeatWarmOrange
import com.stackmates.teamseat.ui.components.bounceClick

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminScreen(
    adminEmail: String,
    users: List<User>,
    teams: List<Team>,
    broadcasts: List<AdminBroadcast> = emptyList(),
    onToggleBanUser: (uid: String, banned: Boolean) -> Unit,
    onToggleAdminUser: (uid: String, isAdmin: Boolean) -> Unit = { _, _ -> },
    onDeleteUser: (uid: String) -> Unit,
    onToggleLockTeam: (teamId: String, locked: Boolean) -> Unit,
    onDeleteTeam: (teamId: String) -> Unit,
    onSendBroadcast: (title: String, message: String, onFinished: (Result<Int>) -> Unit) -> Unit = { _, _, cb -> cb(Result.success(0)) },
    onDeleteBroadcast: (broadcastId: String) -> Unit = {},
    onClearBroadcasts: () -> Unit = {},
    onRefreshData: (onFinished: () -> Unit) -> Unit = { cb -> cb() },
    onBackClick: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Users, 1 = Teams, 2 = Broadcast
    var userToDelete by remember { mutableStateOf<User?>(null) }
    var teamToDelete by remember { mutableStateOf<Team?>(null) }
    var showClearBroadcastsDialog by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    var broadcastTitle by remember { mutableStateOf("") }
    var broadcastMessage by remember { mutableStateOf("") }
    var isSendingBroadcast by remember { mutableStateOf(false) }
    var broadcastFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    TeamSeatScreenContainer(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "رجوع",
                            tint = TeamSeatTitleDark
                        )
                    }
                },
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "لوحة تحكم المسؤول",
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TeamSeatTitleDark
                        )
                        Text(
                            text = "Super Admin • $adminEmail",
                            fontFamily = TajawalFontFamily,
                            fontSize = 11.sp,
                            color = TeamSeatPrimaryTeal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (!isRefreshing) {
                                isRefreshing = true
                                onRefreshData { isRefreshing = false }
                            }
                        }
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                color = TeamSeatPrimaryTeal,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "تحديث من Firebase",
                                tint = TeamSeatPrimaryTeal
                            )
                        }
                    }
                }
            )
        }
    ) { safePadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = safePadding.calculateTopPadding() + 8.dp,
                bottom = safePadding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TeamSeatCard(isWarmHighlight = true, contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFF0E0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = TeamSeatWarmOrange
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "إحصائيات المنصة الحية",
                                fontFamily = TajawalFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = TeamSeatTitleDark,
                                fontSize = 14.5.sp
                            )
                            Text(
                                text = "${users.size} مستخدم (${users.count { it.isBanned }} محظور) • ${teams.size} تيم (${teams.count { it.isLocked }} مقفول)",
                                fontFamily = TajawalFontFamily,
                                color = TeamSeatBodyMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminTabButton(
                        title = "المستخدمون (${users.size})",
                        selected = selectedTab == 0,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 0 }
                    )
                    AdminTabButton(
                        title = "التيمات (${teams.size})",
                        selected = selectedTab == 1,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 1 }
                    )
                    AdminTabButton(
                        title = "بث للكل (${broadcasts.size})",
                        selected = selectedTab == 2,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 2 }
                    )
                }
            }

            if (selectedTab == 0) {
                items(users, key = { it.uid }) { u ->
                    val isSelfAdmin = u.email.equals(adminEmail, ignoreCase = true)
                    TeamSeatCard(isWarmHighlight = u.isBanned, contentPadding = 14.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(TeamSeatSoftTealPill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = TeamSeatPrimaryTeal
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = u.name.ifBlank { "بدون اسم" },
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = TeamSeatTitleDark,
                                        fontSize = 14.5.sp
                                    )
                                    Text(
                                        text = "${u.email} • ID: ${u.studentId.ifBlank { "—" }}",
                                        fontFamily = TajawalFontFamily,
                                        color = TeamSeatBodyMuted,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = u.roleTag,
                                        fontFamily = TajawalFontFamily,
                                        color = TeamSeatPrimaryTeal,
                                        fontSize = 11.5.sp
                                    )
                                }
                                Surface(
                                    color = when {
                                        isSelfAdmin -> TeamSeatSoftTealPill
                                        u.isBanned -> Color(0xFFFFEBEE)
                                        else -> TeamSeatSoftTealPill
                                    },
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = when {
                                            isSelfAdmin || u.isAdmin -> "Admin"
                                            u.isBanned -> "محظور"
                                            else -> "نشط"
                                        },
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (u.isBanned) TeamSeatDangerRed else TeamSeatPrimaryTeal,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (!isSelfAdmin) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onToggleBanUser(u.uid, !u.isBanned) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (u.isBanned) TeamSeatPrimaryTeal else TeamSeatWarmOrange
                                        )
                                    ) {
                                        Icon(
                                            imageVector = if (u.isBanned) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                            contentDescription = null,
                                            tint = if (u.isBanned) TeamSeatPrimaryTeal else TeamSeatWarmOrange,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(
                                            text = if (u.isBanned) "فك الحظر" else "حظر الحساب",
                                            fontFamily = TajawalFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = if (u.isBanned) TeamSeatPrimaryTeal else TeamSeatWarmOrange,
                                            fontSize = 12.sp
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { userToDelete = u },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, TeamSeatDangerRed)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = null,
                                            tint = TeamSeatDangerRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(
                                            text = "حذف البيانات",
                                            fontFamily = TajawalFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = TeamSeatDangerRed,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onToggleAdminUser(u.uid, !u.isAdmin) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (u.isAdmin) TeamSeatWarmOrange else TeamSeatPrimaryTeal
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = if (u.isAdmin) TeamSeatWarmOrange else TeamSeatPrimaryTeal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = if (u.isAdmin) "إزالة صلاحية الأدمن" else "ترقية لأدمن (إشراف معك)",
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (u.isAdmin) TeamSeatWarmOrange else TeamSeatPrimaryTeal,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                items(teams, key = { it.teamId }) { t ->
                    TeamSeatCard(isWarmHighlight = t.isLocked, contentPadding = 14.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(TeamSeatSoftTealPill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Groups,
                                        contentDescription = null,
                                        tint = TeamSeatPrimaryTeal
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = t.projectName,
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = TeamSeatTitleDark,
                                        fontSize = 14.5.sp
                                    )
                                    Text(
                                        text = "القائد: ${t.leaderName} • ${t.totalSeats} مقاعد",
                                        fontFamily = TajawalFontFamily,
                                        color = TeamSeatBodyMuted,
                                        fontSize = 12.sp
                                    )
                                }
                                Surface(
                                    color = if (t.isLocked) Color(0xFFFFF0E0) else TeamSeatSoftTealPill,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (t.isLocked) "مقفل" else "مفتوح",
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (t.isLocked) TeamSeatWarmOrange else TeamSeatPrimaryTeal,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onToggleLockTeam(t.teamId, !t.isLocked) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, TeamSeatPrimaryTeal)
                                ) {
                                    Icon(
                                        imageVector = if (t.isLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = TeamSeatPrimaryTeal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = if (t.isLocked) "فتح التيم" else "قفل التيم",
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = TeamSeatPrimaryTeal,
                                        fontSize = 12.sp
                                    )
                                }
                                OutlinedButton(
                                    onClick = { teamToDelete = t },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, TeamSeatDangerRed)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = null,
                                        tint = TeamSeatDangerRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = "حذف التيم",
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = TeamSeatDangerRed,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    TeamSeatCard(isWarmHighlight = true, contentPadding = 16.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(TeamSeatSurfaceColor)
                                        .border(1.dp, TeamSeatWarmOrange, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Campaign,
                                        contentDescription = null,
                                        tint = TeamSeatWarmOrange
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "إرسال رسالة جماعية لكل المستخدمين",
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = TeamSeatTitleDark,
                                        fontSize = 14.5.sp
                                    )
                                    Text(
                                        text = "توصل فوراً للتطبيقات المفتوحة وبالخلفية داخل شاشة الإشعارات، وللموبايلات المقفولة عبر المزامنة الخلفية.",
                                        fontFamily = TajawalFontFamily,
                                        color = TeamSeatBodyMuted,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = broadcastTitle,
                                onValueChange = {
                                    broadcastTitle = it
                                    broadcastFeedback = null
                                },
                                label = { Text("عنوان الإشعار", fontFamily = TajawalFontFamily) },
                                placeholder = { Text("مثلاً: تنبيه هام من إدارة TeamSeat", fontFamily = TajawalFontFamily) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                textStyle = TextStyle(fontFamily = TajawalFontFamily, color = TeamSeatTitleDark, fontSize = 14.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = TeamSeatSurfaceColor,
                                    unfocusedContainerColor = TeamSeatSurfaceColor,
                                    focusedBorderColor = TeamSeatPrimaryTeal,
                                    unfocusedBorderColor = TeamSeatCardBorderTeal
                                )
                            )

                            OutlinedTextField(
                                value = broadcastMessage,
                                onValueChange = {
                                    broadcastMessage = it
                                    broadcastFeedback = null
                                },
                                label = { Text("نص الرسالة", fontFamily = TajawalFontFamily) },
                                placeholder = { Text("اكتب الرسالة اللي عاوز توصل لكل الناس...", fontFamily = TajawalFontFamily) },
                                minLines = 3,
                                maxLines = 5,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                textStyle = TextStyle(fontFamily = TajawalFontFamily, color = TeamSeatTitleDark, fontSize = 14.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = TeamSeatSurfaceColor,
                                    unfocusedContainerColor = TeamSeatSurfaceColor,
                                    focusedBorderColor = TeamSeatPrimaryTeal,
                                    unfocusedBorderColor = TeamSeatCardBorderTeal
                                )
                            )

                            val feedback = broadcastFeedback
                            if (feedback != null) {
                                Text(
                                    text = feedback.second,
                                    fontFamily = TajawalFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (feedback.first) TeamSeatPrimaryTeal else TeamSeatDangerRed,
                                    fontSize = 12.5.sp
                                )
                            }

                            Button(
                                onClick = {
                                    if (!isSendingBroadcast && broadcastTitle.isNotBlank() && broadcastMessage.isNotBlank()) {
                                        isSendingBroadcast = true
                                        onSendBroadcast(broadcastTitle, broadcastMessage) { result ->
                                            isSendingBroadcast = false
                                            result.onSuccess { count ->
                                                broadcastTitle = ""
                                                broadcastMessage = ""
                                                broadcastFeedback = true to "تم إرسال الرسالة بنجاح إلى $count مستخدم ✓"
                                            }.onFailure { err ->
                                                broadcastFeedback = false to (err.localizedMessage ?: "تعذر إرسال الرسالة")
                                            }
                                        }
                                    }
                                },
                                enabled = !isSendingBroadcast && broadcastTitle.isNotBlank() && broadcastMessage.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TeamSeatPrimaryTeal)
                            ) {
                                if (isSendingBroadcast) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Send,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = if (isSendingBroadcast) "جاري الإرسال..." else "إرسال للكل الآن",
                                    fontFamily = TajawalFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            }

                            Text(
                                text = "تلميح: لو التطبيق مقفول تماماً عند المستخدم وتريد إشعاراً لحظياً بالثانية عبر FCM، أرسل حملة من Firebase Console على Topic: all_users",
                                fontFamily = TajawalFontFamily,
                                color = TeamSeatBodyMuted,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                if (broadcasts.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "سجل الرسائل الجماعية السابقة (${broadcasts.size})",
                                fontFamily = TajawalFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = TeamSeatTitleDark,
                                fontSize = 13.5.sp
                            )
                            OutlinedButton(
                                onClick = { showClearBroadcastsDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, TeamSeatDangerRed),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = null,
                                    tint = TeamSeatDangerRed,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = "حذف الكل",
                                    fontFamily = TajawalFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = TeamSeatDangerRed,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                    items(broadcasts, key = { it.id }) { b ->
                        TeamSeatCard(contentPadding = 14.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = b.title,
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = TeamSeatTitleDark,
                                        fontSize = 14.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = b.timeAgo,
                                        fontFamily = TajawalFontFamily,
                                        color = TeamSeatBodyMuted,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(
                                    text = b.message,
                                    fontFamily = TajawalFontFamily,
                                    color = TeamSeatBodyMuted,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "وصل إلى ${b.recipientCount} مستخدم",
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TeamSeatPrimaryTeal,
                                        fontSize = 11.5.sp
                                    )
                                    IconButton(
                                        onClick = { onDeleteBroadcast(b.id) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "حذف الرسالة",
                                            tint = TeamSeatDangerRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val targetUser = userToDelete
        if (targetUser != null) {
            AlertDialog(
                onDismissRequest = { userToDelete = null },
                title = {
                    Text(
                        text = "حذف بيانات المستخدم",
                        fontFamily = TajawalFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "هل تريد حذف بيانات ${targetUser.name} (${targetUser.email}) وإفراغ أي مقعد يشغله؟",
                        fontFamily = TajawalFontFamily
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteUser(targetUser.uid)
                            userToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TeamSeatDangerRed)
                    ) {
                        Text("حذف", fontFamily = TajawalFontFamily, color = Color.White)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { userToDelete = null }) {
                        Text("إلغاء", fontFamily = TajawalFontFamily)
                    }
                }
            )
        }

        val targetTeam = teamToDelete
        if (targetTeam != null) {
            AlertDialog(
                onDismissRequest = { teamToDelete = null },
                title = {
                    Text(
                        text = "حذف التيم نهائياً",
                        fontFamily = TajawalFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "هل أنت متأكد من حذف تيم ${targetTeam.projectName}؟ سيتم حذف كل مقاعده وإخطار الأعضاء.",
                        fontFamily = TajawalFontFamily
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteTeam(targetTeam.teamId)
                            teamToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TeamSeatDangerRed)
                    ) {
                        Text("حذف التيم", fontFamily = TajawalFontFamily, color = Color.White)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { teamToDelete = null }) {
                        Text("إلغاء", fontFamily = TajawalFontFamily)
                    }
                }
            )
        }

        if (showClearBroadcastsDialog) {
            AlertDialog(
                onDismissRequest = { showClearBroadcastsDialog = false },
                title = {
                    Text(
                        text = "حذف كل الرسائل الجماعية",
                        fontFamily = TajawalFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "هل تريد حذف كل سجل الرسائل الجماعية وإزالتها من إشعارات المستخدمين؟",
                        fontFamily = TajawalFontFamily
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onClearBroadcasts()
                            showClearBroadcastsDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TeamSeatDangerRed)
                    ) {
                        Text("حذف الكل", fontFamily = TajawalFontFamily, color = Color.White)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showClearBroadcastsDialog = false }) {
                        Text("إلغاء", fontFamily = TajawalFontFamily)
                    }
                }
            )
        }
    }
}

@Composable
private fun AdminTabButton(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) TeamSeatPrimaryTeal else TeamSeatSurfaceColor)
            .border(
                1.dp,
                if (selected) TeamSeatPrimaryTeal else TeamSeatCardBorderTeal,
                RoundedCornerShape(12.dp)
            )
            .bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontFamily = TajawalFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            maxLines = 1,
            softWrap = false,
            color = if (selected) Color.White else TeamSeatTitleDark
        )
    }
}
