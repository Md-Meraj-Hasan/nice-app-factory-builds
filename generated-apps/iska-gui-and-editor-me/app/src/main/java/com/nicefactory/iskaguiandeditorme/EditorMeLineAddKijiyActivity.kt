package com.nicefactory.iskaguiandeditorme

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.iskaguiandeditorme.databinding.ActivityEditorMeLineAddKijiyBinding
import com.nicefactory.iskaguiandeditorme.ui.RecordAdapter
import com.nicefactory.iskaguiandeditorme.ui.UiRecord

class EditorMeLineAddKijiyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditorMeLineAddKijiyBinding
    private var adapter: RecordAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditorMeLineAddKijiyBinding.inflate(layoutInflater)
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
            UiRecord(1L, "iska  gui", "Saved locally"),
            UiRecord(2L, "editor me line add kijiye taaki mo3 cut karne me asani ho", "Saved locally"),
            UiRecord(3L, "join ke liye option add kijige", "Saved locally")
        ))

        binding.btnRunTool2.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("Save Editor Me Line Add Kijiy Entry")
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
