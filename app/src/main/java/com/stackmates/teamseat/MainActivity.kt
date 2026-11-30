package com.stackmates.teamseat

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging
import com.stackmates.teamseat.core.theme.TeamSeatTheme
import com.stackmates.teamseat.data.local.AppSettingsManager
import com.stackmates.teamseat.data.local.LocalAppSettings
import com.stackmates.teamseat.navigation.AppNavGraph
import com.stackmates.teamseat.notifications.TeamSeatNotificationHelper
import com.stackmates.teamseat.ui.components.appDarkModeEnabled

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        TeamSeatNotificationHelper.ensureChannel(applicationContext)
        TeamSeatNotificationHelper.schedulePeriodicSync(applicationContext)
        runCatching {
            FirebaseMessaging.getInstance().subscribeToTopic(TeamSeatNotificationHelper.ALL_USERS_TOPIC)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            val settingsManager = remember { AppSettingsManager(applicationContext) }
            var appSettings by remember { mutableStateOf(settingsManager.getSettings()) }
            appDarkModeEnabled = appSettings.isDarkMode

            CompositionLocalProvider(LocalAppSettings provides appSettings) {
                TeamSeatTheme(
                    darkTheme = appSettings.isDarkMode,
                    rtl = appSettings.languageCode != "en"
                ) {
                    AppNavGraph(
                        appSettings = appSettings,
                        onUpdateAppSettings = { updated ->
                            appSettings = updated
                            appDarkModeEnabled = updated.isDarkMode
                            settingsManager.saveSettings(updated)
                        }
                    )
                }
            }
        }
    }
}
