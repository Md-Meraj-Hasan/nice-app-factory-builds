package com.nicefactory.mp3editorstudio.media

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class AudioPlaybackHelper(context: Context) {

    private val player: ExoPlayer = ExoPlayer.Builder(context.applicationContext).build()
    private val handler = Handler(Looper.getMainLooper())
    private var stopRunnable: Runnable? = null

    fun playUri(uri: Uri) {
        cancelRangeTimer()
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.play()
    }

    fun previewRange(uri: Uri, startMs: Long, endMs: Long) {
        cancelRangeTimer()
        val safeStart = startMs.coerceAtLeast(0L)
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.seekTo(safeStart)
        player.play()

        if (endMs > safeStart) {
            val durationMs = endMs - safeStart
            val runnable = Runnable { player.pause() }
            stopRunnable = runnable
            handler.postDelayed(runnable, durationMs)
        }
    }

    fun pause() {
        cancelRangeTimer()
        player.pause()
    }

    fun stop() {
        cancelRangeTimer()
        player.stop()
        player.seekTo(0L)
    }

    fun setVolume(volume: Float) {
        player.volume = volume.coerceIn(0f, 1f)
    }

    fun currentPositionMs(): Long = player.currentPosition

    fun durationMs(): Long = player.duration.coerceAtLeast(0L)

    fun release() {
        cancelRangeTimer()
        player.release()
    }

    private fun cancelRangeTimer() {
        stopRunnable?.let { handler.removeCallbacks(it) }
        stopRunnable = null
    }

    companion object {
        fun parseTimeMs(raw: String): Long? {
            val text = raw.trim()
            if (text.isEmpty()) return null
            if (text.contains(":")) {
                val parts = text.split(":")
                if (parts.size == 2) {
                    val mins = parts[0].toLongOrNull() ?: return null
                    val secs = parts[1].toLongOrNull() ?: return null
                    if (mins < 0 || secs < 0 || secs >= 60) return null
                    return (mins * 60L + secs) * 1000L
                }
                return null
            }
            val numeric = text.toLongOrNull() ?: return null
            return if (numeric >= 0L) numeric else null
        }

        fun formatDurationMs(ms: Long): String {
            val totalSec = (ms.coerceAtLeast(0L)) / 1000L
            val mins = totalSec / 60L
            val secs = totalSec % 60L
            return String.format("%02d:%02d", mins, secs)
        }

        fun isValidRange(startMs: Long, endMs: Long): Boolean {
            return startMs >= 0L && endMs > startMs
        }
    }
}
