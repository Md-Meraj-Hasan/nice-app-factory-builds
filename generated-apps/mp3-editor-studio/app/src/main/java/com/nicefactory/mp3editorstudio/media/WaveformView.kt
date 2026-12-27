package com.nicefactory.mp3editorstudio.media

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Chunked audio waveform extractor using Android MediaExtractor + MediaCodec.
 * Streams decoded PCM samples in bounded chunks so large MP3 files never load wholly into heap.
 */
object WaveformExtractor {

    /**
     * Pure JVM-testable helper: normalize raw RMS values into 0f..1f display bars.
     */
    fun normalizePeaks(rawPeaks: FloatArray): FloatArray {
        if (rawPeaks.isEmpty()) return FloatArray(0)
        var maxVal = 0f
        for (v in rawPeaks) {
            if (v.isFinite() && v > maxVal) maxVal = v
        }
        if (maxVal <= 1e-6f) return FloatArray(rawPeaks.size)
        return FloatArray(rawPeaks.size) { i ->
            val v = rawPeaks[i]
            if (v.isFinite() && v > 0f) (v / maxVal).coerceIn(0f, 1f) else 0f
        }
    }

    /**
     * Pure JVM-testable helper: compute RMS amplitude per bar from signed 16-bit PCM samples.
     */
    fun computeRmsPeaks(pcmSamples: ShortArray, barCount: Int): FloatArray {
        if (pcmSamples.isEmpty() || barCount <= 0) return FloatArray(0)
        val bucketSize = max(1, pcmSamples.size / barCount)
        val raw = FloatArray(barCount)
        for (b in 0 until barCount) {
            val start = b * bucketSize
            if (start >= pcmSamples.size) break
            val end = min(pcmSamples.size, start + bucketSize)
            var sumSq = 0.0
            for (i in start until end) {
                val sample = pcmSamples[i].toDouble() / 32768.0
                sumSq += sample * sample
            }
            val count = max(1, end - start)
            raw[b] = sqrt(sumSq / count).toFloat()
        }
        return normalizePeaks(raw)
    }

    /**
     * Background-thread extractor returning normalized bars + durationMs.
     * Call off the main UI thread (e.g. inside Executors.newSingleThreadExecutor()).
     */
    fun extractPeaks(context: Context, audioUri: Uri, barCount: Int = 96): Pair<FloatArray, Long> {
        val safeBars = barCount.coerceIn(16, 256)
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(context, audioUri, null)
            var audioTrackIndex = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val tf = extractor.getTrackFormat(i)
                val mime = tf.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    format = tf
                    break
                }
            }
            if (audioTrackIndex < 0 || format == null) {
                return FloatArray(safeBars) to 0L
            }
            extractor.selectTrack(audioTrackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return FloatArray(safeBars) to 0L
            val durationUs = if (format.containsKey(MediaFormat.KEY_DURATION)) {
                format.getLong(MediaFormat.KEY_DURATION)
            } else 0L
            val durationMs = max(0L, durationUs / 1000L)

            val bucketEnergy = DoubleArray(safeBars)
            val bucketCounts = LongArray(safeBars)

            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            val maxSamplesPerSecondGuard = 0

            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(5000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val sampleSize = extractor.readSampleData(inBuf, 0)
                            if (sampleSize < 0) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 5000L)
                if (outIdx >= 0) {
                    val outBuf = codec.getOutputBuffer(outIdx)
                    if (outBuf != null && info.size > 0) {
                        val barIdx = if (durationUs > 0L) {
                            ((info.presentationTimeUs.toDouble() / durationUs.toDouble()) * safeBars)
                                .toInt()
                                .coerceIn(0, safeBars - 1)
                        } else maxSamplesPerSecondGuard

                        outBuf.position(info.offset)
                        outBuf.limit(info.offset + info.size)
                        val shortBuf = outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                        val remaining = shortBuf.remaining()
                        val stride = max(1, remaining / 64)
                        var i = 0
                        while (i < remaining) {
                            val amp = abs(shortBuf.get(i).toDouble()) / 32768.0
                            bucketEnergy[barIdx] += amp * amp
                            bucketCounts[barIdx] += 1L
                            i += stride
                        }
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        outputDone = true
                    }
                }
            }

            val raw = FloatArray(safeBars) { idx ->
                val count = bucketCounts[idx]
                if (count > 0L) sqrt(bucketEnergy[idx] / count).toFloat() else 0f
            }
            return normalizePeaks(raw) to durationMs
        } catch (_: Exception) {
            return FloatArray(safeBars) to 0L
        } finally {
            try {
                codec?.stop()
            } catch (_: Exception) {
            }
            try {
                codec?.release()
            } catch (_: Exception) {
            }
            try {
                extractor.release()
            } catch (_: Exception) {
            }
        }
    }
}

/**
 * Interactive Waveform View with highlighted trim region and touch-to-seek playhead.
 */
class WaveformView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var peaks: FloatArray = FloatArray(0)
    private var durationMs: Long = 0L
    private var positionMs: Long = 0L
    private var trimStartMs: Long = 0L
    private var trimEndMs: Long = 0L

    var onSeekRequested: ((Long) -> Unit)? = null

    private val activeBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0D9488")
        strokeCap = Paint.Cap.ROUND
    }
    private val mutedBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#64748B")
        alpha = 110
        strokeCap = Paint.Cap.ROUND
    }
    private val regionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#14B8A6")
        alpha = 36
    }
    private val playheadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F59E0B")
        strokeWidth = 4f
    }

    fun setWaveform(newPeaks: FloatArray, totalDurationMs: Long) {
        peaks = WaveformExtractor.normalizePeaks(newPeaks)
        durationMs = max(0L, totalDurationMs)
        if (trimEndMs <= 0L || trimEndMs > durationMs) {
            trimEndMs = durationMs
        }
        invalidate()
    }

    fun setTrimRange(startMs: Long, endMs: Long) {
        trimStartMs = startMs.coerceIn(0L, max(0L, durationMs))
        trimEndMs = if (endMs > trimStartMs) endMs.coerceAtMost(durationMs) else durationMs
        invalidate()
    }

    fun setPositionMs(currentMs: Long) {
        positionMs = currentMs.coerceIn(0L, max(0L, durationMs))
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val midY = h / 2f
        val safeDur = if (durationMs > 0L) durationMs.toFloat() else 1f
        val startX = (trimStartMs / safeDur).coerceIn(0f, 1f) * w
        val endX = (trimEndMs / safeDur).coerceIn(0f, 1f) * w

        if (endX > startX) {
            canvas.drawRect(startX, 0f, endX, h, regionPaint)
        }

        if (peaks.isEmpty()) {
            canvas.drawLine(0f, midY, w, midY, mutedBarPaint.apply { strokeWidth = 3f })
            return
        }

        val step = w / peaks.size.toFloat()
        val barWidth = max(2f, step * 0.55f)
        activeBarPaint.strokeWidth = barWidth
        mutedBarPaint.strokeWidth = barWidth

        for (i in peaks.indices) {
            val x = i * step + step / 2f
            val barH = max(6f, peaks[i] * (h * 0.85f))
            val paint = if (x in startX..endX) activeBarPaint else mutedBarPaint
            canvas.drawLine(x, midY - barH / 2f, x, midY + barH / 2f, paint)
        }

        if (durationMs > 0L) {
            val headX = (positionMs / safeDur).coerceIn(0f, 1f) * w
            canvas.drawLine(headX, 0f, headX, h, playheadPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (durationMs <= 0L) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> {
                val fraction = (event.x / max(1f, width.toFloat())).coerceIn(0f, 1f)
                val targetMs = (fraction * durationMs).toLong()
                positionMs = targetMs
                onSeekRequested?.invoke(targetMs)
                invalidate()
                if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
