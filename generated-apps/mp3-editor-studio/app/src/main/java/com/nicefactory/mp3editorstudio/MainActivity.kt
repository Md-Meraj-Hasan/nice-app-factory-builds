package com.nicefactory.mp3editorstudio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.mp3editorstudio.databinding.ActivityMainBinding
import com.nicefactory.mp3editorstudio.permissions.PermissionHelper
import com.nicefactory.mp3editorstudio.storage.LocalHistoryStore
import com.nicefactory.mp3editorstudio.storage.SafStorageManager
import com.nicefactory.mp3editorstudio.storage.TempAttachmentManager
import com.nicefactory.mp3editorstudio.ui.RecordAdapter
import com.nicefactory.mp3editorstudio.ui.UiRecord

data class SelectedQueueItem(val uri: Uri, val name: String, val meta: String)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var adapter: RecordAdapter? = null
    private var activeTempSessionId: String? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val denied = results.values.any { !it }
        if (denied) {
            Snackbar.make(binding.root, "Permission denied. You can still pick audio via SAF.", Snackbar.LENGTH_LONG).show()
        }
    }

    private val openSingleAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            SafStorageManager.persistReadPermission(this, uri)
            lastSelectedFileUri = uri
            lastOriginalAudioUri = uri
            val info = SafStorageManager.readFileInfo(this, uri)
            val meta = "${info.mimeType} · ${SafStorageManager.formatFileSize(info.sizeBytes)}"
            if (selectedAudioQueue.none { it.uri == uri }) {
                selectedAudioQueue.add(SelectedQueueItem(uri, info.displayName, meta))
            }
            adapter?.addItem(info.displayName, meta, uri.toString())
            Snackbar.make(binding.root, "Loaded audio: ${info.displayName}", Snackbar.LENGTH_LONG)
                .setAction("Edit") { startActivity(Intent(this, EditorActivity::class.java)) }
                .show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        TempAttachmentManager.sweepExpiredSessions(this)
        activeTempSessionId = TempAttachmentManager.createSessionId("app")

        adapter = RecordAdapter(
            onClick = { item ->
                if (item.uriString.isNotEmpty()) {
                    val uri = Uri.parse(item.uriString)
                    lastSelectedFileUri = uri
                    Snackbar.make(binding.root, "Selected export: ${item.title}", Snackbar.LENGTH_SHORT).show()
                } else {
                    Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
                }
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.recentProjectsList.layoutManager = LinearLayoutManager(this)
        binding.recentProjectsList.adapter = adapter

        refreshExportHistory()

        binding.btnNewProject.setOnClickListener { openSingleAudioLauncher.launch(arrayOf("audio/*")) }

        binding.navEditorCard.setOnClickListener {
            startActivity(Intent(this, EditorActivity::class.java))
        }

        binding.navPreviewCard.setOnClickListener {
            startActivity(Intent(this, PreviewActivity::class.java))
        }

        binding.navImportCard.setOnClickListener {
            startActivity(Intent(this, ImportActivity::class.java))
        }

        binding.navEffectsCard.setOnClickListener {
            startActivity(Intent(this, EffectsActivity::class.java))
        }

        binding.navExportCard.setOnClickListener {
            startActivity(Intent(this, ExportActivity::class.java))
        }

        binding.navSettingsCard.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        val missing = PermissionHelper.missingPermissions(this, arrayOf(*PermissionHelper.audioReadPermissions(), *PermissionHelper.notificationPermissionOrEmpty()))
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing)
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

    override fun onDestroy() {
        activeTempSessionId?.let { TempAttachmentManager.markSessionForCleanup(this, it) }
        super.onDestroy()
    }

    companion object {
        var lastSelectedFileUri: Uri? = null
        var lastOriginalAudioUri: Uri? = null
        var lastExportedAudioUri: Uri? = null
        var lastSelectedFolderUri: Uri? = null
        val selectedAudioQueue = mutableListOf<SelectedQueueItem>()
    }
}
