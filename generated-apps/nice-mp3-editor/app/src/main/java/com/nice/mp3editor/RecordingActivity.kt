package com.nice.mp3editor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.nice.mp3editor.databinding.ActivityRecordBinding
import com.nice.mp3editor.storage.SafStorageManager

class RecordingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecordBinding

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

    private val createAudioLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("audio/mpeg")
    ) { targetUri ->
        val sourceUri = MainActivity.lastSelectedFileUri
        if (targetUri != null && sourceUri != null) {
            val result = SafStorageManager.copyUriSafely(this, sourceUri, targetUri)
            result.onSuccess { bytes ->
                val outInfo = SafStorageManager.readFileInfo(this, targetUri)
                LocalHistoryStore.record(
                    this,
                    outInfo.displayName,
                    "Exported Copy · ${SafStorageManager.formatFileSize(bytes)}",
                    targetUri.toString(),
                    bytes
                )
                Snackbar.make(binding.root, "Saved copy safely (${SafStorageManager.formatFileSize(bytes)}). Original untouched.", Snackbar.LENGTH_LONG).show()
            }.onFailure { err ->
                Snackbar.make(binding.root, "Export failed: ${err.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btn_record_save_target.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "First pick a source audio file via SAF.", Snackbar.LENGTH_LONG).show()
            } else {
                val suggested = "exported_copy.mp3"
                createAudioLauncher.launch(suggested)
            }
        }

        binding.btn_record_import_existing.setOnClickListener { openSingleAudioLauncher.launch(arrayOf("audio/*")) }

        binding.btn_record_to_editor.setOnClickListener {
            startActivity(Intent(this, EditorActivity::class.java))
        }
    }}
