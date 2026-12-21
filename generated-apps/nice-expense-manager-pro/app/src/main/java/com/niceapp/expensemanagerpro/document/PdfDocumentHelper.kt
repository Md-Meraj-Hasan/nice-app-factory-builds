package com.niceapp.expensemanagerpro.document

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Native Android PDF reader (PdfRenderer) and exporter (PdfDocument).
 * Handles OOM-safe page scaling and writes directly to user-selected SAF URIs.
 */
object PdfDocumentHelper {

    /**
     * Pure JVM-testable helper: scale page dimensions to fit within maxWidthPx preserving aspect ratio.
     */
    fun calculateScaledDimensions(srcWidth: Int, srcHeight: Int, maxWidthPx: Int): Pair<Int, Int> {
        if (srcWidth <= 0 || srcHeight <= 0 || maxWidthPx <= 0) return 1 to 1
        val targetW = maxWidthPx.coerceAtLeast(1)
        val scale = targetW.toFloat() / srcWidth.toFloat()
        val targetH = max(1, (srcHeight * scale).roundToInt())
        return targetW to targetH
    }

    fun getPageCount(context: Context, pdfUri: Uri): Int {
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        return try {
            pfd = context.contentResolver.openFileDescriptor(pdfUri, "r") ?: return 0
            renderer = PdfRenderer(pfd)
            renderer.pageCount
        } finally {
            try {
                renderer?.close()
            } catch (_: Exception) {
            }
            try {
                pfd?.close()
            } catch (_: Exception) {
            }
        }
    }

    fun renderPageBitmap(context: Context, pdfUri: Uri, pageIndex: Int, maxWidthPx: Int = 1280): Bitmap? {
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        var page: PdfRenderer.Page? = null
        return try {
            pfd = context.contentResolver.openFileDescriptor(pdfUri, "r") ?: return null
            renderer = PdfRenderer(pfd)
            if (pageIndex !in 0 until renderer.pageCount) return null
            page = renderer.openPage(pageIndex)
            val (w, h) = calculateScaledDimensions(page.width, page.height, maxWidthPx)
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            Canvas(bitmap).drawColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            bitmap
        } finally {
            try {
                page?.close()
            } catch (_: Exception) {
            }
            try {
                renderer?.close()
            } catch (_: Exception) {
            }
            try {
                pfd?.close()
            } catch (_: Exception) {
            }
        }
    }

    fun exportTextToPdfUri(
        context: Context,
        outputUri: Uri,
        title: String,
        lines: List<String>
    ): Int {
        val doc = PdfDocument()
        try {
            val pageW = 595 // A4 points
            val pageH = 842
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 18f
                isFakeBoldText = true
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.DKGRAY
                textSize = 12f
            }

            val linesPerPage = 38
            val chunks = if (lines.isEmpty()) listOf(emptyList()) else lines.chunked(linesPerPage)
            chunks.forEachIndexed { idx, chunk ->
                val pageInfo = PdfDocument.PageInfo.Builder(pageW, pageH, idx + 1).create()
                val page = doc.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)
                var y = 48f
                if (idx == 0) {
                    canvas.drawText(title.take(80), 40f, y, titlePaint)
                    y += 30f
                }
                for (line in chunk) {
                    canvas.drawText(line.take(96), 40f, y, bodyPaint)
                    y += 18f
                }
                doc.finishPage(page)
            }

            context.contentResolver.openOutputStream(outputUri)?.use { out ->
                doc.writeTo(out)
            } ?: error("Cannot open output URI for PDF export.")
            return chunks.size
        } finally {
            doc.close()
        }
    }

    fun mergeImagesToPdfUri(
        context: Context,
        outputUri: Uri,
        images: List<Bitmap>
    ): Int {
        require(images.isNotEmpty()) { "Provide at least one image to build a PDF." }
        val doc = PdfDocument()
        try {
            images.forEachIndexed { idx, bmp ->
                val pageInfo = PdfDocument.PageInfo.Builder(bmp.width, bmp.height, idx + 1).create()
                val page = doc.startPage(pageInfo)
                page.canvas.drawColor(Color.WHITE)
                page.canvas.drawBitmap(bmp, 0f, 0f, null)
                doc.finishPage(page)
            }
            context.contentResolver.openOutputStream(outputUri)?.use { out ->
                doc.writeTo(out)
            } ?: error("Cannot open output URI for image PDF export.")
            return images.size
        } finally {
            doc.close()
        }
    }
}
