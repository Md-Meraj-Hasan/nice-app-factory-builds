package com.niceapp.expensemanagerpro

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.niceapp.expensemanagerpro.databinding.ActivityReportsBinding
import com.niceapp.expensemanagerpro.storage.SafStorageManager
import com.niceapp.expensemanagerpro.ui.RecordAdapter
import com.niceapp.expensemanagerpro.ui.UiRecord

class ReportsAnalyticsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportsBinding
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
        binding = ActivityReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.listCategoryAnalysis.layoutManager = LinearLayoutManager(this)
        binding.listCategoryAnalysis.adapter = adapter

        adapter?.submitList(listOf(
            UiRecord(1L, "Nice Expense Manager Pro Entry 1", "Saved locally"),
            UiRecord(2L, "Nice Expense Manager Pro Entry 2", "Saved locally")
        ))

        binding.tabsReportPeriod.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                val label = tab?.text?.toString().orEmpty()
                adapter?.filter(if (label.equals("All", true)) "" else label)
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })

        binding.btnExportCsv.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "First pick a source file via SAF.", Snackbar.LENGTH_LONG).show()
            } else {
                createGenericFileLauncher.launch("exported_copy")
            }
        }

        binding.btnExportPdf.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "First pick a source file via SAF.", Snackbar.LENGTH_LONG).show()
            } else {
                createGenericFileLauncher.launch("exported_copy")
            }
        }

        binding.btnShareReport.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Nice Expense Manager Pro — Offline-first Native Android personal finance and expense management app built in Kotlin with Material 3, Room local database, real-time balance and budget alerts, custom categories, daily/weekly/monthly/yearly analytics, strongly typed android.net.Uri SAF-based CSV/PDF exports and backup/restore, multi-currency (SAR, INR, USD), EN/HI localization, and Light/Dark themes.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share Nice Expense Manager Pro"))
        }
    }}
