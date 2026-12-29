package com.niceappfactory.buildloginspector.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import kotlin.math.max
import kotlin.math.min

/**
 * Native Bitmap image editor supporting OOM-safe decoding, crop, rotate,
 * ColorMatrix filters (grayscale, sepia, brightness), and SAF export.
 */
object ImageEditorHelper {

    /**
     * Pure JVM-testable helper: compute power-of-two inSampleSize to avoid OutOfMemoryError.
     */
    fun computeSampleSize(srcWidth: Int, srcHeight: Int, maxDimPx: Int): Int {
        if (srcWidth <= 0 || srcHeight <= 0 || maxDimPx <= 0) return 1
        var sample = 1
        val largest = max(srcWidth, srcHeight)
        while ((largest / sample) > maxDimPx) {
            sample *= 2
        }
        return sample
    }

    fun decodeSampledBitmap(context: Context, imageUri: Uri, maxDimPx: Int = 2048): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(imageUri)?.use { inp ->
            BitmapFactory.decodeStream(inp, null, bounds)
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight, maxDimPx)
        }
        return context.contentResolver.openInputStream(imageUri)?.use { inp ->
            BitmapFactory.decodeStream(inp, null, opts)
        }
    }

    fun rotateBitmap(source: Bitmap, degrees: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    fun cropBitmap(source: Bitmap, left: Int, top: Int, width: Int, height: Int): Bitmap {
        val safeLeft = left.coerceIn(0, max(0, source.width - 1))
        val safeTop = top.coerceIn(0, max(0, source.height - 1))
        val safeW = min(width.coerceAtLeast(1), source.width - safeLeft)
        val safeH = min(height.coerceAtLeast(1), source.height - safeTop)
        return Bitmap.createBitmap(source, safeLeft, safeTop, safeW, safeH)
    }

    fun applyFilter(source: Bitmap, mode: String): Bitmap {
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val cm = ColorMatrix()
        when (mode.lowercase()) {
            "grayscale" -> cm.setSaturation(0f)
            "sepia" -> {
                cm.setSaturation(0f)
                val sepia = ColorMatrix()
                sepia.setScale(1f, 0.92f, 0.72f, 1f)
                cm.postConcat(sepia)
            }
            "bright" -> cm.set(
                floatArrayOf(
                    1.15f, 0f, 0f, 0f, 18f,
                    0f, 1.15f, 0f, 0f, 18f,
                    0f, 0f, 1.15f, 0f, 18f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            else -> cm.reset()
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { colorFilter = ColorMatrixColorFilter(cm) }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return out
    }

    fun saveBitmapToUri(
        context: Context,
        bitmap: Bitmap,
        outputUri: Uri,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
        quality: Int = 92
    ): Boolean {
        val safeQuality = quality.coerceIn(10, 100)
        return context.contentResolver.openOutputStream(outputUri)?.use { out ->
            bitmap.compress(format, safeQuality, out)
        } ?: false
    }
}
