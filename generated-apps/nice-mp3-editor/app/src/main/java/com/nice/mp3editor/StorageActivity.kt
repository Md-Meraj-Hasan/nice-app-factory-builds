package com.nice.mp3editor

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.nice.mp3editor.databinding.ActivityStorageBinding
import com.nice.mp3editor.storage.SafStorageManager
import com.nice.mp3editor.ui.RecordAdapter
import com.nice.mp3editor.ui.UiRecord

class StorageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStorageBinding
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStorageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.list_storage_folders.layoutManager = LinearLayoutManager(this)
        binding.list_storage_folders.adapter = adapter

        refreshJoinQueue()

        binding.btn_storage_workspace.setOnClickListener { openTreeLauncher.launch(null) }

        binding.btn_storage_export_dir.setOnClickListener { openTreeLauncher.launch(null) }

        binding.btn_storage_backup_dir.setOnClickListener { openTreeLauncher.launch(null) }

        binding.btn_storage_save_ref.setOnClickListener { openTreeLauncher.launch(null) }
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
