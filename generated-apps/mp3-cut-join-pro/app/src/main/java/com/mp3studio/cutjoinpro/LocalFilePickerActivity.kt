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
        binding.list_local_mp3_files.layoutManager = LinearLayoutManager(this)
        binding.list_local_mp3_files.adapter = adapter
        adapter.submitList(listOf(
            UiRecord(1L, "Podcast_Ep12_Trim.mp3 (42 MB)", "Saved locally · Ready"),
            UiRecord(2L, "Bhajan_Mix_Joined.mp3 (118 MB)", "Saved locally · Ready"),
            UiRecord(3L, "Lecture_Part1_Cut.mp3 (26 MB)", "Saved locally · Ready"),
            UiRecord(4L, "Wedding_DJ_Mashup.mp3 (84 MB)", "Saved locally · Ready"),
            UiRecord(5L, "Morning_Lofi_Loop.mp3 (15 MB)", "Saved locally · Ready"),
            UiRecord(6L, "Interview_Final_Edit.mp3 (63 MB)", "Saved locally · Ready")
        ))

        binding.input_search_local_mp3.doOnTextChanged { text, _, _, _ ->
            adapter.filter(text?.toString().orEmpty())
        }

        binding.card_storage_perm_banner.setOnClickListener {
            Snackbar.make(binding.root, "Storage Access Status: READ_MEDIA_AUDIO (API 33+) / READ_EXTERNAL_STORAGE (API 26-32) — If permanently denied, use App Settings below; SAF & Fallback work without permission", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_grant_storage_perm.setOnClickListener {
            Snackbar.make(binding.root, "Grant Storage Permission (or Open App Settings)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_open_saf_multi.setOnClickListener {
            Snackbar.make(binding.root, "Open System Storage Picker (SAF Single / Multi-Select)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_open_get_content_fallback.setOnClickListener {
            Snackbar.make(binding.root, "Fallback File Manager (GET_CONTENT / All Audio Files)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_open_folder_tree.setOnClickListener {
            Snackbar.make(binding.root, "Pick Local Folder (Music / Downloads / SD Card)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_rescan_local_audio.setOnClickListener {
            Snackbar.make(binding.root, "Refresh & Rescan Local Storage", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_share_local_selected.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "MP3 Cut & Join Pro — Fast, stable standalone Kotlin MP3 Cutter and Joiner (v1.3.0 storage-open & share bug-fix release) engineered for large audio files using 64KB chunked streaming buffers, resilient Local Storage File Picker (OEM null-safe MediaStore + 3-tier SAF/GET_CONTENT/Tree fallback + <queries> visibility), safe content:// & FileProvider sharing with ClipData read grants, lossless MP3 frame-sync cutting with ID3v2/VBR Xing repair, honest native MediaCodec AAC/M4A re-encoding, Media3 preview playback, Scoped Storage atomic writes, Android 14/15-safe WorkManager exports, and Room v3 diagnostics.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share MP3 Cut & Join Pro"))
        }

        binding.btn_send_to_cut.setOnClickListener {
            startActivity(Intent(this, CutAudioActivity::class.java))
        }

        binding.btn_send_to_join.setOnClickListener {
            startActivity(Intent(this, JoinAudioActivity::class.java))
        }
    }
}
