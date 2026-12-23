package com.nice.mp3editor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.nice.mp3editor.databinding.ActivityHomeBinding
import com.nice.mp3editor.permissions.PermissionHelper
import com.nice.mp3editor.storage.LocalHistoryStore
import com.nice.mp3editor.storage.SafStorageManager
import com.nice.mp3editor.storage.TempAttachmentManager
import com.nice.mp3editor.ui.RecordAdapter
import com.nice.mp3editor.ui.UiRecord

data class SelectedQueueItem(val uri: Uri, val name: String, val meta: String)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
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
            val info = SafStorageManager.readFileInfo(this, uri)
            val meta = "${info.mimeType} · ${SafStorageManager.formatFileSize(info.sizeBytes)}"
            if (selectedAudioQueue.none { it.uri == uri }) {
                selectedAudioQueue.add(SelectedQueueItem(uri, info.displayName, meta))
            }
            adapter?.addItem(info.displayName, meta, uri.toString())
            Snackbar.make(binding.root, "Loaded audio: ${info.displayName}", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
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
        binding.list_home_recent_projects.layoutManager = LinearLayoutManager(this)
        binding.list_home_recent_projects.adapter = adapter

        refreshExportHistory()

        binding.card_new_project.setOnClickListener {
            startActivity(Intent(this, ProjectsActivity::class.java))
        }

        binding.btn_home_import.setOnClickListener {
            startActivity(Intent(this, ImportActivity::class.java))
        }

        binding.btn_home_editor.setOnClickListener {
            startActivity(Intent(this, EditorActivity::class.java))
        }

        binding.btn_home_effects.setOnClickListener {
            startActivity(Intent(this, EffectsActivity::class.java))
        }

        binding.btn_home_record.setOnClickListener {
            startActivity(Intent(this, RecordingActivity::class.java))
        }

        binding.btn_home_convert.setOnClickListener {
            startActivity(Intent(this, ConverterActivity::class.java))
        }

        binding.btn_home_export.setOnClickListener {
            startActivity(Intent(this, ExportActivity::class.java))
        }

        binding.card_home_storage.setOnClickListener {
            startActivity(Intent(this, StorageActivity::class.java))
        }

        binding.fab_home_quick_import.setOnClickListener { openSingleAudioLauncher.launch(arrayOf("audio/*")) }

        val missing = PermissionHelper.missingPermissions(this, arrayOf(*PermissionHelper.audioReadPermissions(), *PermissionHelper.notificationPermissionOrEmpty()))
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing)
        }
    }
    private fun refreshExportHistory() {
        val rows = LocalHistoryStore.getAll(this).map { h ->
            UiRecord(h.id, h.title, h.operation, h.uriString)
        }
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
        var lastSelectedFolderUri: Uri? = null
        val selectedAudioQueue = mutableListOf<SelectedQueueItem>()
    }
}
