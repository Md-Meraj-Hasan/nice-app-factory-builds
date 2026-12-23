package com.nice.mp3editor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.nice.mp3editor.databinding.ActivityExportBinding
import com.nice.mp3editor.media.Mp3FrameProcessor
import com.nice.mp3editor.storage.LocalHistoryStore
import com.nice.mp3editor.storage.SafStorageManager
import java.util.concurrent.Executors

class ExportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExportBinding
    private val workerExecutor = Executors.newSingleThreadExecutor()

    private val openTreeLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            SafStorageManager.persistReadWritePermission(this, uri)
            MainActivity.lastSelectedFolderUri = uri
            Snackbar.make(binding.root, "Folder access saved across restarts.", Snackbar.LENGTH_SHORT).show()
        }
    }

    private val createCutMp3Launcher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("audio/mpeg")
    ) { targetUri ->
        val sourceUri = MainActivity.lastSelectedFileUri
        if (targetUri == null || sourceUri == null) return@registerForActivityResult
        val startMs = 0L
        val endMs = 0L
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
                    Snackbar.make(
                        binding.root,
                        "Verified cut: ${outInfo.displayName} (${SafStorageManager.formatFileSize(trimmed.bytesWritten)})",
                        Snackbar.LENGTH_LONG
                    ).show()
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
                    Snackbar.make(
                        binding.root,
                        "Verified join: ${merged.filesMerged} files (${SafStorageManager.formatFileSize(merged.bytesWritten)})",
                        Snackbar.LENGTH_LONG
                    ).show()
                }.onFailure { err ->
                    Snackbar.make(binding.root, "Join failed: ${err.message}", Snackbar.LENGTH_LONG).show()
                }
            }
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
        binding = ActivityExportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btn_export_pick_destination.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "First pick a source audio file via SAF.", Snackbar.LENGTH_LONG).show()
            } else {
                val suggested = "exported_copy.mp3"
                createAudioLauncher.launch(suggested)
            }
        }

        binding.btn_export_pick_folder.setOnClickListener { openTreeLauncher.launch(null) }

        binding.btn_export_mp3_cut.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "Pick an MP3 file first before cutting.", Snackbar.LENGTH_LONG).show()
            } else {
                val suggested = "cut_output.mp3"
                createCutMp3Launcher.launch(suggested)
            }
        }

        binding.btn_export_mp3_join.setOnClickListener {
            if (MainActivity.selectedAudioQueue.size < 2) {
                Snackbar.make(binding.root, "Add at least 2 MP3 files to join.", Snackbar.LENGTH_LONG).show()
            } else {
                createJoinMp3Launcher.launch("joined_output.mp3")
            }
        }

        binding.btn_export_share.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "NICE MP3 EDITOR — Offline-first professional Android MP3 and audio editor built with Kotlin, Material 3, Media3, Room, MediaStore, and Storage Access Framework (SAF). Preserves original audio files while providing real streaming MP3 frame-sync Cut and Join, range preview, project tracking, SAF workspace setup, recording and converter hubs, and honest codec capability reporting.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share NICE MP3 EDITOR"))
        }
    }
    override fun onDestroy() {
        workerExecutor.shutdownNow()
        super.onDestroy()
    }
}
