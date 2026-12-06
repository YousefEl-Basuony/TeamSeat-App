package com.stackmates.teamseat.core.update

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ParsedAppVersion(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val buildNumber: Int?
) : Comparable<ParsedAppVersion> {

    override fun compareTo(other: ParsedAppVersion): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        if (patch != other.patch) return patch.compareTo(other.patch)
        val aBuild = buildNumber ?: 0
        val bBuild = other.buildNumber ?: 0
        return aBuild.compareTo(bBuild)
    }

    val normalizedTag: String
        get() = "$major.$minor.$patch"
}

/**
 * Hybrid OTA Auto-Update service checking GitHub Releases + optional Firestore `app_config/app_version`.
 */
object AppUpdateService {

    const val GITHUB_OWNER = "YousefEl-Basuony"
    const val GITHUB_REPO = "TeamSeat-App"
    private const val GITHUB_LATEST_RELEASE_URL =
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
    private const val PREFS_NAME = "teamseat_ota_prefs"
    private const val KEY_SKIPPED_VERSION = "skipped_version_tag"

    fun parseVersion(raw: String, fallbackBuildNumber: Int? = null): ParsedAppVersion {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        val parts = cleaned.split("+", limit = 2)
        val semverNums = parts[0]
            .substringBefore("-")
            .split(".")
            .mapNotNull { it.trim().toIntOrNull() }
        val parsedBuild = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: fallbackBuildNumber
        return ParsedAppVersion(
            major = semverNums.getOrElse(0) { 0 },
            minor = semverNums.getOrElse(1) { 0 },
            patch = semverNums.getOrElse(2) { 0 },
            buildNumber = parsedBuild
        )
    }

    fun isNewerVersion(
        candidateRaw: String,
        currentRaw: String,
        candidateBuild: Int? = null,
        currentBuild: Int = 1
    ): Boolean {
        val candidate = parseVersion(candidateRaw, candidateBuild)
        val current = parseVersion(currentRaw, currentBuild)
        return candidate > current
    }

    fun isForcedRelease(notes: String?): Boolean {
        if (notes.isNullOrBlank()) return false
        return notes.contains("[FORCE]", ignoreCase = true) || notes.contains("[إجباري]")
    }

    fun cleanReleaseNotes(notes: String?): String {
        if (notes.isNullOrBlank()) return "تحسينات في الأداء وإصلاحات عامة."
        return notes
            .replace("[FORCE]", "", ignoreCase = true)
            .replace("[إجباري]", "")
            .trim()
            .ifBlank { "تحسينات في الأداء وإصلاحات عامة." }
    }

    fun selectBestApkAsset(
        assets: List<GitHubReleaseAsset>,
        supportedAbis: List<String>
    ): GitHubReleaseAsset? {
        val apkAssets = assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
        if (apkAssets.isEmpty()) return null

        val abiPriority = (supportedAbis + listOf("arm64-v8a", "armeabi-v7a", "x86_64")).distinct()
        for (abi in abiPriority) {
            val match = apkAssets.firstOrNull { it.name.contains(abi, ignoreCase = true) }
            if (match != null) return match
        }
        return apkAssets.firstOrNull { it.name.contains("release", ignoreCase = true) }
            ?: apkAssets.first()
    }

    fun saveSkippedVersion(context: Context, versionTag: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SKIPPED_VERSION, versionTag)
            .apply()
    }

    fun isVersionSkipped(context: Context, versionTag: String): Boolean {
        val skipped = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SKIPPED_VERSION, null)
        return skipped == versionTag
    }

    suspend fun checkForUpdate(
        context: Context,
        respectSkipped: Boolean = true
    ): AppUpdateInfo? {
        val installed = ApkInstaller.getAppVersionInfo(context)
        val githubUpdate = fetchLatestGitHubRelease(installed)
        val firestoreUpdate = fetchFirestoreConfigUpdate(installed)

        val chosen = pickHighestPriorityUpdate(githubUpdate, firestoreUpdate) ?: return null
        if (respectSkipped && !chosen.isForced && isVersionSkipped(context, chosen.latestVersion)) {
            return null
        }
        return chosen
    }

    private fun pickHighestPriorityUpdate(
        github: AppUpdateInfo?,
        firestore: AppUpdateInfo?
    ): AppUpdateInfo? {
        if (github == null) return firestore
        if (firestore == null) return github
        val fsNewer = isNewerVersion(
            candidateRaw = firestore.latestVersion,
            currentRaw = github.latestVersion,
            candidateBuild = firestore.latestBuildNumber,
            currentBuild = github.latestBuildNumber ?: 1
        )
        return when {
            fsNewer -> firestore
            firestore.isForced && !github.isForced &&
                parseVersion(firestore.latestVersion, firestore.latestBuildNumber) ==
                parseVersion(github.latestVersion, github.latestBuildNumber) ->
                github.copy(isForced = true)
            else -> github
        }
    }

    private suspend fun fetchLatestGitHubRelease(
        installed: InstalledAppVersion
    ): AppUpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(GITHUB_LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "TeamSeat-Android-OTA")
            }
            if (conn.responseCode !in 200..299) return@withContext null

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.optString("tag_name").trim()
            if (tagName.isBlank()) return@withContext null

            val notes = json.optString("body")
            val htmlUrl = json.optString(
                "html_url",
                "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
            )
            val assetsJson = json.optJSONArray("assets")
            val assets = buildList {
                if (assetsJson != null) {
                    for (i in 0 until assetsJson.length()) {
                        val item = assetsJson.optJSONObject(i) ?: continue
                        add(
                            GitHubReleaseAsset(
                                name = item.optString("name"),
                                downloadUrl = item.optString("browser_download_url"),
                                sizeBytes = item.optLong("size", 0L)
                            )
                        )
                    }
                }
            }
            val selectedAsset = selectBestApkAsset(assets, installed.supportedAbis)
            val parsed = parseVersion(tagName)
            if (!isNewerVersion(tagName, installed.versionName, parsed.buildNumber, installed.buildNumber)) {
                return@withContext null
            }

            AppUpdateInfo(
                currentVersion = installed.versionName,
                currentBuildNumber = installed.buildNumber,
                latestVersion = parsed.normalizedTag,
                latestBuildNumber = parsed.buildNumber,
                downloadUrl = selectedAsset?.downloadUrl ?: htmlUrl,
                fallbackBrowserUrl = selectedAsset?.downloadUrl ?: htmlUrl,
                releaseNotes = cleanReleaseNotes(notes),
                fileSizeBytes = selectedAsset?.sizeBytes ?: 0L,
                isForced = isForcedRelease(notes)
            )
        }.getOrNull()
    }

    private suspend fun fetchFirestoreConfigUpdate(
        installed: InstalledAppVersion
    ): AppUpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val snap = FirebaseFirestore.getInstance()
                .collection("app_config")
                .document("app_version")
                .get()
                .await()
            if (!snap.exists()) return@withContext null

            val latest = snap.getString("latestVersion")?.trim().orEmpty()
            if (latest.isBlank()) return@withContext null

            val buildNum = snap.getLong("buildNumber")?.toInt()
            val downloadUrl = snap.getString("downloadUrl")?.trim()
                ?: "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
            val notes = snap.getString("releaseNotes")
            val forcedFlag = snap.getBoolean("isForced") ?: false
            val sizeBytes = snap.getLong("fileSizeBytes") ?: 0L

            if (!isNewerVersion(latest, installed.versionName, buildNum, installed.buildNumber)) {
                return@withContext null
            }
            val parsed = parseVersion(latest, buildNum)
            AppUpdateInfo(
                currentVersion = installed.versionName,
                currentBuildNumber = installed.buildNumber,
                latestVersion = parsed.normalizedTag,
                latestBuildNumber = parsed.buildNumber,
                downloadUrl = downloadUrl,
                fallbackBrowserUrl = downloadUrl,
                releaseNotes = cleanReleaseNotes(notes),
                fileSizeBytes = sizeBytes,
                isForced = forcedFlag || isForcedRelease(notes)
            )
        }.getOrNull()
    }

    fun downloadApk(context: Context, downloadUrl: String): Flow<DownloadProgress> = flow {
        emit(DownloadProgress.Downloading(percent = 0, downloadedBytes = 0L, totalBytes = 0L))
        val targetFile = File(context.cacheDir, "teamseat-update.apk")
        if (targetFile.exists()) targetFile.delete()

        var connection: HttpURLConnection? = null
        try {
            var currentUrl = downloadUrl
            var redirects = 0
            while (redirects < 5) {
                connection = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 15000
                    readTimeout = 20000
                    setRequestProperty("User-Agent", "TeamSeat-Android-OTA")
                }
                val code = connection.responseCode
                if (code in 300..399) {
                    val next = connection.getHeaderField("Location") ?: break
                    connection.disconnect()
                    currentUrl = next
                    redirects++
                } else {
                    break
                }
            }

            val conn = connection ?: error("تعذر الاتصال بالسيرفر")
            if (conn.responseCode !in 200..299) {
                emit(DownloadProgress.Error("فشل التحميل (كود ${conn.responseCode})"))
                return@flow
            }

            val totalBytes = conn.contentLengthLong
            var downloadedBytes = 0L
            var lastPercent = -1

            BufferedInputStream(conn.inputStream).use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloadedBytes += read
                        val pct = if (totalBytes > 0L) {
                            ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                        } else {
                            0
                        }
                        if (pct != lastPercent) {
                            lastPercent = pct
                            emit(DownloadProgress.Downloading(pct, downloadedBytes, totalBytes))
                        }
                    }
                    output.flush()
                }
            }
            emit(DownloadProgress.Completed(targetFile.absolutePath))
        } catch (e: Exception) {
            emit(DownloadProgress.Error(e.localizedMessage ?: "حصل خطأ أثناء التحميل"))
        } finally {
            connection?.disconnect()
        }
    }.flowOn(Dispatchers.IO)
}
