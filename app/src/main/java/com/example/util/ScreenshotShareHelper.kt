package com.example.util

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.View
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import com.example.BuildConfig
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume

object ScreenshotShareHelper {

    suspend fun captureAndShare(
        activity: Activity,
        targetView: View,
    ): Boolean {
        val bitmap = captureViewBitmap(activity, targetView) ?: return false

        val imageFile = withContext(Dispatchers.IO) {
            saveBitmapToCache(activity, bitmap)
        }
        bitmap.recycle()

        if (imageFile == null) return false

        return withContext(Dispatchers.Main) {
            try {
                val contentUri = FileProvider.getUriForFile(
                    activity,
                    "${BuildConfig.APPLICATION_ID}.fileprovider",
                    imageFile,
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    putExtra(Intent.EXTRA_TEXT, activity.getString(R.string.share_caption))
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(
                    shareIntent,
                    activity.getString(R.string.share_chooser_title),
                )
                activity.startActivity(chooser)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    private suspend fun captureViewBitmap(
        activity: Activity,
        view: View,
    ): Bitmap? {
        val width = view.width
        val height = view.height
        if (width <= 0 || height <= 0) return null

        val bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val location = IntArray(2)
            view.getLocationInWindow(location)
            val rect = Rect(
                location[0],
                location[1],
                location[0] + width,
                location[1] + height,
            )

            val copySuccess = suspendCancellableCoroutine { continuation ->
                try {
                    PixelCopy.request(
                        activity.window,
                        rect,
                        bitmap,
                        { copyResult ->
                            if (continuation.isActive) {
                                continuation.resume(copyResult == PixelCopy.SUCCESS)
                            }
                        },
                        Handler(Looper.getMainLooper()),
                    )
                } catch (_: Exception) {
                    if (continuation.isActive) {
                        continuation.resume(false)
                    }
                }
            }

            if (copySuccess) {
                return bitmap
            }
        }

        // Fallback for API 24-25 or if PixelCopy failed
        return withContext(Dispatchers.Main) {
            try {
                val canvas = Canvas(bitmap)
                view.draw(canvas)
                bitmap
            } catch (_: Exception) {
                bitmap.recycle()
                null
            }
        }
    }

    private fun saveBitmapToCache(
        activity: Activity,
        bitmap: Bitmap,
    ): File? {
        return try {
            val dir = File(activity.cacheDir, "screenshots").apply { mkdirs() }
            // Keep cache tidy by removing screenshots older than the latest few
            dir.listFiles()
                ?.sortedByDescending { it.lastModified() }
                ?.drop(3)
                ?.forEach { it.delete() }

            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val outFile = File(dir, "vtsolar_$stamp.png")
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
                stream.flush()
            }
            outFile
        } catch (_: Exception) {
            null
        }
    }
}
