package com.example.util

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext

object UpdateConfig {
    /**
     * Repository GitHub chính thức của VTSOLAR (định dạng "OWNER/REPO").
     */
    const val GITHUB_REPO = "viettan7002-code/VTSOLAR-"

    val LATEST_RELEASE_API_URL: String
        get() = "https://api.github.com/repos/$GITHUB_REPO/releases/latest"

    val RELEASES_PAGE_URL: String
        get() = "https://github.com/$GITHUB_REPO/releases/latest"

    const val UPDATE_APK_FILENAME = "vtsolar-update.apk"
}

data class UpdateInfo(
    val currentVersion: String,
    val currentVersionCode: Int,
    val latestTag: String,
    val releaseNotes: String,
    val apkDownloadUrl: String?,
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

sealed interface UpdateDownloadState {
    data object Idle : UpdateDownloadState

    data class Downloading(
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : UpdateDownloadState

    data class ReadyToInstall(
        val apkFile: File,
    ) : UpdateDownloadState

    data class Failed(
        val errorMessage: String,
    ) : UpdateDownloadState
}

object AppUpdateChecker {

    suspend fun checkLatestRelease(
        currentVersionName: String = BuildConfig.VERSION_NAME,
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL(UpdateConfig.LATEST_RELEASE_API_URL)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "VTSOLAR-Android/$currentVersionName")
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

            // Locate the attached .apk asset URL on the GitHub Release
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

            if (isNewerVersion(
                    latestTag = tagName,
                    currentVersionName = currentVersionName,
                    currentVersionCode = currentVersionCode,
                )
            ) {
                UpdateCheckResult.UpdateAvailable(
                    UpdateInfo(
                        currentVersion = currentVersionName,
                        currentVersionCode = currentVersionCode,
                        latestTag = tagName,
                        releaseNotes = releaseNotes,
                        apkDownloadUrl = apkDownloadUrl,
                        releasePageUrl = htmlUrl,
                    ),
                )
            } else {
                UpdateCheckResult.UpToDate(
                    currentVersion = currentVersionName,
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
     * Checks whether this app has permission to request Android package installation (API 26+).
     */
    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    /**
     * Builds the system settings Intent for granting "Install unknown apps" permission to VTSOLAR.
     */
    fun createManageUnknownAppSourcesIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                "package:${context.packageName}".toUri(),
            )
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }

    /**
     * Downloads the APK in-app over HTTPS with explicit redirect following (supports GitHub
     * redirects to release-assets.githubusercontent.com / objects.githubusercontent.com)
     * into app-private external Downloads (`vtsolar-update.apk`) and streams live progress.
     */
    suspend fun downloadApkInApp(
        context: Context,
        apkUrl: String,
        onProgress: (percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): File? = withContext(Dispatchers.IO) {
        if (!apkUrl.startsWith("https://")) return@withContext null

        val targetDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.cacheDir, "updates")
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }

        val finalApkFile = File(targetDir, UpdateConfig.UPDATE_APK_FILENAME)
        val tempPartFile = File(targetDir, "${UpdateConfig.UPDATE_APK_FILENAME}.part")

        var connection: HttpURLConnection? = null
        try {
            if (tempPartFile.exists()) tempPartFile.delete()

            connection = openFollowingHttpsRedirects(apkUrl) ?: return@withContext null

            val totalBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connection.contentLengthLong
            } else {
                connection.contentLength.toLong()
            }

            var downloadedBytes = 0L
            var lastReportedPercent = -1
            var lastReportTimeMs = 0L

            onProgress(0, 0L, totalBytes)

            BufferedInputStream(connection.inputStream, 16 * 1024).use { input ->
                FileOutputStream(tempPartFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        coroutineContext.ensureActive()
                        val bytesRead = input.read(buffer)
                        if (bytesRead == -1) break

                        output.write(buffer, 0, bytesRead)
                        downloadedBytes += bytesRead

                        val percent = if (totalBytes > 0L) {
                            ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                        } else {
                            -1
                        }

                        val now = System.currentTimeMillis()
                        if (percent != lastReportedPercent || (now - lastReportTimeMs) >= 200L) {
                            lastReportedPercent = percent
                            lastReportTimeMs = now
                            onProgress(percent, downloadedBytes, totalBytes)
                        }
                    }
                    output.flush()
                }
            }

            if (downloadedBytes <= 0L || !tempPartFile.exists()) {
                tempPartFile.delete()
                return@withContext null
            }

            if (finalApkFile.exists()) {
                finalApkFile.delete()
            }
            val renamed = tempPartFile.renameTo(finalApkFile)
            if (!renamed) {
                tempPartFile.copyTo(finalApkFile, overwrite = true)
                tempPartFile.delete()
            }

            onProgress(100, downloadedBytes, if (totalBytes > 0L) totalBytes else downloadedBytes)
            finalApkFile
        } catch (_: Exception) {
            runCatching { tempPartFile.delete() }
            null
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Opens the downloaded APK via FileProvider to trigger Android's system package update prompt
     * ("Cập nhật ứng dụng này?") without FileUriExposedException on Android 7-15+.
     */
    fun launchApkInstaller(
        context: Context,
        apkFile: File,
    ): Boolean {
        if (!apkFile.exists()) return false
        return try {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${BuildConfig.APPLICATION_ID}.fileprovider",
                apkFile,
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun openFollowingHttpsRedirects(initialUrl: String): HttpURLConnection? {
        var currentUrl = initialUrl
        val maxRedirects = 8

        for (hop in 0..maxRedirects) {
            if (!currentUrl.startsWith("https://")) return null
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "VTSOLAR-Android/${BuildConfig.VERSION_NAME}")
                if (hop == 0) {
                    setRequestProperty("Accept", "application/octet-stream")
                }
            }

            val status = conn.responseCode
            when (status) {
                HttpURLConnection.HTTP_OK -> return conn
                HttpURLConnection.HTTP_MOVED_PERM,
                HttpURLConnection.HTTP_MOVED_TEMP,
                HttpURLConnection.HTTP_SEE_OTHER,
                307,
                308,
                -> {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (location.isNullOrBlank()) return null
                    currentUrl = URL(URL(currentUrl), location).toString()
                }
                else -> {
                    conn.disconnect()
                    return null
                }
            }
        }
        return null
    }

    internal fun isNewerVersion(
        latestTag: String,
        currentVersionName: String,
        currentVersionCode: Int,
    ): Boolean {
        val latestParts = parseVersionNumbers(latestTag)
        val currentNameParts = parseVersionNumbers(currentVersionName)
        if (latestParts.isEmpty() || currentNameParts.isEmpty()) return false

        val effectiveCurrentParts = if (latestParts.size >= 3 && currentNameParts.size == 2) {
            listOf(currentNameParts[0], currentNameParts[1], currentVersionCode)
        } else {
            currentNameParts
        }

        val maxLen = maxOf(latestParts.size, effectiveCurrentParts.size)
        for (i in 0 until maxLen) {
            val latestNum = latestParts.getOrElse(i) { 0 }
            val currentNum = effectiveCurrentParts.getOrElse(i) { 0 }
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
