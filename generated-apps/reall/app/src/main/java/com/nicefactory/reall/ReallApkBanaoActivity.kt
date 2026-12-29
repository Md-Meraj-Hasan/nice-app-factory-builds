package com.nicefactory.reall

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.reall.databinding.ActivityReallApkBanaoBinding
import com.nicefactory.reall.ui.RecordAdapter
import com.nicefactory.reall.ui.UiRecord

class ReallApkBanaoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReallApkBanaoBinding
    private var adapter: RecordAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReallApkBanaoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.listToolHistory1.layoutManager = LinearLayoutManager(this)
        binding.listToolHistory1.adapter = adapter

        adapter?.submitList(listOf(
            UiRecord(1L, "reall apk banao", "Saved locally")
        ))

        binding.btnRunTool1.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("Save Reall Apk Banao Entry")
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
