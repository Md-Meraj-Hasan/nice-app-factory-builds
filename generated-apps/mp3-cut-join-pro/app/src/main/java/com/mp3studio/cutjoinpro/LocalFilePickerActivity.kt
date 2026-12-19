package com.mp3studio.cutjoinpro

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.mp3studio.cutjoinpro.databinding.ActivityLocalFilePickerBinding
import com.mp3studio.cutjoinpro.ui.RecordAdapter
import com.mp3studio.cutjoinpro.ui.UiRecord

class LocalFilePickerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLocalFilePickerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLocalFilePickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.listLocalMp3Files.layoutManager = LinearLayoutManager(this)
        binding.listLocalMp3Files.adapter = adapter
        adapter.submitList(listOf(
            UiRecord(1L, "Podcast_Ep12_Trim.mp3 (42 MB)", "Saved locally · Ready"),
            UiRecord(2L, "Bhajan_Mix_Joined.mp3 (118 MB)", "Saved locally · Ready"),
            UiRecord(3L, "Lecture_Part1_Cut.mp3 (26 MB)", "Saved locally · Ready"),
            UiRecord(4L, "Wedding_DJ_Mashup.mp3 (84 MB)", "Saved locally · Ready"),
            UiRecord(5L, "Morning_Lofi_Loop.mp3 (15 MB)", "Saved locally · Ready"),
            UiRecord(6L, "Interview_Final_Edit.mp3 (63 MB)", "Saved locally · Ready")
        ))

        binding.inputSearchLocalMp3.doOnTextChanged { text, _, _, _ ->
            adapter.filter(text?.toString().orEmpty())
        }

        binding.cardStoragePermBanner.setOnClickListener {
            Snackbar.make(binding.root, "Local Audio Permission: Tap Grant for READ_MEDIA_AUDIO (API 33+) or READ_EXTERNAL_STORAGE (API 26-32) — SAF works without permission", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnOpenSafMulti.setOnClickListener {
            Snackbar.make(binding.root, "Open System Folder / SAF File Picker (Single or Multi-Select)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnRescanLocalAudio.setOnClickListener {
            Snackbar.make(binding.root, "Refresh & Rescan Local Storage", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnSendToCut.setOnClickListener {
            startActivity(Intent(this, CutAudioActivity::class.java))
        }

        binding.btnSendToJoin.setOnClickListener {
            startActivity(Intent(this, JoinAudioActivity::class.java))
        }
    }
}
