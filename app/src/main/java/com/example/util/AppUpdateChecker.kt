package com.example.util

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import androidx.annotation.RequiresApi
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
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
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

    const val UPDATE_APK_FILENAME = "VTSOLAR-update.apk"
    const val APK_MIME_TYPE = "application/vnd.android.package-archive"
}

data class UpdateInfo(
    val currentVersion: String,
    val currentVersionCode: Int,
    val latestTag: String,
    val releaseNotes: String,
    val apkDownloadUrl: String?,
    val releasePageUrl: String,
)

data class DownloadedApk(
    val installUri: Uri,
    val savedFileName: String,
    val isPublicDownloads: Boolean,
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
        val downloadedApk: DownloadedApk,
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
     * Downloads the APK in-app over HTTPS (following GitHub redirects) directly into the device's
     * public `Download` directory as `VTSOLAR-update.apk` so the file survives uninstalling an
     * older version of VTSOLAR. Uses `MediaStore.Downloads` on Android 10+ (zero permissions) and
     * falls back cleanly on Android 7–9.
     */
    suspend fun downloadApkInApp(
        context: Context,
        apkUrl: String,
        onProgress: (percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): DownloadedApk? = withContext(Dispatchers.IO) {
        if (!apkUrl.startsWith("https://")) return@withContext null

        var connection: HttpURLConnection? = null
        try {
            connection = openFollowingHttpsRedirects(apkUrl) ?: return@withContext null

            val totalBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connection.contentLengthLong
            } else {
                connection.contentLength.toLong()
            }

            onProgress(0, 0L, totalBytes)

            val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveToPublicDownloadsMediaStore(
                    context = context,
                    inputStream = connection.inputStream,
                    totalBytes = totalBytes,
                    onProgress = onProgress,
                )
            } else {
                saveToLegacyDownloads(
                    context = context,
                    inputStream = connection.inputStream,
                    totalBytes = totalBytes,
                    onProgress = onProgress,
                )
            }

            result
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private suspend fun saveToPublicDownloadsMediaStore(
        context: Context,
        inputStream: InputStream,
        totalBytes: Long,
        onProgress: (percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): DownloadedApk? {
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI

        // Overwrite any previous VTSOLAR-update.apk owned by this app inside public Download/
        runCatching {
            val selection = "${MediaStore.Downloads.DISPLAY_NAME} = ? AND ${MediaStore.Downloads.RELATIVE_PATH} LIKE ?"
            val selectionArgs = arrayOf(
                UpdateConfig.UPDATE_APK_FILENAME,
                "${Environment.DIRECTORY_DOWNLOADS}%",
            )
            resolver.query(
                collection,
                arrayOf(MediaStore.Downloads._ID),
                selection,
                selectionArgs,
                null,
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID)
                while (cursor.moveToNext()) {
                    val existingUri = ContentUris.withAppendedId(collection, cursor.getLong(idColumn))
                    runCatching { resolver.delete(existingUri, null, null) }
                }
            }
        }

        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, UpdateConfig.UPDATE_APK_FILENAME)
            put(MediaStore.Downloads.MIME_TYPE, UpdateConfig.APK_MIME_TYPE)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }

        val insertedUri = resolver.insert(collection, values) ?: return null

        try {
            val downloadedBytes = resolver.openOutputStream(insertedUri, "w")?.use { output ->
                streamWithProgress(
                    inputStream = inputStream,
                    outputStream = output,
                    totalBytes = totalBytes,
                    onProgress = onProgress,
                )
            } ?: 0L

            if (downloadedBytes <= 0L) {
                runCatching { resolver.delete(insertedUri, null, null) }
                return null
            }

            // Mark file as completed and visible in File Manager -> Downloads
            val finalizeValues = ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }
            resolver.update(insertedUri, finalizeValues, null, null)

            // Read back the actual display name (normally "VTSOLAR-update.apk")
            val actualName = runCatching {
                resolver.query(
                    insertedUri,
                    arrayOf(MediaStore.Downloads.DISPLAY_NAME),
                    null,
                    null,
                    null,
                )?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
            }.getOrNull()?.takeIf { it.isNotBlank() } ?: UpdateConfig.UPDATE_APK_FILENAME

            onProgress(100, downloadedBytes, if (totalBytes > 0L) totalBytes else downloadedBytes)
            return DownloadedApk(
                installUri = insertedUri,
                savedFileName = actualName,
                isPublicDownloads = true,
            )
        } catch (e: Exception) {
            runCatching { resolver.delete(insertedUri, null, null) }
            throw e
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun saveToLegacyDownloads(
        context: Context,
        inputStream: InputStream,
        totalBytes: Long,
        onProgress: (percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): DownloadedApk? {
        val publicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val usePublicDir = runCatching {
            if (!publicDir.exists()) publicDir.mkdirs()
            publicDir.exists() && publicDir.canWrite()
        }.getOrDefault(false)

        val targetDir = if (usePublicDir) {
            publicDir
        } else {
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: File(context.cacheDir, "updates")
        }
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }

        val finalApkFile = File(targetDir, UpdateConfig.UPDATE_APK_FILENAME)
        val tempPartFile = File(targetDir, "${UpdateConfig.UPDATE_APK_FILENAME}.part")

        try {
            if (tempPartFile.exists()) tempPartFile.delete()

            val downloadedBytes = FileOutputStream(tempPartFile).use { output ->
                streamWithProgress(
                    inputStream = inputStream,
                    outputStream = output,
                    totalBytes = totalBytes,
                    onProgress = onProgress,
                )
            }

            if (downloadedBytes <= 0L || !tempPartFile.exists()) {
                tempPartFile.delete()
                return null
            }

            if (finalApkFile.exists()) {
                finalApkFile.delete()
            }
            if (!tempPartFile.renameTo(finalApkFile)) {
                tempPartFile.copyTo(finalApkFile, overwrite = true)
                tempPartFile.delete()
            }

            val contentUri = FileProvider.getUriForFile(
                context,
                "${BuildConfig.APPLICATION_ID}.fileprovider",
                finalApkFile,
            )

            onProgress(100, downloadedBytes, if (totalBytes > 0L) totalBytes else downloadedBytes)
            return DownloadedApk(
                installUri = contentUri,
                savedFileName = finalApkFile.name,
                isPublicDownloads = usePublicDir,
            )
        } catch (e: Exception) {
            runCatching { tempPartFile.delete() }
            throw e
        }
    }

    private suspend fun streamWithProgress(
        inputStream: InputStream,
        outputStream: OutputStream,
        totalBytes: Long,
        onProgress: (percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): Long {
        var downloadedBytes = 0L
        var lastReportedPercent = -1
        var lastReportTimeMs = 0L

        BufferedInputStream(inputStream, 16 * 1024).use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                coroutineContext.ensureActive()
                val bytesRead = input.read(buffer)
                if (bytesRead == -1) break

                outputStream.write(buffer, 0, bytesRead)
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
            outputStream.flush()
        }
        return downloadedBytes
    }

    /**
     * Opens the downloaded APK via its content:// Uri (MediaStore.Downloads on Android 10+ or
     * FileProvider on Android 7–9) to launch Android's package installer safely.
     */
    fun launchApkInstaller(
        context: Context,
        downloadedApk: DownloadedApk,
    ): Boolean {
        return try {
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(downloadedApk.installUri, UpdateConfig.APK_MIME_TYPE)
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
