package com.stackmates.teamseat.core.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stackmates.teamseat.core.theme.TajawalFontFamily
import com.stackmates.teamseat.core.theme.TeamSeatTheme
import com.stackmates.teamseat.ui.components.TeamSeatPrimaryTeal
import kotlinx.coroutines.launch
import java.io.File

private enum class UpdateUiStep {
    IDLE,
    DOWNLOADING,
    READY_TO_INSTALL,
    NEEDS_PERMISSION,
    ERROR
}

@Composable
fun AppUpdateDialog(
    updateInfo: AppUpdateInfo,
    isDarkMode: Boolean = false,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var uiStep by remember { mutableStateOf(UpdateUiStep.IDLE) }
    var progressPercent by remember { mutableIntStateOf(0) }
    var downloadedApkPath by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val cardBg = if (isDarkMode) Color(0xFF132125) else Color.White
    val textPrimary = if (isDarkMode) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val textMuted = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val badgeBg = if (isDarkMode) Color(0xFF1A3338) else Color(0xFFE6F6F5)

    fun launchInstall(path: String) {
        when (ApkInstaller.installApk(context, File(path))) {
            ApkInstallResult.LAUNCHED -> uiStep = UpdateUiStep.READY_TO_INSTALL
            ApkInstallResult.NEEDS_PERMISSION -> uiStep = UpdateUiStep.NEEDS_PERMISSION
            ApkInstallResult.FAILED -> {
                uiStep = UpdateUiStep.ERROR
                errorMessage = "تعذر فتح المثبت تلقائياً — جرب التحميل من المتصفح."
            }
        }
    }

    Dialog(
        onDismissRequest = {
            if (!updateInfo.isForced && uiStep != UpdateUiStep.DOWNLOADING) {
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !updateInfo.isForced && uiStep != UpdateUiStep.DOWNLOADING,
            dismissOnClickOutside = !updateInfo.isForced && uiStep != UpdateUiStep.DOWNLOADING
        )
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = cardBg,
            tonalElevation = 8.dp,
            shadowElevation = 16.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = TeamSeatPrimaryTeal,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (updateInfo.isForced) "تحديث إجباري متاح" else "تحديث جديد متاح",
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = textPrimary
                        )
                        Text(
                            text = "حجم التحديث: ${updateInfo.fileSizeMbText}",
                            fontFamily = TajawalFontFamily,
                            fontSize = 12.5.sp,
                            color = textMuted
                        )
                    }
                }

                // Version comparison pill
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = badgeBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "v${updateInfo.currentVersion}",
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = textMuted
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = TeamSeatPrimaryTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "v${updateInfo.latestVersion}",
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = TeamSeatPrimaryTeal
                        )
                    }
                }

                // Release notes
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "الجديد في التحديث:",
                        fontFamily = TajawalFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = textPrimary
                    )
                    Text(
                        text = updateInfo.releaseNotes,
                        fontFamily = TajawalFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = textMuted
                    )
                }

                // Live progress / permission guidance / error
                when (uiStep) {
                    UpdateUiStep.DOWNLOADING -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "جاري تحميل التحديث...",
                                    fontFamily = TajawalFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    color = textPrimary
                                )
                                Text(
                                    text = "$progressPercent%",
                                    fontFamily = TajawalFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = TeamSeatPrimaryTeal
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progressPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = TeamSeatPrimaryTeal,
                                trackColor = badgeBg
                            )
                        }
                    }

                    UpdateUiStep.NEEDS_PERMISSION -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF59E0B).copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "فعّل «السماح بتثبيت التطبيقات من هذا المصدر» من الإعدادات اللي اتفتحتلك، وبعدها ارجع واضغط «تثبيت دلوقتي» بدون إعادة تحميل.",
                                fontFamily = TajawalFontFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = if (isDarkMode) Color(0xFFFDE68A) else Color(0xFF92400E),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    UpdateUiStep.ERROR -> {
                        Text(
                            text = errorMessage ?: "حصل خطأ غير متوقع.",
                            fontFamily = TajawalFontFamily,
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    else -> Unit
                }

                // Primary CTA
                if (uiStep == UpdateUiStep.NEEDS_PERMISSION || uiStep == UpdateUiStep.READY_TO_INSTALL) {
                    Button(
                        onClick = {
                            downloadedApkPath?.let { launchInstall(it) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TeamSeatPrimaryTeal)
                    ) {
                        Icon(Icons.Rounded.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "تثبيت دلوقتي",
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (uiStep != UpdateUiStep.DOWNLOADING) {
                    Button(
                        onClick = {
                            uiStep = UpdateUiStep.DOWNLOADING
                            progressPercent = 0
                            errorMessage = null
                            scope.launch {
                                AppUpdateService.downloadApk(context, updateInfo.downloadUrl).collect { state ->
                                    when (state) {
                                        is DownloadProgress.Downloading -> {
                                            progressPercent = state.percent
                                        }
                                        is DownloadProgress.Completed -> {
                                            downloadedApkPath = state.filePath
                                            launchInstall(state.filePath)
                                        }
                                        is DownloadProgress.Error -> {
                                            uiStep = UpdateUiStep.ERROR
                                            errorMessage = state.message
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TeamSeatPrimaryTeal)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "تحديث الآن",
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Always-available browser fallback
                TextButton(
                    onClick = { ApkInstaller.openUrlInBrowser(context, updateInfo.fallbackBrowserUrl) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInBrowser,
                        contentDescription = null,
                        tint = textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "لو التثبيت ما فتحش، حمّل من المتصفح",
                        fontFamily = TajawalFontFamily,
                        fontSize = 12.5.sp,
                        color = textMuted
                    )
                }

                // Optional "Later" button
                if (!updateInfo.isForced && uiStep != UpdateUiStep.DOWNLOADING) {
                    TextButton(
                        onClick = {
                            AppUpdateService.saveSkippedVersion(context, updateInfo.latestVersion)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "بعدين",
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = textMuted
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppUpdateDialogPreview() {
    TeamSeatTheme {
        AppUpdateDialog(
            updateInfo = AppUpdateInfo(
                currentVersion = "1.0.0",
                currentBuildNumber = 1,
                latestVersion = "1.1.0",
                latestBuildNumber = 2,
                downloadUrl = "https://github.com/YousefEl-Basuony/TeamSeat-App/releases/latest",
                fallbackBrowserUrl = "https://github.com/YousefEl-Basuony/TeamSeat-App/releases/latest",
                releaseNotes = "• تحسين سرعة خريطة المقاعد التفاعلية\n• إضافة إشعارات فورية لطلبات الانضمام\n• إصلاحات عامة في الشات",
                fileSizeBytes = 24_600_000L,
                isForced = false
            ),
            isDarkMode = false,
            onDismiss = {}
        )
    }
}
