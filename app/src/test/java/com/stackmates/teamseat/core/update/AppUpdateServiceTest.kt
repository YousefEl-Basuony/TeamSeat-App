package com.stackmates.teamseat.core.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateServiceTest {

    @Test
    fun `isNewerVersion compares semver and build number accurately`() {
        assertTrue(AppUpdateService.isNewerVersion("v1.0.1", "1.0.0+1", currentBuild = 1))
        assertTrue(AppUpdateService.isNewerVersion("v1.0.0+2", "1.0.0+1", currentBuild = 1))
        assertTrue(AppUpdateService.isNewerVersion("v1.1.0", "1.0", currentBuild = 1))
        assertFalse(AppUpdateService.isNewerVersion("v1.0.0+1", "1.0.0+1", currentBuild = 1))
        assertFalse(AppUpdateService.isNewerVersion("v0.9.9", "1.0.0+1", currentBuild = 1))
    }

    @Test
    fun `selectBestApkAsset matches device ABI priority and falls back to release apk`() {
        val assets = listOf(
            GitHubReleaseAsset("app-armeabi-v7a-release.apk", "https://example.com/v7a.apk", 100L),
            GitHubReleaseAsset("app-arm64-v8a-release.apk", "https://example.com/v8a.apk", 120L),
            GitHubReleaseAsset("app-x86_64-release.apk", "https://example.com/x86.apk", 130L),
            GitHubReleaseAsset("app-release.apk", "https://example.com/universal.apk", 150L),
            GitHubReleaseAsset("notes.txt", "https://example.com/notes.txt", 10L)
        )

        val arm64 = AppUpdateService.selectBestApkAsset(assets, listOf("arm64-v8a", "armeabi-v7a"))
        assertEquals("app-arm64-v8a-release.apk", arm64?.name)

        val x86Only = AppUpdateService.selectBestApkAsset(
            assets.filter { it.name.contains("x86_64") || it.name == "app-release.apk" },
            listOf("x86_64")
        )
        assertEquals("app-x86_64-release.apk", x86Only?.name)

        val universalFallback = AppUpdateService.selectBestApkAsset(
            listOf(
                GitHubReleaseAsset("checksums.txt", "https://example.com/c.txt", 10L),
                GitHubReleaseAsset("app-release.apk", "https://example.com/u.apk", 200L)
            ),
            listOf("arm64-v8a")
        )
        assertEquals("app-release.apk", universalFallback?.name)

        assertNull(AppUpdateService.selectBestApkAsset(emptyList(), listOf("arm64-v8a")))
    }

    @Test
    fun `isForcedRelease detects FORCE tags and cleanReleaseNotes strips them`() {
        assertTrue(AppUpdateService.isForcedRelease("[FORCE] تحديث أمني مهم"))
        assertTrue(AppUpdateService.isForcedRelease("[إجباري] يرجى التحديث الآن"))
        assertFalse(AppUpdateService.isForcedRelease("تحسينات عامة في الواجهة"))

        assertEquals(
            "تحديث أمني مهم",
            AppUpdateService.cleanReleaseNotes("[FORCE] تحديث أمني مهم")
        )
        assertEquals(
            "يرجى التحديث الآن",
            AppUpdateService.cleanReleaseNotes("[إجباري] يرجى التحديث الآن")
        )
    }
}
