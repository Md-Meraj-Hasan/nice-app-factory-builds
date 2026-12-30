package com.nicefactory.iskaguiandeditorme

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.iskaguiandeditorme.databinding.ActivityJoinKeLiyeOptionAddBinding
import com.nicefactory.iskaguiandeditorme.ui.RecordAdapter
import com.nicefactory.iskaguiandeditorme.ui.UiRecord

class JoinKeLiyeOptionAddActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJoinKeLiyeOptionAddBinding
    private var adapter: RecordAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJoinKeLiyeOptionAddBinding.inflate(layoutInflater)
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
            UiRecord(1L, "iska  gui", "Saved locally"),
            UiRecord(2L, "editor me line add kijiye taaki mo3 cut karne me asani ho", "Saved locally"),
            UiRecord(3L, "join ke liye option add kijige", "Saved locally")
        ))

        binding.btnRunTool3.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("Save Join Ke Liye Option Add Entry")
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
