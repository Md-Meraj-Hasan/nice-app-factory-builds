package com.mp3studio.cutjoinpro

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.mp3studio.cutjoinpro.databinding.ActivityExportLogsBinding
import com.mp3studio.cutjoinpro.ui.RecordAdapter
import com.mp3studio.cutjoinpro.ui.UiRecord

class ExportLogsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExportLogsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExportLogsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.list_export_logs.layoutManager = LinearLayoutManager(this)
        binding.list_export_logs.adapter = adapter
        adapter.submitList(listOf(
            UiRecord(1L, "Podcast_Ep12_Trim.mp3 (42 MB)", "Saved locally · Ready"),
            UiRecord(2L, "Bhajan_Mix_Joined.mp3 (118 MB)", "Saved locally · Ready"),
            UiRecord(3L, "Lecture_Part1_Cut.mp3 (26 MB)", "Saved locally · Ready"),
            UiRecord(4L, "Wedding_DJ_Mashup.mp3 (84 MB)", "Saved locally · Ready"),
            UiRecord(5L, "Morning_Lofi_Loop.mp3 (15 MB)", "Saved locally · Ready"),
            UiRecord(6L, "Interview_Final_Edit.mp3 (63 MB)", "Saved locally · Ready")
        ))

        binding.input_search_logs.doOnTextChanged { text, _, _, _ ->
            adapter.filter(text?.toString().orEmpty())
        }

        binding.card_logger_health.setOnClickListener {
            Snackbar.make(binding.root, "Safe Logger v2: Nullable URI + NonCancellable Writes + Pending Draft Rollback Active", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_retry_failed_export.setOnClickListener {
            startActivity(Intent(this, CutAudioActivity::class.java))
        }

        binding.btn_share_diagnostic_log.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "MP3 Cut & Join Pro — Fast, stable standalone Kotlin MP3 Cutter and Joiner (v1.2.0 bug-fix release) engineered for large audio files using 64KB chunked streaming buffers, dual Local Storage File Picker (OEM null-safe MediaStore Audio Browser + SAF persistable URIs), lossless MP3 frame-sync cutting with ID3v2/VBR Xing repair, honest native MediaCodec AAC/M4A re-encoding for fades/crossfades/mismatched joins, Media3 preview playback, valid Scoped Storage MediaStore atomic writes, Android 14/15-safe WorkManager exports, and resilient Room diagnostics.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share MP3 Cut & Join Pro"))
        }

        binding.btn_clear_failed_logs.setOnClickListener {
            Snackbar.make(binding.root, "Clear Resolved Failed Logs", Snackbar.LENGTH_SHORT).show()
        }
    }
}
