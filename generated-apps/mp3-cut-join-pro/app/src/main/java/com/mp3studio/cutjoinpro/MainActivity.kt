package com.mp3studio.cutjoinpro

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.mp3studio.cutjoinpro.databinding.ActivityAudioStudioBinding
import com.mp3studio.cutjoinpro.ui.RecordAdapter
import com.mp3studio.cutjoinpro.ui.UiRecord

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAudioStudioBinding

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* Permissions handled gracefully at runtime */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAudioStudioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.list_recent_exports.layoutManager = LinearLayoutManager(this)
        binding.list_recent_exports.adapter = adapter
        adapter.submitList(listOf(
            UiRecord(1L, "Podcast_Ep12_Trim.mp3 (42 MB)", "Saved locally · Ready"),
            UiRecord(2L, "Bhajan_Mix_Joined.mp3 (118 MB)", "Saved locally · Ready"),
            UiRecord(3L, "Lecture_Part1_Cut.mp3 (26 MB)", "Saved locally · Ready"),
            UiRecord(4L, "Wedding_DJ_Mashup.mp3 (84 MB)", "Saved locally · Ready"),
            UiRecord(5L, "Morning_Lofi_Loop.mp3 (15 MB)", "Saved locally · Ready"),
            UiRecord(6L, "Interview_Final_Edit.mp3 (63 MB)", "Saved locally · Ready")
        ))

        binding.input_search_studio.doOnTextChanged { text, _, _, _ ->
            adapter.filter(text?.toString().orEmpty())
        }

        binding.card_storage_status.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.card_local_picker_shortcut.setOnClickListener {
            startActivity(Intent(this, LocalFilePickerActivity::class.java))
        }

        binding.card_quick_pick_cut.setOnClickListener {
            startActivity(Intent(this, CutAudioActivity::class.java))
        }

        binding.card_quick_pick_join.setOnClickListener {
            startActivity(Intent(this, JoinAudioActivity::class.java))
        }

        binding.card_failed_logs_status.setOnClickListener {
            startActivity(Intent(this, ExportLogsActivity::class.java))
        }

        binding.fab_new_cut.setOnClickListener {
            startActivity(Intent(this, CutAudioActivity::class.java))
        }

        permissionLauncher.launch(arrayOf(
            "android.permission.READ_MEDIA_AUDIO",
            "android.permission.POST_NOTIFICATIONS"
        ))
    }
}
