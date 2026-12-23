package com.nice.mp3editor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.nice.mp3editor.databinding.ActivityPreviewBinding
import com.nice.mp3editor.media.AudioPlaybackHelper
import com.nice.mp3editor.storage.SafStorageManager

class PreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPreviewBinding
    private var audioHelper: AudioPlaybackHelper? = null

    private val openSingleAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            SafStorageManager.persistReadPermission(this, uri)
            MainActivity.lastSelectedFileUri = uri
            val info = SafStorageManager.readFileInfo(this, uri)
            val meta = "${info.mimeType} · ${SafStorageManager.formatFileSize(info.sizeBytes)}"
            if (MainActivity.selectedAudioQueue.none { it.uri == uri }) {
                MainActivity.selectedAudioQueue.add(SelectedQueueItem(uri, info.displayName, meta))
            }
            Snackbar.make(binding.root, "Loaded audio: ${info.displayName}", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        audioHelper = AudioPlaybackHelper(this)

        binding.card_preview_now_playing.setOnClickListener { openSingleAudioLauncher.launch(arrayOf("audio/*")) }

        binding.btn_preview_selected_section.setOnClickListener {
            val uri = MainActivity.lastSelectedFileUri
            if (uri == null) {
                Snackbar.make(binding.root, "Select an audio file first.", Snackbar.LENGTH_LONG).show()
            } else {
                val startMs = 0L
                val endMs = 0L
                if (endMs > 0L && !AudioPlaybackHelper.isValidRange(startMs, endMs)) {
                    Snackbar.make(binding.root, "End time must be greater than start time.", Snackbar.LENGTH_SHORT).show()
                } else {
                    audioHelper?.previewRange(uri, startMs, endMs)
                    Snackbar.make(binding.root, "Previewing from ${AudioPlaybackHelper.formatDurationMs(startMs)}", Snackbar.LENGTH_SHORT).show()
                }
            }
        }

        binding.btn_preview_play.setOnClickListener {
            val uri = MainActivity.lastSelectedFileUri
            if (uri == null) {
                Snackbar.make(binding.root, "Select an audio file first.", Snackbar.LENGTH_LONG).show()
            } else {
                audioHelper?.playUri(uri)
            }
        }

        binding.btn_preview_pause.setOnClickListener { audioHelper?.pause() }

        binding.btn_preview_stop.setOnClickListener { audioHelper?.stop() }

        binding.btn_preview_go_export.setOnClickListener {
            startActivity(Intent(this, ExportActivity::class.java))
        }
    }
    override fun onDestroy() {
        audioHelper?.release()
        audioHelper = null
        super.onDestroy()
    }
}
