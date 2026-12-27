package com.nicefactory.mp3editorstudio

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.mp3editorstudio.databinding.ActivityInternalSdCardSafBinding
import com.nicefactory.mp3editorstudio.storage.SafStorageManager
import com.nicefactory.mp3editorstudio.ui.RecordAdapter
import com.nicefactory.mp3editorstudio.ui.UiRecord

class InternalSDCardSAFActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInternalSdCardSafBinding
    private var adapter: RecordAdapter? = null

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
        binding = ActivityInternalSdCardSafBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.listToolHistory2.layoutManager = LinearLayoutManager(this)
        binding.listToolHistory2.adapter = adapter

        refreshJoinQueue()

        binding.toolSummaryCard2.setOnClickListener { openMultipleAudioLauncher.launch(arrayOf("audio/*")) }

        binding.btnRunTool2.setOnClickListener { openTreeLauncher.launch(null) }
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
}
