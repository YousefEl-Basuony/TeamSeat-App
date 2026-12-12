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

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.stackmates.teamseat.core.utils.AvatarHelper
import com.stackmates.teamseat.ui.components.UserAvatarContent
import com.stackmates.teamseat.ui.components.appDarkModeEnabled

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
    onSendTargetedNotification: (targetUid: String, title: String, message: String, onFinished: (Result<Unit>) -> Unit) -> Unit = { _, _, _, cb -> cb(Result.success(Unit)) },
    onUpdateUserAvatar: (uid: String, newEmoji: String) -> Unit = { _, _ -> },
    onRefreshAllAvatars: () -> Unit = {},
    onChangeAdminPassword: (newPassword: String, onFinished: (Result<Unit>) -> Unit) -> Unit = { _, cb -> cb(Result.success(Unit)) },
    onDeleteBroadcast: (broadcastId: String) -> Unit = {},
    onClearBroadcasts: () -> Unit = {},
    onRefreshData: (onFinished: () -> Unit) -> Unit = { cb -> cb() },
    onBackClick: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Users, 1 = Teams, 2 = Broadcast
    var userToDelete by remember { mutableStateOf<User?>(null) }
    var teamToDelete by remember { mutableStateOf<Team?>(null) }
    var showClearBroadcastsDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var newAdminPassInput by remember { mutableStateOf("") }
    var confirmAdminPassInput by remember { mutableStateOf("") }
    var passwordChangeFeedback by remember { mutableStateOf<String?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var broadcastTitle by remember { mutableStateOf("") }
    var broadcastMessage by remember { mutableStateOf("") }
    var sendToSpecificUser by remember { mutableStateOf(false) }
    var selectedTargetUser by remember { mutableStateOf<User?>(null) }
    var showTargetUserPicker by remember { mutableStateOf(false) }
    var isSendingBroadcast by remember { mutableStateOf(false) }
    var broadcastFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var userFilter by remember { mutableStateOf("الكل") }
    var teamFilter by remember { mutableStateOf("الكل") }

    val activeUsersCount = users.count { !it.isBanned }
    val bannedUsersCount = users.count { it.isBanned }
    val activeUserRatio = if (users.isEmpty()) 0f else activeUsersCount.toFloat() / users.size
    val lockedTeamsCount = teams.count { it.isLocked }
    val openTeamsCount = teams.size - lockedTeamsCount
    val lockedTeamRatio = if (teams.isEmpty()) 0f else lockedTeamsCount.toFloat() / teams.size
    val totalPlatformSeats = teams.sumOf { it.totalSeats }

    val filteredUsers = remember(users, searchQuery, userFilter) {
        users.filter { u ->
            val matchesQuery = searchQuery.isBlank() ||
                u.name.contains(searchQuery, ignoreCase = true) ||
                u.email.contains(searchQuery, ignoreCase = true) ||
                u.studentId.contains(searchQuery, ignoreCase = true) ||
                u.roleTag.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (userFilter) {
                "نشط" -> !u.isBanned
                "محظور" -> u.isBanned
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    val filteredTeams = remember(teams, searchQuery, teamFilter) {
        teams.filter { t ->
            val matchesQuery = searchQuery.isBlank() ||
                t.projectName.contains(searchQuery, ignoreCase = true) ||
                t.leaderName.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (teamFilter) {
                "مفتوح" -> !t.isLocked
                "مقفل" -> t.isLocked
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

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
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminKpiCard(
                            title = "إجمالي المستخدمين",
                            value = "${users.size}",
                            badgeText = "${(activeUserRatio * 100).toInt()}% نشط",
                            icon = Icons.Rounded.Person,
                            accentColor = TeamSeatPrimaryTeal,
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            title = "المشاريع والتيمات",
                            value = "${teams.size}",
                            badgeText = "$openTeamsCount مفتوح",
                            icon = Icons.Rounded.Groups,
                            accentColor = TeamSeatWarmOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    TeamSeatCard(contentPadding = 14.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "مؤشرات الأداء والمقاعد ($totalPlatformSeats مقعد)",
                                    fontFamily = TajawalFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = TeamSeatTitleDark,
                                    fontSize = 13.5.sp
                                )
                                Surface(
                                    color = TeamSeatSoftTealPill,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "Live",
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = TeamSeatPrimaryTeal,
                                        fontSize = 10.5.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            AdminProgressRow(
                                label = "نسبة الحسابات النشطة ($activeUsersCount / ${users.size})",
                                progress = activeUserRatio,
                                barColor = TeamSeatPrimaryTeal
                            )
                            AdminProgressRow(
                                label = "نسبة التيمات المكتملة / المقفولة ($lockedTeamsCount / ${teams.size})",
                                progress = lockedTeamRatio,
                                barColor = TeamSeatWarmOrange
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
                    OutlinedButton(
                        onClick = {
                            newAdminPassInput = ""
                            confirmAdminPassInput = ""
                            passwordChangeFeedback = null
                            showChangePasswordDialog = true
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TeamSeatCardBorderTeal)
                    ) {
                        Icon(Icons.Rounded.Key, contentDescription = null, tint = TeamSeatPrimaryTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "تغيير كلمة مرور الأدمن",
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = TeamSeatTitleDark,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = onRefreshAllAvatars,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TeamSeatCardBorderTeal)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = TeamSeatPrimaryTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "تحديث الأيقونات بالاسم",
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = TeamSeatTitleDark,
                            maxLines = 1
                        )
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

            if (selectedTab == 0 || selectedTab == 1) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            placeholder = {
                                Text(
                                    text = if (selectedTab == 0) "ابحث بالاسم، الإيميل، الرقم الجامعي أو التخصص..." else "ابحث باسم المشروع أو القائد...",
                                    fontFamily = TajawalFontFamily,
                                    fontSize = 12.5.sp,
                                    color = TeamSeatBodyMuted
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = TeamSeatPrimaryTeal)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "مسح", tint = TeamSeatBodyMuted)
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TeamSeatPrimaryTeal,
                                unfocusedBorderColor = TeamSeatCardBorderTeal,
                                focusedContainerColor = TeamSeatSurfaceColor,
                                unfocusedContainerColor = TeamSeatSurfaceColor,
                                focusedTextColor = TeamSeatTitleDark,
                                unfocusedTextColor = TeamSeatTitleDark
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        val filterOptions = if (selectedTab == 0) listOf("الكل", "نشط", "محظور") else listOf("الكل", "مفتوح", "مقفل")
                        val activeFilter = if (selectedTab == 0) userFilter else teamFilter
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            filterOptions.forEach { option ->
                                val isSel = activeFilter == option
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isSel) TeamSeatPrimaryTeal else TeamSeatSurfaceColor,
                                    border = BorderStroke(1.dp, if (isSel) TeamSeatPrimaryTeal else TeamSeatCardBorderTeal),
                                    modifier = Modifier.bounceClick {
                                        if (selectedTab == 0) userFilter = option else teamFilter = option
                                    }
                                ) {
                                    Text(
                                        text = option,
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = if (isSel) Color.White else TeamSeatTitleDark,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                items(filteredUsers, key = { it.uid }) { u ->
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
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(TeamSeatSoftTealPill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    UserAvatarContent(
                                        avatarEmoji = u.avatarEmoji.ifBlank { AvatarHelper.inferAvatarForName(u.name) },
                                        photoBase64 = u.photoBase64,
                                        emojiFontSizeSp = 19f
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
                                        u.isBanned -> if (appDarkModeEnabled) Color(0xFF3D1C22) else Color(0xFFFFEBEE)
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

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val inferred = AvatarHelper.inferAvatarForName(u.name)
                                            val next = if (u.avatarEmoji == inferred) {
                                                if (inferred == "👨‍💻") "👩‍💻" else "👨‍💻"
                                            } else {
                                                inferred
                                            }
                                            onUpdateUserAvatar(u.uid, next)
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, TeamSeatCardBorderTeal)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = TeamSeatPrimaryTeal,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.size(5.dp))
                                        Text(
                                            text = "تحديث الأيقونة",
                                            fontFamily = TajawalFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = TeamSeatPrimaryTeal,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            sendToSpecificUser = true
                                            selectedTargetUser = u
                                            broadcastFeedback = null
                                            selectedTab = 2
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, TeamSeatCardBorderTeal)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.NotificationsActive,
                                            contentDescription = null,
                                            tint = TeamSeatPrimaryTeal,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.size(5.dp))
                                        Text(
                                            text = "إشعار خاص",
                                            fontFamily = TajawalFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = TeamSeatPrimaryTeal,
                                            fontSize = 11.5.sp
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
                items(filteredTeams, key = { it.teamId }) { t ->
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
                                    color = if (t.isLocked) {
                                        if (appDarkModeEnabled) Color(0xFF3E2E14) else Color(0xFFFFF0E0)
                                    } else {
                                        TeamSeatSoftTealPill
                                    },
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

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AdminTabButton(
                                    title = "إرسال للكل (${users.size})",
                                    selected = !sendToSpecificUser,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        sendToSpecificUser = false
                                        broadcastFeedback = null
                                    }
                                )
                                AdminTabButton(
                                    title = "مستخدم محدد",
                                    selected = sendToSpecificUser,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        sendToSpecificUser = true
                                        broadcastFeedback = null
                                    }
                                )
                            }

                            if (sendToSpecificUser) {
                                OutlinedButton(
                                    onClick = { showTargetUserPicker = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, TeamSeatPrimaryTeal)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = TeamSeatPrimaryTeal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text(
                                        text = selectedTargetUser?.let { "${it.name} (${it.email})" }
                                            ?: "اضغط لاختيار المستخدم المستهدف...",
                                        fontFamily = TajawalFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TeamSeatTitleDark,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                                        if (sendToSpecificUser) {
                                            val target = selectedTargetUser
                                            if (target == null) {
                                                broadcastFeedback = false to "اختر المستخدم المستهدف أولاً"
                                                return@Button
                                            }
                                            isSendingBroadcast = true
                                            onSendTargetedNotification(target.uid, broadcastTitle, broadcastMessage) { result ->
                                                isSendingBroadcast = false
                                                result.onSuccess {
                                                    broadcastTitle = ""
                                                    broadcastMessage = ""
                                                    broadcastFeedback = true to "تم إرسال الإشعار إلى ${target.name} ✓"
                                                }.onFailure { err ->
                                                    broadcastFeedback = false to (err.localizedMessage ?: "تعذر إرسال الإشعار")
                                                }
                                            }
                                        } else {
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
                                    }
                                },
                                enabled = !isSendingBroadcast && broadcastTitle.isNotBlank() && broadcastMessage.isNotBlank() && (!sendToSpecificUser || selectedTargetUser != null),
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
                                    text = when {
                                        isSendingBroadcast -> "جاري الإرسال..."
                                        sendToSpecificUser -> "إرسال للمستخدم المحدد"
                                        else -> "إرسال للكل الآن"
                                    },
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

        if (showTargetUserPicker) {
            AlertDialog(
                onDismissRequest = { showTargetUserPicker = false },
                containerColor = TeamSeatSurfaceColor,
                title = {
                    Text(
                        text = "اختر المستخدم المستهدف",
                        fontFamily = TajawalFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = TeamSeatTitleDark
                    )
                },
                text = {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(users, key = { "pick_${it.uid}" }) { u ->
                            Surface(
                                onClick = {
                                    selectedTargetUser = u
                                    showTargetUserPicker = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selectedTargetUser?.uid == u.uid) TeamSeatSoftTealPill else TeamSeatSurfaceColor,
                                border = BorderStroke(1.dp, TeamSeatCardBorderTeal)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    UserAvatarContent(
                                        avatarEmoji = u.avatarEmoji.ifBlank { AvatarHelper.inferAvatarForName(u.name) },
                                        photoBase64 = u.photoBase64,
                                        emojiFontSizeSp = 18f
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = u.name.ifBlank { "بدون اسم" },
                                            fontFamily = TajawalFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = TeamSeatTitleDark
                                        )
                                        Text(
                                            text = u.email,
                                            fontFamily = TajawalFontFamily,
                                            fontSize = 11.5.sp,
                                            color = TeamSeatBodyMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    OutlinedButton(onClick = { showTargetUserPicker = false }) {
                        Text("إغلاق", fontFamily = TajawalFontFamily)
                    }
                }
            )
        }

        if (showChangePasswordDialog) {
            AlertDialog(
                onDismissRequest = { showChangePasswordDialog = false },
                containerColor = TeamSeatSurfaceColor,
                title = {
                    Text(
                        text = "تغيير كلمة مرور لوحة الأدمن",
                        fontFamily = TajawalFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = TeamSeatTitleDark
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = newAdminPassInput,
                            onValueChange = {
                                newAdminPassInput = it
                                passwordChangeFeedback = null
                            },
                            label = { Text("كلمة المرور الجديدة", fontFamily = TajawalFontFamily) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = confirmAdminPassInput,
                            onValueChange = {
                                confirmAdminPassInput = it
                                passwordChangeFeedback = null
                            },
                            label = { Text("تأكيد كلمة المرور", fontFamily = TajawalFontFamily) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        passwordChangeFeedback?.let { msg ->
                            Text(
                                text = msg,
                                fontFamily = TajawalFontFamily,
                                fontSize = 12.sp,
                                color = TeamSeatDangerRed
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            when {
                                newAdminPassInput.trim().length < 4 -> {
                                    passwordChangeFeedback = "كلمة المرور يجب أن تكون 4 أحرف على الأقل"
                                }
                                newAdminPassInput != confirmAdminPassInput -> {
                                    passwordChangeFeedback = "كلمتا المرور غير متطابقتين"
                                }
                                else -> {
                                    onChangeAdminPassword(newAdminPassInput) { res ->
                                        res.onSuccess {
                                            showChangePasswordDialog = false
                                        }.onFailure { err ->
                                            passwordChangeFeedback = err.localizedMessage ?: "تعذر التحديث"
                                        }
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TeamSeatPrimaryTeal)
                    ) {
                        Text("حفظ", fontFamily = TajawalFontFamily, color = Color.White)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showChangePasswordDialog = false }) {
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

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    badgeText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    TeamSeatCard(modifier = modifier, contentPadding = 12.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Surface(
                    color = accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = badgeText,
                        fontFamily = TajawalFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        fontSize = 10.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = value,
                fontFamily = TajawalFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = TeamSeatTitleDark,
                fontSize = 22.sp
            )
            Text(
                text = title,
                fontFamily = TajawalFontFamily,
                fontWeight = FontWeight.Medium,
                color = TeamSeatBodyMuted,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminProgressRow(
    label: String,
    progress: Float,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontFamily = TajawalFontFamily,
                color = TeamSeatBodyMuted,
                fontSize = 11.5.sp
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                fontFamily = TajawalFontFamily,
                fontWeight = FontWeight.Bold,
                color = barColor,
                fontSize = 11.5.sp
            )
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = TeamSeatSoftTealPill
        )
    }
}
