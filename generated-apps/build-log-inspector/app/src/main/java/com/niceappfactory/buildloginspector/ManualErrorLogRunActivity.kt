package com.niceappfactory.buildloginspector

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.niceappfactory.buildloginspector.databinding.ActivityManualErrorLogRunBinding
import com.niceappfactory.buildloginspector.ui.RecordAdapter
import com.niceappfactory.buildloginspector.ui.UiRecord

class ManualErrorLogRunActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManualErrorLogRunBinding
    private var adapter: RecordAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManualErrorLogRunBinding.inflate(layoutInflater)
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

        adapter?.submitList(listOf(
            UiRecord(1L, "SAF Log File Importer (.log and .txt)", "Saved locally"),
            UiRecord(2L, "Manual Error Log & Run URL Entry Form", "Saved locally"),
            UiRecord(3L, "Offline Error and Warning Diagnostic Parser", "Saved locally"),
            UiRecord(4L, "Severity Chip Filter (All, Error, Warning, Exception)", "Saved locally"),
            UiRecord(5L, "Live Keyword Search Across Parsed Log Lines", "Saved locally")
        ))

        binding.btnRunTool2.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("Save Manual Error Log & Run Entry")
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
    }}
