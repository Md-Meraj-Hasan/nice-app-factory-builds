package com.nice.mp3editor

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.nice.mp3editor.databinding.ActivityConvertBinding
import com.nice.mp3editor.storage.SafStorageManager

class ConverterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConvertBinding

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

    private val createGenericFileLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { targetUri ->
        val sourceUri = MainActivity.lastSelectedFileUri
        if (targetUri != null && sourceUri != null) {
            val result = SafStorageManager.copyUriSafely(this, sourceUri, targetUri)
            result.onSuccess { bytes ->
                Snackbar.make(binding.root, "Saved copy (${SafStorageManager.formatFileSize(bytes)}).", Snackbar.LENGTH_LONG).show()
            }.onFailure { err ->
                Snackbar.make(binding.root, "Save failed: ${err.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConvertBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btn_convert_pick_input.setOnClickListener { openSingleAudioLauncher.launch(arrayOf("audio/*")) }

        binding.btn_convert_pick_output.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "First pick a source file via SAF.", Snackbar.LENGTH_LONG).show()
            } else {
                createGenericFileLauncher.launch("exported_copy")
            }
        }
    }}
