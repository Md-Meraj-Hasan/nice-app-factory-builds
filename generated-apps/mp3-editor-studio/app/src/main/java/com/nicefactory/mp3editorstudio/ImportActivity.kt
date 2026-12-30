package com.nicefactory.mp3editorstudio

import android.net.Uri
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.mp3editorstudio.databinding.ActivityImportBinding
import com.nicefactory.mp3editorstudio.media.AudioPlaybackHelper
import com.nicefactory.mp3editorstudio.media.MediaStoreAudioScanner
import com.nicefactory.mp3editorstudio.permissions.PermissionHelper
import com.nicefactory.mp3editorstudio.storage.SafStorageManager
import com.nicefactory.mp3editorstudio.ui.RecordAdapter
import com.nicefactory.mp3editorstudio.ui.UiRecord
import java.util.concurrent.Executors

class ImportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImportBinding
    private var adapter: RecordAdapter? = null
    private var selectedUri: Uri? = null
    private var audioHelper: AudioPlaybackHelper? = null
    private val workerExecutor = Executors.newSingleThreadExecutor()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val denied = results.values.any { !it }
        if (denied) {
            Snackbar.make(binding.root, "Permission denied. You can still pick audio via SAF.", Snackbar.LENGTH_LONG).show()
        } else {
            loadDeviceAudioFiles()
        }
    }

    private val openSingleAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            SafStorageManager.persistReadPermission(this, uri)
            MainActivity.lastSelectedFileUri = uri
            MainActivity.lastOriginalAudioUri = uri
            selectedUri = uri
            val info = SafStorageManager.readFileInfo(this, uri)
            val meta = "${info.mimeType} · ${SafStorageManager.formatFileSize(info.sizeBytes)}"
            if (MainActivity.selectedAudioQueue.none { it.uri == uri }) {
                MainActivity.selectedAudioQueue.add(SelectedQueueItem(uri, info.displayName, meta))
            }
            adapter?.addItem(info.displayName, meta, uri.toString())
            Snackbar.make(binding.root, "Loaded audio: ${info.displayName}", Snackbar.LENGTH_SHORT).show()
        }
    }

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
            selectedUri = uris.last()
            Snackbar.make(binding.root, "Added ${uris.size} audio file(s). Last file selected.", Snackbar.LENGTH_SHORT).show()
        }
    }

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        audioHelper = AudioPlaybackHelper(this)
        selectedUri = MainActivity.lastSelectedFileUri

        adapter = RecordAdapter(
            onClick = { item ->
                if (item.uriString.isNotEmpty()) {
                    val uri = Uri.parse(item.uriString)
                    MainActivity.lastSelectedFileUri = uri
                    MainActivity.lastOriginalAudioUri = uri
                    selectedUri = uri
                    if (MainActivity.selectedAudioQueue.none { it.uri == uri }) {
                        MainActivity.selectedAudioQueue.add(SelectedQueueItem(uri, item.title, item.subtitle))
                    }
                    Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
                } else {
                    Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
                }
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.importedFilesList.layoutManager = LinearLayoutManager(this)
        binding.importedFilesList.adapter = adapter

        loadDeviceAudioFiles()

        binding.searchAudioInput.doOnTextChanged { text, _, _, _ ->
            adapter?.filter(text?.toString().orEmpty())
        }

        binding.btnPlaySelectedAudio.setOnClickListener {
            val uri = selectedUri ?: MainActivity.lastSelectedFileUri
            if (uri == null) {
                Snackbar.make(binding.root, "Select an audio file first.", Snackbar.LENGTH_LONG).show()
            } else {
                MainActivity.lastSelectedFileUri = uri
                audioHelper?.playUri(uri)
                Snackbar.make(binding.root, "Playing selected audio.", Snackbar.LENGTH_SHORT).show()
            }
        }

        binding.btnEditSelectedAudio.setOnClickListener {
            val uri = selectedUri ?: MainActivity.lastSelectedFileUri
            if (uri == null) {
                Snackbar.make(binding.root, "Select an audio file first.", Snackbar.LENGTH_LONG).show()
            } else {
                MainActivity.lastSelectedFileUri = uri
                startActivity(Intent(this, EditorActivity::class.java))
            }
        }

        binding.btnPickSingleAudio.setOnClickListener { openSingleAudioLauncher.launch(arrayOf("audio/*")) }

        binding.btnPickMultipleAudio.setOnClickListener { openMultipleAudioLauncher.launch(arrayOf("audio/*")) }

        binding.btnScanDeviceAudio.setOnClickListener { loadDeviceAudioFiles() }

        binding.btnPickAudioFolder.setOnClickListener { openTreeLauncher.launch(null) }

        val missing = PermissionHelper.missingPermissions(this, arrayOf(*PermissionHelper.audioReadPermissions(), *PermissionHelper.notificationPermissionOrEmpty()))
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing)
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
    override fun onDestroy() {
        audioHelper?.release()
        audioHelper = null
        workerExecutor.shutdownNow()
        super.onDestroy()
    }
}
