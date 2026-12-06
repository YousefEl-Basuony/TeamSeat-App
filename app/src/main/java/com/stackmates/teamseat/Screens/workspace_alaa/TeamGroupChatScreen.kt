package com.stackmates.teamseat.Screens.workspace_alaa

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stackmates.teamseat.core.data.MockDataProvider
import com.stackmates.teamseat.core.model.Team
import com.stackmates.teamseat.core.model.TeamChatMessage
import com.stackmates.teamseat.core.theme.TajawalFontFamily
import com.stackmates.teamseat.core.theme.TeamSeatTheme
import com.stackmates.teamseat.ui.components.StaggeredAnimatedItem
import com.stackmates.teamseat.ui.components.TeamSeatBodyMuted
import com.stackmates.teamseat.ui.components.TeamSeatCardBorderTeal
import com.stackmates.teamseat.ui.components.TeamSeatCardTopTeal
import com.stackmates.teamseat.ui.components.TeamSeatDangerRed
import com.stackmates.teamseat.ui.components.TeamSeatDividerColor
import com.stackmates.teamseat.ui.components.TeamSeatPrimaryTeal
import com.stackmates.teamseat.ui.components.TeamSeatScreenContainer
import com.stackmates.teamseat.ui.components.TeamSeatSoftTealPill
import com.stackmates.teamseat.ui.components.TeamSeatSurfaceColor
import com.stackmates.teamseat.ui.components.TeamSeatTitleDark
import com.stackmates.teamseat.ui.components.UserAvatarContent
import com.stackmates.teamseat.ui.components.bounceClick
import androidx.core.content.ContextCompat
import java.io.File
import kotlinx.coroutines.delay

data class ChatMessage(
    val id: String,
    val senderName: String,
    val text: String,
    val timestamp: String,
    val isMe: Boolean,
    val senderAvatarEmoji: String = "👨‍💻",
    val senderPhotoBase64: String = "",
    val isReadByOthers: Boolean = false,
    val audioBase64: String = "",
    val audioDurationSec: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamGroupChatScreen(
    team: Team = MockDataProvider.sampleTeam,
    liveMessages: List<TeamChatMessage>? = null,
    currentUserId: String = "",
    onSendMessageClick: (messageText: String) -> Unit = {},
    onSendVoiceClick: (audioBase64: String, durationSec: Int) -> Unit = { _, _ -> },
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var messageInput by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSec by remember { mutableIntStateOf(0) }
    var activeRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var activeAudioFile by remember { mutableStateOf<File?>(null) }

    var playingMessageId by remember { mutableStateOf<String?>(null) }
    var activePlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { activeRecorder?.release() }
            runCatching { activePlayer?.release() }
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSec = 0
            while (isRecording) {
                delay(1000L)
                recordingSec++
                if (recordingSec >= 45) {
                    // Auto-stop at 45s to keep Firestore payload compact
                    break
                }
            }
        }
    }

    fun startRecording() {
        runCatching {
            val outFile = File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setAudioEncodingBitRate(24000)
            recorder.setAudioSamplingRate(16000)
            recorder.setOutputFile(outFile.absolutePath)
            recorder.prepare()
            recorder.start()
            activeRecorder = recorder
            activeAudioFile = outFile
            isRecording = true
        }.onFailure {
            Toast.makeText(context, "تعذر بدء التسجيل الصوتي", Toast.LENGTH_SHORT).show()
            isRecording = false
        }
    }

    fun stopAndSendRecording(send: Boolean) {
        val duration = recordingSec.coerceAtLeast(1)
        isRecording = false
        runCatching {
            activeRecorder?.stop()
            activeRecorder?.release()
        }
        activeRecorder = null
        val file = activeAudioFile
        activeAudioFile = null
        if (send && file != null && file.exists()) {
            runCatching {
                val bytes = file.readBytes()
                val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
                if (encoded.isNotBlank()) {
                    onSendVoiceClick(encoded, duration)
                }
            }
        }
        runCatching { file?.delete() }
    }

    fun togglePlayVoice(msg: ChatMessage) {
        if (playingMessageId == msg.id) {
            runCatching {
                activePlayer?.stop()
                activePlayer?.release()
            }
            activePlayer = null
            playingMessageId = null
            return
        }
        runCatching {
            activePlayer?.stop()
            activePlayer?.release()
            val bytes = Base64.decode(msg.audioBase64, Base64.DEFAULT)
            val tempFile = File(context.cacheDir, "play_${msg.id}.m4a")
            tempFile.writeBytes(bytes)
            val player = MediaPlayer().apply {
                setDataSource(tempFile.absolutePath)
                prepare()
                setOnCompletionListener {
                    playingMessageId = null
                    runCatching { release() }
                    activePlayer = null
                }
                start()
            }
            activePlayer = player
            playingMessageId = msg.id
        }.onFailure {
            playingMessageId = null
            Toast.makeText(context, "تعذر تشغيل الرسالة الصوتية", Toast.LENGTH_SHORT).show()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecording()
        } else {
            Toast.makeText(context, "من فضلك اسمح بإذن المايكروفون لتسجيل الصوت", Toast.LENGTH_SHORT).show()
        }
    }
    val localMessages = remember {
        mutableStateListOf(
            ChatMessage("1", "آلاء", "السلام عليكم يا شباب، رفعت شاشات الـ Workspace على البرانش.", "10:15 ص", isMe = true),
            ChatMessage("2", "سارة", "عاش يا آلاء! أنا خلصت شاشات التقديم وطلباتي.", "10:17 ص", isMe = false),
            ChatMessage("3", "يوسف", "ممتاز، هنراجع كل الشاشات النهارده قبل تسليم م. شهد.", "10:19 ص", isMe = false),
            ChatMessage("4", "آلاء", "تمام جداً، خلونا نتابع المواعيد في تقويم التيم.", "10:21 ص", isMe = true)
        )
    }
    val displayMessages = remember(liveMessages, localMessages.size, currentUserId) {
        liveMessages?.map { msg ->
            ChatMessage(
                id = msg.id,
                senderName = msg.senderName,
                text = msg.text,
                timestamp = msg.timeLabel,
                isMe = currentUserId.isNotBlank() && msg.senderId == currentUserId,
                senderAvatarEmoji = msg.senderAvatarEmoji,
                senderPhotoBase64 = msg.senderPhotoBase64,
                isReadByOthers = msg.readBy.any { it.isNotBlank() && it != currentUserId },
                audioBase64 = msg.audioBase64,
                audioDurationSec = msg.audioDurationSec
            )
        } ?: localMessages
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        TeamSeatScreenContainer(
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    ),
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
                                text = "شات الفريق",
                                fontFamily = TajawalFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = TeamSeatTitleDark,
                                maxLines = 1,
                                softWrap = false
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = TeamSeatPrimaryTeal,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${team.projectName} • ${team.totalSeats} أعضاء",
                                    fontFamily = TajawalFontFamily,
                                    fontSize = 11.5.sp,
                                    color = TeamSeatPrimaryTeal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                Surface(
                    color = TeamSeatSurfaceColor,
                    shadowElevation = 8.dp
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(TeamSeatDividerColor)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .imePadding()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isRecording) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(Color(0xFFFFEBEE))
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Mic,
                                            contentDescription = null,
                                            tint = TeamSeatDangerRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        val mins = recordingSec / 60
                                        val secs = (recordingSec % 60).toString().padStart(2, '0')
                                        Text(
                                            text = "جاري التسجيل... $mins:$secs",
                                            fontFamily = TajawalFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = TeamSeatDangerRed,
                                            fontSize = 13.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "إلغاء التسجيل",
                                        tint = TeamSeatDangerRed,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable { stopAndSendRecording(send = false) }
                                    )
                                }
                            } else {
                                OutlinedTextField(
                                    value = messageInput,
                                    onValueChange = { messageInput = it },
                                    textStyle = LocalTextStyle.current.copy(
                                        fontFamily = TajawalFontFamily,
                                        fontSize = 14.sp,
                                        color = TeamSeatTitleDark
                                    ),
                                    placeholder = {
                                        Text(
                                            text = "اكتب رسالتك للفريق...",
                                            fontFamily = TajawalFontFamily,
                                            color = TeamSeatBodyMuted
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = TeamSeatSoftTealPill.copy(alpha = 0.35f),
                                        unfocusedContainerColor = TeamSeatSoftTealPill.copy(alpha = 0.25f),
                                        focusedBorderColor = TeamSeatPrimaryTeal,
                                        unfocusedBorderColor = TeamSeatCardBorderTeal
                                    ),
                                    maxLines = 3
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (isRecording) TeamSeatDangerRed else TeamSeatPrimaryTeal)
                                    .bounceClick {
                                        when {
                                            isRecording -> stopAndSendRecording(send = true)
                                            messageInput.isNotBlank() -> {
                                                val trimmed = messageInput.trim()
                                                if (liveMessages == null) {
                                                    localMessages.add(
                                                        ChatMessage(
                                                            id = (localMessages.size + 1).toString(),
                                                            senderName = "أنا",
                                                            text = trimmed,
                                                            timestamp = "الآن",
                                                            isMe = true
                                                        )
                                                    )
                                                }
                                                onSendMessageClick(trimmed)
                                                messageInput = ""
                                            }
                                            else -> {
                                                val hasPermission = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.RECORD_AUDIO
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (hasPermission) {
                                                    startRecording()
                                                } else {
                                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        isRecording -> Icons.Rounded.Stop
                                        messageInput.isNotBlank() -> Icons.AutoMirrored.Rounded.Send
                                        else -> Icons.Rounded.Mic
                                    },
                                    contentDescription = when {
                                        isRecording -> "إيقاف وإرسال"
                                        messageInput.isNotBlank() -> "إرسال"
                                        else -> "تسجيل رسالة صوتية"
                                    },
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
            ) {
                itemsIndexed(displayMessages, key = { _, msg -> msg.id }) { index, msg ->
                    StaggeredAnimatedItem(index = index) {
                        ChatBubble(
                            message = msg,
                            isPlaying = playingMessageId == msg.id,
                            onToggleVoice = { togglePlayVoice(msg) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    isPlaying: Boolean = false,
    onToggleVoice: () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isMe) Arrangement.Start else Arrangement.End,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(
            horizontalAlignment = if (message.isMe) Alignment.Start else Alignment.End
        ) {
            if (!message.isMe) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(TeamSeatSoftTealPill),
                        contentAlignment = Alignment.Center
                    ) {
                        UserAvatarContent(
                            avatarEmoji = message.senderAvatarEmoji.ifBlank { "👨‍💻" },
                            photoBase64 = message.senderPhotoBase64,
                            emojiFontSizeSp = 12f
                        )
                    }
                    Text(
                        text = message.senderName,
                        fontFamily = TajawalFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = TeamSeatPrimaryTeal
                    )
                }
            }
            val bubbleShape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (message.isMe) 6.dp else 20.dp,
                bottomEnd = if (message.isMe) 20.dp else 6.dp
            )
            Box(
                modifier = Modifier
                    .widthIn(max = 278.dp)
                    .clip(bubbleShape)
                    .then(
                        if (message.isMe) {
                            Modifier.background(
                                Brush.linearGradient(
                                    listOf(TeamSeatPrimaryTeal, Color(0xFF0A7A70))
                                )
                            )
                        } else {
                            Modifier
                                .background(Brush.verticalGradient(listOf(TeamSeatCardTopTeal, TeamSeatSurfaceColor)))
                                .border(1.2.dp, TeamSeatCardBorderTeal, bubbleShape)
                        }
                    )
                    .padding(horizontal = 15.dp, vertical = 11.dp)
            ) {
                Column {
                    if (message.audioBase64.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.clickable(onClick = onToggleVoice)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (message.isMe) Color.White.copy(alpha = 0.2f) else TeamSeatSoftTealPill),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "إيقاف" else "تشغيل",
                                    tint = if (message.isMe) Color.White else TeamSeatPrimaryTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            val mins = message.audioDurationSec / 60
                            val secs = (message.audioDurationSec % 60).toString().padStart(2, '0')
                            Text(
                                text = if (isPlaying) "جاري التشغيل... $mins:$secs" else "رسالة صوتية • $mins:$secs",
                                fontFamily = TajawalFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                color = if (message.isMe) Color.White else TeamSeatTitleDark,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        Text(
                            text = message.text,
                            fontFamily = TajawalFontFamily,
                            color = if (message.isMe) Color.White else TeamSeatTitleDark,
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = message.timestamp,
                            fontFamily = TajawalFontFamily,
                            color = if (message.isMe) TeamSeatSoftTealPill else TeamSeatBodyMuted,
                            fontSize = 10.5.sp
                        )
                        if (message.isMe) {
                            Icon(
                                imageVector = if (message.isReadByOthers) Icons.Rounded.DoneAll else Icons.Rounded.Check,
                                contentDescription = if (message.isReadByOthers) "تمت القراءة" else "تم الإرسال",
                                tint = if (message.isReadByOthers) Color(0xFF80F3E8) else TeamSeatSoftTealPill,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
        if (!message.isMe) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(TeamSeatSoftTealPill)
                    .border(1.dp, TeamSeatCardBorderTeal, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                UserAvatarContent(
                    avatarEmoji = message.senderAvatarEmoji,
                    photoBase64 = message.senderPhotoBase64,
                    emojiFontSizeSp = 16f
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TeamGroupChatScreenPreview() {
    TeamSeatTheme {
        TeamGroupChatScreen()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamChatPickerBottomSheet(
    teams: List<Team>,
    isDarkMode: Boolean,
    onSelectTeam: (Team) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetBg = if (isDarkMode) Color(0xFF132125) else Color.White
    val titleColor = if (isDarkMode) Color.White else Color(0xFF0F172A)
    val itemBg = if (isDarkMode) Color(0xFF1A2C32) else Color(0xFFF4FAF9)

    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = sheetBg,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = TeamSeatPrimaryTeal.copy(alpha = 0.14f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = TeamSeatPrimaryTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "محادثات الفرق المنضم إليها",
                        fontFamily = TajawalFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = titleColor
                    )
                    Text(
                        text = "اختر الفريق اللي عاوز تفتح شاته دلوقتي",
                        fontFamily = TajawalFontFamily,
                        fontSize = 12.5.sp,
                        color = TeamSeatBodyMuted
                    )
                }
            }

            androidx.compose.material3.HorizontalDivider(color = TeamSeatDividerColor.copy(alpha = 0.6f))

            teams.forEach { teamOption ->
                Surface(
                    onClick = { onSelectTeam(teamOption) },
                    shape = RoundedCornerShape(16.dp),
                    color = itemBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, TeamSeatPrimaryTeal.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = TeamSeatPrimaryTeal.copy(alpha = 0.16f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "💬", fontSize = 18.sp)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = teamOption.projectName,
                                fontFamily = TajawalFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${teamOption.category} • ${teamOption.memberIds.size.coerceAtLeast(1)} أعضاء",
                                fontFamily = TajawalFontFamily,
                                fontSize = 12.sp,
                                color = TeamSeatPrimaryTeal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = TeamSeatPrimaryTeal,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
