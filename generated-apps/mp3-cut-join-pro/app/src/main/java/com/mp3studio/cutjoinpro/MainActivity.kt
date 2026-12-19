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
        binding.listRecentExports.layoutManager = LinearLayoutManager(this)
        binding.listRecentExports.adapter = adapter
        adapter.submitList(listOf(
            UiRecord(1L, "Podcast_Ep12_Trim.mp3 (42 MB)", "Saved locally · Ready"),
            UiRecord(2L, "Bhajan_Mix_Joined.mp3 (118 MB)", "Saved locally · Ready"),
            UiRecord(3L, "Lecture_Part1_Cut.mp3 (26 MB)", "Saved locally · Ready"),
            UiRecord(4L, "Wedding_DJ_Mashup.mp3 (84 MB)", "Saved locally · Ready"),
            UiRecord(5L, "Morning_Lofi_Loop.mp3 (15 MB)", "Saved locally · Ready"),
            UiRecord(6L, "Interview_Final_Edit.mp3 (63 MB)", "Saved locally · Ready")
        ))

        binding.inputSearchStudio.doOnTextChanged { text, _, _, _ ->
            adapter.filter(text?.toString().orEmpty())
        }

        binding.cardStorageStatus.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.cardLocalPickerShortcut.setOnClickListener {
            startActivity(Intent(this, LocalFilePickerActivity::class.java))
        }

        binding.cardQuickPickCut.setOnClickListener {
            startActivity(Intent(this, CutAudioActivity::class.java))
        }

        binding.cardQuickPickJoin.setOnClickListener {
            startActivity(Intent(this, JoinAudioActivity::class.java))
        }

        binding.cardFailedLogsStatus.setOnClickListener {
            startActivity(Intent(this, ExportLogsActivity::class.java))
        }

        binding.fabNewCut.setOnClickListener {
            startActivity(Intent(this, CutAudioActivity::class.java))
        }

        permissionLauncher.launch(arrayOf(
            "android.permission.READ_MEDIA_AUDIO",
            "android.permission.POST_NOTIFICATIONS"
        ))
    }
}
