package com.nicefactory.mp3editorstudio.media

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class AudioPlaybackHelper(context: Context) {

    private val player: ExoPlayer = ExoPlayer.Builder(context.applicationContext).build()
    private val prefs = context.applicationContext.getSharedPreferences("nice_app_audio_effects", Context.MODE_PRIVATE)
    private val handler = Handler(Looper.getMainLooper())
    private var stopRunnable: Runnable? = null
    private var loadedUri: Uri? = null

    init {
        val savedGain = prefs.getFloat("volume_gain", 1.0f).coerceIn(0f, 1f)
        player.volume = savedGain
    }

    fun playUri(uri: Uri) {
        cancelRangeTimer()
        if (loadedUri != uri) {
            loadedUri = uri
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
        } else if (player.playbackState == androidx.media3.common.Player.STATE_IDLE ||
            player.playbackState == androidx.media3.common.Player.STATE_ENDED
        ) {
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            player.seekTo(0L)
        }
        player.volume = prefs.getFloat("volume_gain", player.volume).coerceIn(0f, 1f)
        player.play()
    }

    fun previewRange(uri: Uri, startMs: Long, endMs: Long) {
        cancelRangeTimer()
        val safeStart = startMs.coerceAtLeast(0L)
        loadedUri = uri
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.seekTo(safeStart)
        player.volume = prefs.getFloat("volume_gain", player.volume).coerceIn(0f, 1f)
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

    fun seekTo(ms: Long) {
        player.seekTo(ms.coerceAtLeast(0L))
    }

    fun seekTo(uri: Uri, ms: Long) {
        val target = ms.coerceAtLeast(0L)
        if (loadedUri != uri) {
            loadedUri = uri
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
        }
        player.seekTo(target)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        player.volume = clamped
    }

    fun getVolume(): Float = player.volume

    fun isPlaying(): Boolean = player.isPlaying

    fun currentPositionMs(): Long = player.currentPosition.coerceAtLeast(0L)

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
