package com.nicefactory.attendanceregister

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.attendanceregister.databinding.ActivityAtOrgGradleCompositeBinding
import com.nicefactory.attendanceregister.ui.RecordAdapter
import com.nicefactory.attendanceregister.ui.UiRecord

class AtOrgGradleCompositeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAtOrgGradleCompositeBinding
    private var adapter: RecordAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAtOrgGradleCompositeBinding.inflate(layoutInflater)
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
            UiRecord(1L, "30s", "Saved locally"),
            UiRecord(2L, "at org.gradle.composite.internal.DefaultBuildController$Buil", "Saved locally"),
            UiRecord(3L, "at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRec", "Saved locally"),
            UiRecord(4L, "at org.gradle.internal.concurrent.AbstractManagedExecutor$1.", "Saved locally"),
            UiRecord(5L, "Caused by: org.jetbrains.kotlin.gradle.tasks.CompilationErro", "Saved locally")
        ))

        binding.btnRunTool2.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("Save At Org.gradle.composite. Entry")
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
