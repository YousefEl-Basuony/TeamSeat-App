package com.stackmates.teamseat.core.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File

data class InstalledAppVersion(
    val versionName: String,
    val buildNumber: Int,
    val supportedAbis: List<String>
)

enum class ApkInstallResult {
    LAUNCHED,
    NEEDS_PERMISSION,
    FAILED
}

/**
 * Native Android helper for reading installed version/ABIs, launching APK installation
 * via FileProvider, and opening fallback browser download URLs.
 */
object ApkInstaller {

    @Suppress("DEPRECATION")
    fun getAppVersionInfo(context: Context): InstalledAppVersion {
        val pm = context.packageManager
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            pm.getPackageInfo(context.packageName, 0)
        }
        val versionName = packageInfo.versionName ?: "1.0.0"
        val buildNumber = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode.toInt()
        } else {
            packageInfo.versionCode
        }
        return InstalledAppVersion(
            versionName = versionName,
            buildNumber = buildNumber,
            supportedAbis = Build.SUPPORTED_ABIS.toList()
        )
    }

    fun installApk(context: Context, apkFile: File): ApkInstallResult {
        if (!apkFile.exists()) return ApkInstallResult.FAILED

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return runCatching {
                context.startActivity(settingsIntent)
                ApkInstallResult.NEEDS_PERMISSION
            }.getOrDefault(ApkInstallResult.FAILED)
        }

        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(installIntent)
            ApkInstallResult.LAUNCHED
        }.getOrDefault(ApkInstallResult.FAILED)
    }

    fun openUrlInBrowser(context: Context, url: String): Boolean {
        if (url.isBlank()) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
