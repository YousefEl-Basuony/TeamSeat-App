package com.stackmates.teamseat.core.update

data class GitHubReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long
)

data class AppUpdateInfo(
    val currentVersion: String,
    val currentBuildNumber: Int,
    val latestVersion: String,
    val latestBuildNumber: Int?,
    val downloadUrl: String,
    val fallbackBrowserUrl: String,
    val releaseNotes: String,
    val fileSizeBytes: Long,
    val isForced: Boolean
) {
    val fileSizeMbText: String
        get() = if (fileSizeBytes > 0L) {
            String.format(java.util.Locale.US, "%.1f MB", fileSizeBytes / (1024.0 * 1024.0))
        } else {
            "—"
        }
}

sealed interface DownloadProgress {
    data class Downloading(val percent: Int, val downloadedBytes: Long, val totalBytes: Long) : DownloadProgress
    data class Completed(val filePath: String) : DownloadProgress
    data class Error(val message: String) : DownloadProgress
}
