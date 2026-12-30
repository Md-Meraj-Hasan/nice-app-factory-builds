package com.nicefactory.mp3editorstudio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.mp3editorstudio.databinding.ActivityExportBinding
import com.nicefactory.mp3editorstudio.storage.LocalHistoryStore
import com.nicefactory.mp3editorstudio.storage.SafStorageManager
import com.nicefactory.mp3editorstudio.ui.RecordAdapter
import com.nicefactory.mp3editorstudio.ui.UiRecord

class ExportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExportBinding
    private var adapter: RecordAdapter? = null

    private val openTreeLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            SafStorageManager.persistReadWritePermission(this, uri)
            MainActivity.lastSelectedFolderUri = uri
            adapter?.addItem("SAF Folder Granted", uri.toString(), uri.toString())
            Snackbar.make(binding.root, "Folder access saved across restarts.", Snackbar.LENGTH_SHORT).show()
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
                adapter?.addItem(outInfo.displayName, SafStorageManager.formatFileSize(bytes), targetUri.toString())
                Snackbar.make(binding.root, "Saved copy safely (${SafStorageManager.formatFileSize(bytes)}). Original untouched.", Snackbar.LENGTH_LONG).show()
            }.onFailure { err ->
                Snackbar.make(binding.root, "Export failed: ${err.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                if (item.uriString.isNotEmpty()) {
                    val uri = Uri.parse(item.uriString)
                    MainActivity.lastSelectedFileUri = uri
                    Snackbar.make(binding.root, "Selected export: ${item.title}", Snackbar.LENGTH_SHORT).show()
                } else {
                    Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
                }
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.exportedHistoryList.layoutManager = LinearLayoutManager(this)
        binding.exportedHistoryList.adapter = adapter

        refreshExportHistory()

        binding.btnChooseExportFolder.setOnClickListener { openTreeLauncher.launch(null) }

        binding.btnExportAudio.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "First pick a source audio file via SAF.", Snackbar.LENGTH_LONG).show()
            } else {
                val suggested = binding.inputOutputName.text?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: "exported_copy.mp3"
                createAudioLauncher.launch(suggested)
            }
        }

        binding.btnShareAudio.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "MP3 Editor Studio — Section-wise Android Audio Editor with real MediaStore audio scanning, Media3 playback & range preview, pure-Kotlin streaming MP3 frame-sync Cut & Join, SAF safe export, and persistent export history.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share MP3 Editor Studio"))
        }
    }
    private fun refreshExportHistory() {
        val rows = LocalHistoryStore.getAll(this)
            .filter { !it.operation.startsWith("Effect") }
            .map { h -> UiRecord(h.id, h.title, h.operation, h.uriString) }
        adapter?.submitList(rows)
    }
    override fun onResume() {
        super.onResume()
        refreshExportHistory()
    }
}
