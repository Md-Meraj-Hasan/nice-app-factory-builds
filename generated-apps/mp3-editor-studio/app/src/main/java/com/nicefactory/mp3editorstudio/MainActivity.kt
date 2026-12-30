package com.nicefactory.mp3editorstudio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.mp3editorstudio.databinding.ActivityMainBinding
import com.nicefactory.mp3editorstudio.media.AudioPlaybackHelper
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
    private var audioHelper: AudioPlaybackHelper? = null
    private var activeTempSessionId: String? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val denied = results.values.any { !it }
        if (denied) {
            Snackbar.make(binding.root, "Permission denied. You can still pick audio via SAF.", Snackbar.LENGTH_LONG).show()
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
        binding.recentRecordsList.layoutManager = LinearLayoutManager(this)
        binding.recentRecordsList.adapter = adapter

        refreshExportHistory()

        binding.searchToolsInput.doOnTextChanged { text, _, _, _ ->
            adapter?.filter(text?.toString().orEmpty())
        }

        audioHelper = AudioPlaybackHelper(this)

        binding.toolCard1.setOnClickListener {
            startActivity(Intent(this, RealMediaStoreAudioScActivity::class.java))
        }

        binding.toolCard2.setOnClickListener {
            startActivity(Intent(this, InternalSDCardSAFActivity::class.java))
        }

        binding.toolCard3.setOnClickListener {
            startActivity(Intent(this, InteractivePCMWaveformActivity::class.java))
        }

        binding.toolCard4.setOnClickListener {
            val uri = lastSelectedFileUri
            if (uri == null) {
                Snackbar.make(binding.root, "Select an audio file first.", Snackbar.LENGTH_LONG).show()
            } else {
                audioHelper?.playUri(uri)
                
                
            }
        }

        binding.toolCard5.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("Original vs Cut/Join Comparison Switcher")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val title = input.text?.toString()?.trim().orEmpty()
                    if (title.isNotEmpty()) {
                        adapter?.addItem(title, "Added locally")
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.navSettingsCard.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.fabPrimaryAction.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("Add Entry")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val title = input.text?.toString()?.trim().orEmpty()
                    if (title.isNotEmpty()) {
                        adapter?.addItem(title, "Added locally")
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        val missing = PermissionHelper.missingPermissions(this, arrayOf(*PermissionHelper.audioReadPermissions(), *PermissionHelper.notificationPermissionOrEmpty(), "android.permission.CAMERA", "android.permission.BLUETOOTH_CONNECT", "android.permission.BLUETOOTH_SCAN", "android.permission.USE_BIOMETRIC"))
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
        audioHelper?.release()
        audioHelper = null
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
