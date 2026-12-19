package com.mp3studio.cutjoinpro

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.mp3studio.cutjoinpro.databinding.ActivitySavedLibraryBinding
import com.mp3studio.cutjoinpro.ui.RecordAdapter
import com.mp3studio.cutjoinpro.ui.UiRecord

class SavedLibraryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySavedLibraryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavedLibraryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.list_saved_mp3s.layoutManager = LinearLayoutManager(this)
        binding.list_saved_mp3s.adapter = adapter
        adapter.submitList(listOf(
            UiRecord(1L, "Podcast_Ep12_Trim.mp3 (42 MB)", "Saved locally · Ready"),
            UiRecord(2L, "Bhajan_Mix_Joined.mp3 (118 MB)", "Saved locally · Ready"),
            UiRecord(3L, "Lecture_Part1_Cut.mp3 (26 MB)", "Saved locally · Ready"),
            UiRecord(4L, "Wedding_DJ_Mashup.mp3 (84 MB)", "Saved locally · Ready"),
            UiRecord(5L, "Morning_Lofi_Loop.mp3 (15 MB)", "Saved locally · Ready"),
            UiRecord(6L, "Interview_Final_Edit.mp3 (63 MB)", "Saved locally · Ready")
        ))

        binding.input_search_library.doOnTextChanged { text, _, _, _ ->
            adapter.filter(text?.toString().orEmpty())
        }

        binding.tabs_library_categories.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                val label = tab?.text?.toString().orEmpty()
                adapter.filter(if (label.equals("All", true)) "" else label)
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })

        binding.btn_play_selected.setOnClickListener {
            Snackbar.make(binding.root, "Play Selected MP3", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_share_selected.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "MP3 Cut & Join Pro — Fast, smooth standalone Kotlin MP3 Cutter and Joiner engineered for large audio files using chunked 64KB streaming buffers, dual Local Storage File Picker (MediaStore Audio Browser + SAF document picker with persistable URIs), MP3 frame-sync cutting & ID3v2/VBR Xing header repair, Media3 playback preview, atomic Scoped Storage MediaStore saving, WorkManager background exports, and resilient Room diagnostics.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share MP3 Cut & Join Pro"))
        }

        binding.btn_rescan_storage.setOnClickListener {
            Snackbar.make(binding.root, "Rescan MediaStore & Clean Stale Entries", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_open_export_logs.setOnClickListener {
            startActivity(Intent(this, ExportLogsActivity::class.java))
        }
    }
}
