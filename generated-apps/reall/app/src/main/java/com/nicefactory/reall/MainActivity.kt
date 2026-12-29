package com.nicefactory.reall

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.reall.databinding.ActivityMainBinding
import com.nicefactory.reall.storage.TempAttachmentManager
import com.nicefactory.reall.ui.RecordAdapter
import com.nicefactory.reall.ui.UiRecord

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var adapter: RecordAdapter? = null
    private var activeTempSessionId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        TempAttachmentManager.sweepExpiredSessions(this)
        activeTempSessionId = TempAttachmentManager.createSessionId("app")

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.recentRecordsList.layoutManager = LinearLayoutManager(this)
        binding.recentRecordsList.adapter = adapter

        adapter?.submitList(listOf(
            UiRecord(1L, "reall apk banao", "Saved locally")
        ))

        binding.searchToolsInput.doOnTextChanged { text, _, _, _ ->
            adapter?.filter(text?.toString().orEmpty())
        }

        binding.toolCard1.setOnClickListener {
            startActivity(Intent(this, ReallApkBanaoActivity::class.java))
        }

        binding.navSettingsCard.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.fabPrimaryAction.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("Add Entry")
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
    }
    override fun onDestroy() {
        activeTempSessionId?.let { TempAttachmentManager.markSessionForCleanup(this, it) }
        super.onDestroy()
    }
}
