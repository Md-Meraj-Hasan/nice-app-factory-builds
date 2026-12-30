package com.nicefactory.mp3editorstudio

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.mp3editorstudio.databinding.ActivityRealMediastoreAudioScBinding
import com.nicefactory.mp3editorstudio.media.AudioPlaybackHelper
import com.nicefactory.mp3editorstudio.media.MediaStoreAudioScanner
import com.nicefactory.mp3editorstudio.storage.LocalHistoryStore
import com.nicefactory.mp3editorstudio.storage.SafStorageManager
import com.nicefactory.mp3editorstudio.ui.RecordAdapter
import com.nicefactory.mp3editorstudio.ui.UiRecord
import java.util.concurrent.Executors

class RealMediaStoreAudioScActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRealMediastoreAudioScBinding
    private var adapter: RecordAdapter? = null
    private val workerExecutor = Executors.newSingleThreadExecutor()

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
        binding = ActivityRealMediastoreAudioScBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.listToolHistory1.layoutManager = LinearLayoutManager(this)
        binding.listToolHistory1.adapter = adapter

        refreshJoinQueue()

        binding.toolSummaryCard1.setOnClickListener { loadDeviceAudioFiles() }

        binding.btnRunTool1.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "First pick a source audio file via SAF.", Snackbar.LENGTH_LONG).show()
            } else {
                val suggested = "exported_copy.mp3"
                createAudioLauncher.launch(suggested)
            }
        }
    }
    private fun loadDeviceAudioFiles() {
        workerExecutor.execute {
            val files = MediaStoreAudioScanner.scanAudioFiles(this)
            val rows = files.map { f ->
                UiRecord(
                    id = f.id,
                    title = f.displayName,
                    subtitle = "${AudioPlaybackHelper.formatDurationMs(f.durationMs)} · ${SafStorageManager.formatFileSize(f.sizeBytes)} · ${f.folderLabel}",
                    uriString = f.uri.toString()
                )
            }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                adapter?.submitList(rows)
                if (rows.isEmpty()) {
                    Snackbar.make(binding.root, "No audio files returned. Grant audio permission or use SAF picker.", Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun refreshJoinQueue() {
        val rows = MainActivity.selectedAudioQueue.mapIndexed { idx, item ->
            UiRecord(idx.toLong() + 1L, item.name, item.meta, item.uri.toString())
        }
        adapter?.submitList(rows)
    }
    override fun onResume() {
        super.onResume()
        refreshJoinQueue()
    }

    override fun onDestroy() {
        workerExecutor.shutdownNow()
        super.onDestroy()
    }
}
