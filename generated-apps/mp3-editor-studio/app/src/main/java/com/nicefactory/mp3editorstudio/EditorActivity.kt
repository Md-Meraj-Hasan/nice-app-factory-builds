package com.nicefactory.mp3editorstudio

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.mp3editorstudio.databinding.ActivityEditorBinding
import com.nicefactory.mp3editorstudio.media.AudioPlaybackHelper
import com.nicefactory.mp3editorstudio.media.Mp3FrameProcessor
import com.nicefactory.mp3editorstudio.storage.LocalHistoryStore
import com.nicefactory.mp3editorstudio.storage.SafStorageManager
import com.nicefactory.mp3editorstudio.ui.RecordAdapter
import com.nicefactory.mp3editorstudio.ui.UiRecord
import java.util.concurrent.Executors

class EditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditorBinding
    private var adapter: RecordAdapter? = null
    private var audioHelper: AudioPlaybackHelper? = null
    private val workerExecutor = Executors.newSingleThreadExecutor()

    private val openMultipleAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            SafStorageManager.persistReadPermission(this, uri)
            MainActivity.lastSelectedFileUri = uri
            val info = SafStorageManager.readFileInfo(this, uri)
            val meta = SafStorageManager.formatFileSize(info.sizeBytes)
            if (MainActivity.selectedAudioQueue.none { it.uri == uri }) {
                MainActivity.selectedAudioQueue.add(SelectedQueueItem(uri, info.displayName, meta))
            }
            adapter?.addItem(info.displayName, meta, uri.toString())
        }
        if (uris.isNotEmpty()) {
            Snackbar.make(binding.root, "Added ${uris.size} audio file(s) to queue.", Snackbar.LENGTH_SHORT).show()
        }
    }

    private val createCutMp3Launcher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("audio/mpeg")
    ) { targetUri ->
        val sourceUri = MainActivity.lastSelectedFileUri
        if (targetUri == null || sourceUri == null) return@registerForActivityResult
        val startMs = AudioPlaybackHelper.parseTimeMs(binding.inputStartMs.text?.toString().orEmpty()) ?: 0L
        val endMs = AudioPlaybackHelper.parseTimeMs(binding.inputEndMs.text?.toString().orEmpty()) ?: 0L
        if (endMs > 0L && !AudioPlaybackHelper.isValidRange(startMs, endMs)) {
            Snackbar.make(binding.root, "End time must be greater than start time.", Snackbar.LENGTH_SHORT).show()
            return@registerForActivityResult
        }
        Snackbar.make(binding.root, "Cutting MP3 frames in background...", Snackbar.LENGTH_SHORT).show()
        workerExecutor.execute {
            val result = Mp3FrameProcessor.trimMp3Uri(this, sourceUri, targetUri, startMs, endMs)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                result.onSuccess { trimmed ->
                    val outInfo = SafStorageManager.readFileInfo(this, targetUri)
                    if (outInfo.sizeBytes <= 0L) {
                        Snackbar.make(binding.root, "Cut verification failed: exported file is empty.", Snackbar.LENGTH_LONG).show()
                        return@onSuccess
                    }
                    MainActivity.lastSelectedFileUri = targetUri
                    LocalHistoryStore.record(
                        this,
                        outInfo.displayName,
                        "Cut · ${trimmed.framesWritten} frames · ${SafStorageManager.formatFileSize(trimmed.bytesWritten)}",
                        targetUri.toString(),
                        trimmed.bytesWritten
                    )
                    adapter?.addItem(outInfo.displayName, "Cut · ${SafStorageManager.formatFileSize(trimmed.bytesWritten)}", targetUri.toString())
                    Snackbar.make(
                        binding.root,
                        "Verified cut: ${outInfo.displayName} (${SafStorageManager.formatFileSize(trimmed.bytesWritten)})",
                        Snackbar.LENGTH_LONG
                    ).setAction("Play") { audioHelper?.playUri(targetUri) }.show()
                }.onFailure { err ->
                    Snackbar.make(binding.root, "Cut failed: ${err.message}", Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private val createJoinMp3Launcher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("audio/mpeg")
    ) { targetUri ->
        if (targetUri == null) return@registerForActivityResult
        val sources = MainActivity.selectedAudioQueue.map { it.uri }
        if (sources.size < 2) {
            Snackbar.make(binding.root, "Add at least 2 MP3 files to join.", Snackbar.LENGTH_SHORT).show()
            return@registerForActivityResult
        }
        Snackbar.make(binding.root, "Joining ${sources.size} MP3 files in background...", Snackbar.LENGTH_SHORT).show()
        workerExecutor.execute {
            val result = Mp3FrameProcessor.joinMp3Uris(this, sources, targetUri)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                result.onSuccess { merged ->
                    val outInfo = SafStorageManager.readFileInfo(this, targetUri)
                    if (outInfo.sizeBytes <= 0L) {
                        Snackbar.make(binding.root, "Join verification failed: exported file is empty.", Snackbar.LENGTH_LONG).show()
                        return@onSuccess
                    }
                    MainActivity.lastSelectedFileUri = targetUri
                    LocalHistoryStore.record(
                        this,
                        outInfo.displayName,
                        "Joined ${merged.filesMerged} files · ${SafStorageManager.formatFileSize(merged.bytesWritten)}",
                        targetUri.toString(),
                        merged.bytesWritten
                    )
                    adapter?.addItem(outInfo.displayName, "Joined · ${SafStorageManager.formatFileSize(merged.bytesWritten)}", targetUri.toString())
                    Snackbar.make(
                        binding.root,
                        "Verified join: ${merged.filesMerged} files (${SafStorageManager.formatFileSize(merged.bytesWritten)})",
                        Snackbar.LENGTH_LONG
                    ).setAction("Play") { audioHelper?.playUri(targetUri) }.show()
                }.onFailure { err ->
                    Snackbar.make(binding.root, "Join failed: ${err.message}", Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.editClipsQueue.layoutManager = LinearLayoutManager(this)
        binding.editClipsQueue.adapter = adapter

        refreshJoinQueue()

        audioHelper = AudioPlaybackHelper(this)

        binding.btnPreviewSelected.setOnClickListener {
            val uri = MainActivity.lastSelectedFileUri
            if (uri == null) {
                Snackbar.make(binding.root, "Select an audio file first.", Snackbar.LENGTH_LONG).show()
            } else {
                val startMs = AudioPlaybackHelper.parseTimeMs(binding.inputStartMs.text?.toString().orEmpty()) ?: 0L
                val endMs = AudioPlaybackHelper.parseTimeMs(binding.inputEndMs.text?.toString().orEmpty()) ?: 0L
                if (endMs > 0L && !AudioPlaybackHelper.isValidRange(startMs, endMs)) {
                    Snackbar.make(binding.root, "End time must be greater than start time.", Snackbar.LENGTH_SHORT).show()
                } else {
                    audioHelper?.previewRange(uri, startMs, endMs)
                    Snackbar.make(binding.root, "Previewing from ${AudioPlaybackHelper.formatDurationMs(startMs)}", Snackbar.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnExportCutMp3.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "Pick an MP3 file first before cutting.", Snackbar.LENGTH_LONG).show()
            } else {
                val suggested = "cut_output.mp3"
                createCutMp3Launcher.launch(suggested)
            }
        }

        binding.btnAddJoinFiles.setOnClickListener { openMultipleAudioLauncher.launch(arrayOf("audio/*")) }

        binding.btnExportJoinedMp3.setOnClickListener {
            if (MainActivity.selectedAudioQueue.size < 2) {
                Snackbar.make(binding.root, "Add at least 2 MP3 files to join.", Snackbar.LENGTH_LONG).show()
            } else {
                createJoinMp3Launcher.launch("joined_output.mp3")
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
        audioHelper?.release()
        audioHelper = null
        workerExecutor.shutdownNow()
        super.onDestroy()
    }
}
