package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object UpdateConfig {
    /**
     * Thay đổi hằng số này theo tài khoản và tên repository GitHub của bạn (định dạng "OWNER/REPO").
     */
    const val GITHUB_REPO = "TanNguyen/VTSOLAR"

    val LATEST_RELEASE_API_URL: String
        get() = "https://api.github.com/repos/$GITHUB_REPO/releases/latest"

    val RELEASES_PAGE_URL: String
        get() = "https://github.com/$GITHUB_REPO/releases/latest"
}

data class UpdateInfo(
    val currentVersion: String,
    val latestTag: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val releasePageUrl: String,
)

sealed interface UpdateCheckResult {
    data class UpToDate(
        val currentVersion: String,
        val latestTag: String,
    ) : UpdateCheckResult

    data class UpdateAvailable(
        val info: UpdateInfo,
    ) : UpdateCheckResult

    data object NotFound : UpdateCheckResult
    data object NetworkError : UpdateCheckResult
}

object AppUpdateChecker {

    suspend fun checkLatestRelease(
        currentVersion: String = BuildConfig.VERSION_NAME,
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL(UpdateConfig.LATEST_RELEASE_API_URL)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "VTSOLAR-Android/$currentVersion")
            }

            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext UpdateCheckResult.NotFound
            }
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.NetworkError
            }

            val bodyText = BufferedReader(InputStreamReader(connection.inputStream)).use { reader ->
                reader.readText()
            }
            val json = JSONObject(bodyText)
            val tagName = json.optString("tag_name", "").trim()
            if (tagName.isBlank()) {
                return@withContext UpdateCheckResult.NotFound
            }

            val htmlUrl = json.optString("html_url", UpdateConfig.RELEASES_PAGE_URL)
                .ifBlank { UpdateConfig.RELEASES_PAGE_URL }
            val releaseNotes = json.optString("body", "").trim()

            // Find the first attached .apk asset URL; fallback to GitHub release page
            var apkDownloadUrl: String? = null
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    val downloadUrl = asset.optString("browser_download_url", "")
                    if (name.endsWith(".apk", ignoreCase = true) && downloadUrl.startsWith("https://")) {
                        apkDownloadUrl = downloadUrl
                        break
                    }
                }
            }

            if (isNewerVersion(latestTag = tagName, currentVersion = currentVersion)) {
                UpdateCheckResult.UpdateAvailable(
                    UpdateInfo(
                        currentVersion = currentVersion,
                        latestTag = tagName,
                        releaseNotes = releaseNotes,
                        downloadUrl = apkDownloadUrl ?: htmlUrl,
                        releasePageUrl = htmlUrl,
                    ),
                )
            } else {
                UpdateCheckResult.UpToDate(
                    currentVersion = currentVersion,
                    latestTag = tagName,
                )
            }
        } catch (_: Exception) {
            UpdateCheckResult.NetworkError
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Opens the GitHub Release or APK download URL in the system browser using a zero-permission
     * ACTION_VIEW Intent (Google Play Creator Program compliant — no REQUEST_INSTALL_PACKAGES).
     */
    fun openReleaseInBrowser(
        context: Context,
        url: String,
    ): Boolean {
        val safeUrl = url.takeIf { it.startsWith("https://") } ?: UpdateConfig.RELEASES_PAGE_URL
        return try {
            val intent = Intent(Intent.ACTION_VIEW, safeUrl.toUri()).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    internal fun isNewerVersion(
        latestTag: String,
        currentVersion: String,
    ): Boolean {
        val latestParts = parseVersionNumbers(latestTag)
        val currentParts = parseVersionNumbers(currentVersion)
        if (latestParts.isEmpty() || currentParts.isEmpty()) return false

        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val latestNum = latestParts.getOrElse(i) { 0 }
            val currentNum = currentParts.getOrElse(i) { 0 }
            if (latestNum != currentNum) {
                return latestNum > currentNum
            }
        }
        return false
    }

    private fun parseVersionNumbers(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        return Regex("\\d+").findAll(cleaned)
            .mapNotNull { it.value.toIntOrNull() }
            .toList()
    }
}
