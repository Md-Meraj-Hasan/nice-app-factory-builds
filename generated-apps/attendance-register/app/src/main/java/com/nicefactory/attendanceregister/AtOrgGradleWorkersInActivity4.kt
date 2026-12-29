package com.nicefactory.attendanceregister

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.attendanceregister.databinding.ActivityAtOrgGradleWorkersInBinding
import com.nicefactory.attendanceregister.ui.RecordAdapter
import com.nicefactory.attendanceregister.ui.UiRecord

class AtOrgGradleWorkersInActivity4 : AppCompatActivity() {

    private lateinit var binding: ActivityAtOrgGradleWorkersInBinding
    private var adapter: RecordAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAtOrgGradleWorkersInBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.listToolHistory3.layoutManager = LinearLayoutManager(this)
        binding.listToolHistory3.adapter = adapter

        adapter?.submitList(listOf(
            UiRecord(1L, "24s", "Saved locally"),
            UiRecord(2L, "at org.gradle.workers.internal.DefaultWorkerServer.execute(D", "Saved locally"),
            UiRecord(3L, "at org.gradle.workers.internal.NoIsolationWorkerFactory$1$1.", "Saved locally"),
            UiRecord(4L, "at org.gradle.internal.classloader.ClassLoaderUtils.executeI", "Saved locally"),
            UiRecord(5L, "at org.gradle.workers.internal.NoIsolationWorkerFactory$1.la", "Saved locally")
        ))

        binding.btnRunTool3.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("Save At Org.gradle.workers.in Entry")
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
