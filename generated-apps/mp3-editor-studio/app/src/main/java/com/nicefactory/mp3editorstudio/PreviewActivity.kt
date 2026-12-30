package com.nicefactory.mp3editorstudio

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.mp3editorstudio.databinding.ActivityPreviewBinding
import com.nicefactory.mp3editorstudio.media.AudioPlaybackHelper
import com.nicefactory.mp3editorstudio.media.WaveformExtractor
import com.nicefactory.mp3editorstudio.storage.SafStorageManager
import com.nicefactory.mp3editorstudio.ui.RecordAdapter
import com.nicefactory.mp3editorstudio.ui.UiRecord
import java.util.concurrent.Executors

class PreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPreviewBinding
    private var adapter: RecordAdapter? = null
    private var audioHelper: AudioPlaybackHelper? = null
    private var lastWaveformUri: Uri? = null
    private val playheadHandler = Handler(Looper.getMainLooper())
    private val playheadRunnable = object : Runnable {
        override fun run() {
            val helper = audioHelper ?: return
            val pos = helper.currentPositionMs()
            val dur = helper.durationMs()
            binding.waveformCanvasSlot.setPositionMs(pos)
            if (dur > 0L) {
                binding.playbackSeekBar.progress = ((pos * 1000L) / dur).toInt().coerceIn(0, 1000)
                binding.playbackDurationText.text = AudioPlaybackHelper.formatDurationMs(dur)
            }
            binding.playbackPositionText.text = AudioPlaybackHelper.formatDurationMs(pos)
            if (helper.isPlaying()) {
                playheadHandler.postDelayed(this, 200L)
            }
        }
    }
    private val workerExecutor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                if (item.uriString.isNotEmpty()) {
                    val uri = Uri.parse(item.uriString)
                    MainActivity.lastSelectedFileUri = uri
                    lastWaveformUri = null
                    loadWaveformIfReady()
                    binding.playbackTrackTitle.text = item.title
                    audioHelper?.playUri(uri)
                    startPlayheadTicker()
                    Snackbar.make(binding.root, "Loaded: ${item.title}", Snackbar.LENGTH_SHORT).show()
                } else {
                    Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
                }
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.previewQueueList.layoutManager = LinearLayoutManager(this)
        binding.previewQueueList.adapter = adapter

        refreshJoinQueue()

        audioHelper = AudioPlaybackHelper(this)

        binding.waveformCanvasSlot.onSeekRequested = { targetMs ->
            val uri = MainActivity.lastSelectedFileUri
            if (uri != null) {
                audioHelper?.seekTo(uri, targetMs)
                binding.waveformCanvasSlot.setPositionMs(targetMs)
            }
        }
        loadWaveformIfReady()

        val fxPrefs = getSharedPreferences("nice_app_audio_effects", Context.MODE_PRIVATE)
        val initialVolPct = (fxPrefs.getFloat("volume_gain", 1.0f) * 100f).toInt().coerceIn(0, 100)
        binding.playbackVolumeBar.progress = initialVolPct
        binding.playbackVolumeLabel.text = "Volume: ${initialVolPct}%"
        binding.playbackVolumeBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val gain = (progress / 100f).coerceIn(0f, 1f)
                binding.playbackVolumeLabel.text = "Volume: ${progress}%"
                audioHelper?.setVolume(gain)
                if (fromUser) {
                    fxPrefs.edit().putFloat("volume_gain", gain).apply()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        binding.playbackSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                val uri = MainActivity.lastSelectedFileUri ?: return
                val dur = audioHelper?.durationMs() ?: 0L
                if (dur > 0L) {
                    val targetMs = (progress.toLong() * dur) / 1000L
                    audioHelper?.seekTo(uri, targetMs)
                    binding.playbackPositionText.text = AudioPlaybackHelper.formatDurationMs(targetMs)
                    binding.waveformCanvasSlot.setPositionMs(targetMs)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        updatePlayerTrackLabel()

        binding.compareChips.setOnCheckedStateChangeListener { group, checkedIds ->
            val chipId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<com.google.android.material.chip.Chip>(chipId) ?: return@setOnCheckedStateChangeListener
            val label = chip.text?.toString().orEmpty().lowercase()
            val targetUri = when {
                label.contains("original") -> MainActivity.lastOriginalAudioUri ?: MainActivity.lastSelectedFileUri
                label.contains("cut") || label.contains("join") || label.contains("edited") -> MainActivity.lastExportedAudioUri ?: MainActivity.lastSelectedFileUri
                else -> MainActivity.lastSelectedFileUri
            }
            if (targetUri != null) {
                MainActivity.lastSelectedFileUri = targetUri
                lastWaveformUri = null
                loadWaveformIfReady()
                updatePlayerTrackLabel()
            } else {
                Snackbar.make(binding.root, "Import or export an audio file first.", Snackbar.LENGTH_SHORT).show()
            }
        }

        binding.btnPlayPreview.setOnClickListener {
            val uri = MainActivity.lastSelectedFileUri
            if (uri == null) {
                Snackbar.make(binding.root, "Select an audio file first.", Snackbar.LENGTH_LONG).setAction("Import") { startActivity(Intent(this, ImportActivity::class.java)) }.show()
            } else {
                audioHelper?.playUri(uri)
                updatePlayerTrackLabel()
                startPlayheadTicker()
            }
        }

        binding.btnPausePreview.setOnClickListener {
            audioHelper?.pause()
            stopPlayheadTicker()
        }

        binding.btnStopPreview.setOnClickListener {
            audioHelper?.stop()
            stopPlayheadTicker()
            binding.waveformCanvasSlot.setPositionMs(0L)
            binding.playbackSeekBar.progress = 0
            binding.playbackPositionText.text = "00:00"
        }
    }
    private fun refreshJoinQueue() {
        val rows = MainActivity.selectedAudioQueue.mapIndexed { idx, item ->
            UiRecord(idx.toLong() + 1L, item.name, item.meta, item.uri.toString())
        }
        adapter?.submitList(rows)
    }

    private fun updateWaveformTrimRange() {
        val startMs = 0L
        val endMs = 0L
        binding.waveformCanvasSlot.setTrimRange(startMs, endMs)
    }

    private fun loadWaveformIfReady() {
        val uri = MainActivity.lastSelectedFileUri ?: return
        if (lastWaveformUri == uri) return
        lastWaveformUri = uri
        binding.waveformCanvasSlotCaption.text = "Decoding PCM waveform..."
        workerExecutor.execute {
            val info = SafStorageManager.readFileInfo(this, uri)
            val (peaks, durationMs) = WaveformExtractor.extractPeaks(this, uri, 96)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                binding.waveformCanvasSlot.setWaveform(peaks, durationMs)
                
                updateWaveformTrimRange()
                val durLabel = if (durationMs > 0L) AudioPlaybackHelper.formatDurationMs(durationMs) else "Unknown"
                binding.waveformCanvasSlotCaption.text = "${info.displayName} · ${durLabel} · Tap waveform to seek"
                if (durationMs > 0L) {
                    binding.playbackDurationText.text = AudioPlaybackHelper.formatDurationMs(durationMs)
                }
            }
        }
    }

    private fun updatePlayerTrackLabel() {
        val uri = MainActivity.lastSelectedFileUri
        if (uri == null) {
            binding.playbackTrackTitle.text = "No audio selected — tap Import"
            return
        }
        val info = SafStorageManager.readFileInfo(this, uri)
        binding.playbackTrackTitle.text = info.displayName
    }

    private fun startPlayheadTicker() {
        playheadHandler.removeCallbacks(playheadRunnable)
        playheadHandler.post(playheadRunnable)
    }

    private fun stopPlayheadTicker() {
        playheadHandler.removeCallbacks(playheadRunnable)
    }
    override fun onResume() {
        super.onResume()
        refreshJoinQueue()
        loadWaveformIfReady()
        updatePlayerTrackLabel()
        if (audioHelper?.isPlaying() == true) startPlayheadTicker()
    }

    override fun onPause() {
        stopPlayheadTicker()
        super.onPause()
    }

    override fun onDestroy() {
        stopPlayheadTicker()
        audioHelper?.release()
        audioHelper = null
        workerExecutor.shutdownNow()
        super.onDestroy()
    }
}
