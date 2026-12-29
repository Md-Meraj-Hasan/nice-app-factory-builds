package com.niceappfactory.buildloginspector

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.niceappfactory.buildloginspector.databinding.ActivityInspectorBinding
import com.niceappfactory.buildloginspector.storage.SafStorageManager
import com.niceappfactory.buildloginspector.ui.RecordAdapter
import com.niceappfactory.buildloginspector.ui.UiRecord

class InspectorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInspectorBinding
    private var adapter: RecordAdapter? = null

    private val createGenericFileLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { targetUri ->
        val sourceUri = MainActivity.lastSelectedFileUri
        if (targetUri != null && sourceUri != null) {
            val result = SafStorageManager.copyUriSafely(this, sourceUri, targetUri)
            result.onSuccess { bytes ->
                Snackbar.make(binding.root, "Saved copy (${SafStorageManager.formatFileSize(bytes)}).", Snackbar.LENGTH_LONG).show()
            }.onFailure { err ->
                Snackbar.make(binding.root, "Save failed: ${err.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInspectorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.listInspectorMatches.layoutManager = LinearLayoutManager(this)
        binding.listInspectorMatches.adapter = adapter

        adapter?.submitList(listOf(
            UiRecord(1L, "Build Log Inspector Entry 1", "Saved locally"),
            UiRecord(2L, "Build Log Inspector Entry 2", "Saved locally")
        ))

        binding.inputInspectorSearch.doOnTextChanged { text, _, _, _ ->
            adapter?.filter(text?.toString().orEmpty())
        }

        binding.btnInspectorExportReport.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "First pick a source file via SAF.", Snackbar.LENGTH_LONG).show()
            } else {
                createGenericFileLauncher.launch("exported_copy")
            }
        }

        binding.btnInspectorShareSummary.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Build Log Inspector — Offline-first Kotlin Material 3 companion app to import, paste, search, filter, save, and export Gradle, Kotlin, and GitHub Actions build logs locally using Android Storage Access Framework and Room SQLite.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share Build Log Inspector"))
        }
    }}
