package com.niceappfactory.buildloginspector

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.niceappfactory.buildloginspector.databinding.ActivityHistoryBinding
import com.niceappfactory.buildloginspector.ui.RecordAdapter
import com.niceappfactory.buildloginspector.ui.UiRecord

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private var adapter: RecordAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.listHistoryRuns.layoutManager = LinearLayoutManager(this)
        binding.listHistoryRuns.adapter = adapter

        adapter?.submitList(listOf(
            UiRecord(1L, "Build Log Inspector Entry 1", "Saved locally"),
            UiRecord(2L, "Build Log Inspector Entry 2", "Saved locally")
        ))

        binding.inputHistorySearch.doOnTextChanged { text, _, _, _ ->
            adapter?.filter(text?.toString().orEmpty())
        }

        binding.btnHistoryAddRun.setOnClickListener {
            startActivity(Intent(this, ImportActivity::class.java))
        }
    }}
