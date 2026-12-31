package com.example.util

import android.content.ClipData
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.SSLException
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

    const val USER_AGENT = "VTSOLAR-App"
    const val GITHUB_ACCEPT_HEADER = "application/vnd.github.v3+json"
    const val UPDATE_APK_FILENAME = "VTSOLAR-update.apk"
    const val APK_MIME_TYPE = "application/vnd.android.package-archive"
}

data class UpdateInfo(
    val currentVersion: String,
    val currentVersionCode: Int,
    val latestTag: String,
    val releaseNotes: String,
    val apkDownloadUrl: String?,
    val apkAssetName: String?,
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

    data class Error(
        val message: String,
    ) : UpdateCheckResult
}

sealed interface ApkDownloadResult {
    data class Success(
        val downloadedApk: DownloadedApk,
    ) : ApkDownloadResult

    data class Failure(
        val errorMessage: String,
    ) : ApkDownloadResult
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

    /**
     * Bước A (Chuẩn không lỗi 403): Kiểm tra bản phát hành mới nhất trực tiếp qua trang
     * https://github.com/viettan7002-code/VTSOLAR-/releases/latest (đọc header Location redirect
     * sang /releases/tag/<tag> mà KHÔNG gọi api.github.com nên không bao giờ bị giới hạn HTTP 403).
     */
    suspend fun checkLatestRelease(
        currentVersionName: String = BuildConfig.VERSION_NAME,
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val latestUrl = URL(UpdateConfig.RELEASES_PAGE_URL)
            connection = (latestUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 15_000
                setRequestProperty("User-Agent", UpdateConfig.USER_AGENT)
                setRequestProperty("Accept", "text/html,application/xhtml+xml")
            }

            val code = connection.responseCode
            val resolvedTagUrl = when (code) {
                HttpURLConnection.HTTP_MOVED_PERM,
                HttpURLConnection.HTTP_MOVED_TEMP,
                HttpURLConnection.HTTP_SEE_OTHER,
                307,
                308,
                -> connection.getHeaderField("Location").orEmpty().trim()
                HttpURLConnection.HTTP_NOT_FOUND -> {
                    return@withContext UpdateCheckResult.Error(
                        "HTTP 404: Không tìm thấy bản phát hành mới nhất trên GitHub Releases.",
                    )
                }
                HttpURLConnection.HTTP_OK -> connection.url.toString()
                else -> {
                    return@withContext UpdateCheckResult.Error(
                        "Không thể kiểm tra phiên bản mới từ GitHub (HTTP $code).",
                    )
                }
            }

            val tagMatch = Regex("/releases/tag/([^/?#\\s]+)").find(resolvedTagUrl)
            val tagName = tagMatch?.groupValues?.getOrNull(1)?.trim().orEmpty()
            if (tagName.isBlank()) {
                return@withContext UpdateCheckResult.Error(
                    "Chưa tìm thấy thẻ phát hành (Release tag) nào trên kho GitHub.",
                )
            }

            val releasePageUrl = "https://github.com/${UpdateConfig.GITHUB_REPO}/releases/tag/$tagName"
            val (apkDownloadUrl, apkAssetName) = resolveApkAssetForTag(tagName)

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
                        releaseNotes = "",
                        apkDownloadUrl = apkDownloadUrl,
                        apkAssetName = apkAssetName,
                        releasePageUrl = releasePageUrl,
                    ),
                )
            } else {
                UpdateCheckResult.UpToDate(
                    currentVersion = currentVersionName,
                    latestTag = tagName,
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            UpdateCheckResult.Error(formatDetailedError("Kiểm tra cập nhật thất bại", e))
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Đọc danh sách tệp đính kèm trực tiếp từ GitHub HTML expanded_assets (không tốn quota API),
     * đồng thời dự phòng đường dẫn tải trực tiếp chuẩn VTSOLAR-<tag>.apk nếu cần.
     */
    private fun resolveApkAssetForTag(tagName: String): Pair<String, String> {
        val defaultAssetName = "VTSOLAR-$tagName.apk"
        val defaultDownloadUrl =
            "https://github.com/${UpdateConfig.GITHUB_REPO}/releases/download/$tagName/$defaultAssetName"

        return runCatching {
            val assetsUrl = URL(
                "https://github.com/${UpdateConfig.GITHUB_REPO}/releases/expanded_assets/$tagName",
            )
            val conn = (assetsUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = 12_000
                readTimeout = 12_000
                setRequestProperty("User-Agent", UpdateConfig.USER_AGENT)
                setRequestProperty("Accept", "text/html")
            }
            try {
                if (conn.responseCode in 200..299) {
                    val html = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                    val apkHrefRegex = Regex("""href="(/[^"]+/releases/download/[^"]+\.apk)"""", RegexOption.IGNORE_CASE)
                    val matchedPath = apkHrefRegex.find(html)?.groupValues?.getOrNull(1)
                    if (!matchedPath.isNullOrBlank()) {
                        val fullUrl = "https://github.com$matchedPath"
                        val fileName = matchedPath.substringAfterLast('/').ifBlank { defaultAssetName }
                        return@runCatching fullUrl to fileName
                    }
                }
            } finally {
                conn.disconnect()
            }
            defaultDownloadUrl to defaultAssetName
        }.getOrElse {
            defaultDownloadUrl to defaultAssetName
        }
    }

    /**
     * Kiểm tra quyền cài đặt ứng dụng không rõ nguồn gốc (API 26+).
     */
    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    /**
     * Tạo Intent mở trang cấp quyền "Cài đặt ứng dụng không rõ nguồn gốc" cho đúng gói VTSOLAR.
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
     * Bước B & C: Tải trực tiếp APK từ browser_download_url trong Dispatchers.IO
     * (tự động xử lý redirect 301/302/303/307/308 sang objects.githubusercontent.com)
     * và ghi thẳng vào thư mục Downloads công khai bằng MediaStore.Downloads (Android 10–14+,
     * KHÔNG dùng Environment.getExternalStoragePublicDirectory + FileOutputStream).
     */
    suspend fun downloadApkInApp(
        context: Context,
        apkUrl: String,
        onProgress: (percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): ApkDownloadResult = withContext(Dispatchers.IO) {
        if (apkUrl.isBlank()) {
            return@withContext ApkDownloadResult.Failure(
                "Chưa có file APK đính kèm trong bản phát hành mới nhất.",
            )
        }
        if (!apkUrl.startsWith("https://")) {
            return@withContext ApkDownloadResult.Failure(
                "Liên kết tải APK không hợp lệ (chỉ hỗ trợ HTTPS): $apkUrl",
            )
        }

        var connection: HttpURLConnection? = null
        try {
            val redirectOutcome = openFollowingHttpsRedirects(apkUrl)
            if (redirectOutcome.connection == null) {
                return@withContext ApkDownloadResult.Failure(
                    redirectOutcome.errorMessage ?: "Không thể kết nối tới máy chủ tải tệp APK.",
                )
            }
            connection = redirectOutcome.connection

            val totalBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connection.contentLengthLong
            } else {
                connection.contentLength.toLong()
            }

            onProgress(0, 0L, totalBytes)

            val downloadedApk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveToPublicDownloadsMediaStore(
                    context = context,
                    inputStream = connection.inputStream,
                    totalBytes = totalBytes,
                    onProgress = onProgress,
                )
            } else {
                saveToAppExternalDownloadsLegacy(
                    context = context,
                    inputStream = connection.inputStream,
                    totalBytes = totalBytes,
                    onProgress = onProgress,
                )
            }

            ApkDownloadResult.Success(downloadedApk)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            ApkDownloadResult.Failure(formatDetailedError("Tải bản cập nhật thất bại", e))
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
    ): DownloadedApk {
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI

        // Xóa tệp VTSOLAR-update.apk cũ (nếu do app này tạo trước đó) qua ContentResolver
        runCatching {
            val selection = "${MediaStore.Downloads.DISPLAY_NAME} = ?"
            val selectionArgs = arrayOf(UpdateConfig.UPDATE_APK_FILENAME)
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

        val insertedUri = resolver.insert(collection, values)
            ?: throw IOException("MediaStore.Downloads không tạo được tệp ${UpdateConfig.UPDATE_APK_FILENAME} trong thư mục Tải xuống.")

        try {
            val outputStream = resolver.openOutputStream(insertedUri)
                ?: throw IOException("Không thể mở luồng ghi MediaStore OutputStream cho tệp cập nhật.")

            val downloadedBytes = outputStream.use { output ->
                streamWithProgress(
                    inputStream = inputStream,
                    outputStream = output,
                    totalBytes = totalBytes,
                    onProgress = onProgress,
                )
            }

            if (downloadedBytes <= 0L) {
                throw IOException("Tệp APK tải về rỗng (0 byte). Vui lòng thử lại.")
            }

            // Hoàn tất ghi tệp để hiển thị ngay trong Quản lý tệp -> Tải xuống (Downloads)
            val finalizeValues = ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }
            resolver.update(insertedUri, finalizeValues, null, null)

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

    /**
     * Dự phòng an toàn cho Android 7–9 (API 24–28), sử dụng thư mục riêng của ứng dụng + FileProvider
     * (tuyệt đối không dùng Environment.getExternalStoragePublicDirectory + FileOutputStream).
     */
    private suspend fun saveToAppExternalDownloadsLegacy(
        context: Context,
        inputStream: InputStream,
        totalBytes: Long,
        onProgress: (percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): DownloadedApk {
        val targetDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.cacheDir, "updates")
        if (!targetDir.exists() && !targetDir.mkdirs()) {
            throw IOException("Không thể tạo thư mục lưu bản cập nhật: ${targetDir.absolutePath}")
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
                throw IOException("Tệp APK tải về rỗng (0 byte). Vui lòng thử lại.")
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
                isPublicDownloads = false,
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

        BufferedInputStream(inputStream, 32 * 1024).use { input ->
            val buffer = ByteArray(32 * 1024)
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
                if (percent != lastReportedPercent || (now - lastReportTimeMs) >= 180L) {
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
     * Bước D: Mở trình cài đặt gói của Android trực tiếp từ content:// Uri trả về bởi
     * MediaStore.Downloads (Android 10–14+) hoặc FileProvider (Android 7–9).
     */
    fun launchApkInstaller(
        context: Context,
        downloadedApk: DownloadedApk,
    ): Result<Unit> {
        return try {
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(downloadedApk.installUri, UpdateConfig.APK_MIME_TYPE)
                clipData = ClipData.newRawUri(downloadedApk.savedFileName, downloadedApk.installUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private data class RedirectOpenResult(
        val connection: HttpURLConnection? = null,
        val errorMessage: String? = null,
    )

    private fun openFollowingHttpsRedirects(initialUrl: String): RedirectOpenResult {
        var currentUrl = initialUrl
        val maxRedirects = 10

        for (hop in 0..maxRedirects) {
            if (!currentUrl.startsWith("https://")) {
                return RedirectOpenResult(
                    errorMessage = "Chuyển hướng tải APK không an toàn (không phải HTTPS): $currentUrl",
                )
            }

            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = 20_000
                readTimeout = 45_000
                setRequestProperty("User-Agent", UpdateConfig.USER_AGENT)
                setRequestProperty("Accept", "*/*")
            }

            val status = conn.responseCode
            when (status) {
                HttpURLConnection.HTTP_OK -> return RedirectOpenResult(connection = conn)
                HttpURLConnection.HTTP_MOVED_PERM,
                HttpURLConnection.HTTP_MOVED_TEMP,
                HttpURLConnection.HTTP_SEE_OTHER,
                307,
                308,
                -> {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (location.isNullOrBlank()) {
                        return RedirectOpenResult(
                            errorMessage = "Máy chủ phản hồi chuyển hướng (HTTP $status) nhưng thiếu địa chỉ Location.",
                        )
                    }
                    currentUrl = URL(URL(currentUrl), location).toString()
                }
                else -> {
                    val snippet = readErrorSnippet(conn)
                    conn.disconnect()
                    val detail = if (snippet.isNotBlank()) " - $snippet" else ""
                    return RedirectOpenResult(
                        errorMessage = "Máy chủ từ chối tải tệp APK (HTTP $status$detail).",
                    )
                }
            }
        }
        return RedirectOpenResult(
            errorMessage = "Quá số lần chuyển hướng (redirect) khi tải tệp APK từ GitHub.",
        )
    }

    private fun readErrorSnippet(conn: HttpURLConnection): String {
        return runCatching {
            val stream = conn.errorStream ?: return ""
            BufferedReader(InputStreamReader(stream)).use { reader ->
                val raw = reader.readText().trim()
                if (raw.startsWith("{")) {
                    JSONObject(raw).optString("message", "").trim()
                } else {
                    raw.take(140)
                }
            }
        }.getOrDefault("")
    }

    private fun formatDetailedError(prefix: String, e: Exception): String {
        val reason = when (e) {
            is UnknownHostException -> "Không thể phân giải tên miền GitHub (kiểm tra kết nối Wi-Fi/4G)."
            is SocketTimeoutException -> "Hết thời gian chờ kết nối máy chủ GitHub."
            is SSLException -> "Lỗi bảo mật SSL/HTTPS (${e.localizedMessage ?: e.javaClass.simpleName})."
            else -> e.localizedMessage?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
        }
        return "$prefix: $reason"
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
