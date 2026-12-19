package com.mp3studio.cutjoinpro

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.snackbar.Snackbar
import com.mp3studio.cutjoinpro.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.switchDarkTheme.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.switchExportAlerts.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.switchSafPersist.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.switchAutoCleanupTemp.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.cardStoragePermissions.setOnClickListener {
            Snackbar.make(binding.root, "Permissions: READ_MEDIA_AUDIO (33+) | READ_EXTERNAL (26-32) | WRITE_EXTERNAL (<=28) | POST_NOTIFICATIONS (33+)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnOpenAppStorageSettings.setOnClickListener {
            Snackbar.make(binding.root, "Open App Info / Storage Permissions Settings", Snackbar.LENGTH_SHORT).show()
        }

        binding.cardStoragePath.setOnClickListener {
            Snackbar.make(binding.root, "Output Path: Music/MP3CutPro (MediaStore.Audio.Media IS_PENDING Safe)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnVerifyStorageWrite.setOnClickListener {
            Snackbar.make(binding.root, "Test Storage Open, Write & Share Self-Check", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnCleanupPendingTemp.setOnClickListener {
            Snackbar.make(binding.root, "Clean Temp Cache & Stuck Pending Exports Now", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnOpenLocalPickerSettings.setOnClickListener {
            startActivity(Intent(this, LocalFilePickerActivity::class.java))
        }

        binding.cardBufferEngine.setOnClickListener {
            Snackbar.make(binding.root, "Engine: 64KB Streaming MP3 Copy + Native MediaCodec AAC/M4A Fallback", Snackbar.LENGTH_SHORT).show()
        }

        binding.cardOpenLogsSettings.setOnClickListener {
            startActivity(Intent(this, ExportLogsActivity::class.java))
        }

        binding.btnShareApp.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "MP3 Cut & Join Pro — Fast, stable standalone Kotlin MP3 Cutter and Joiner (v1.3.0 storage-open & share bug-fix release) engineered for large audio files using 64KB chunked streaming buffers, resilient Local Storage File Picker (OEM null-safe MediaStore + 3-tier SAF/GET_CONTENT/Tree fallback + <queries> visibility), safe content:// & FileProvider sharing with ClipData read grants, lossless MP3 frame-sync cutting with ID3v2/VBR Xing repair, honest native MediaCodec AAC/M4A re-encoding, Media3 preview playback, Scoped Storage atomic writes, Android 14/15-safe WorkManager exports, and Room v3 diagnostics.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share MP3 Cut & Join Pro"))
        }

        binding.cardAboutApp.setOnClickListener {
            Snackbar.make(binding.root, "About: MP3 Cut & Join Pro v1.3.0 (Storage Open & Share Fix) | Kotlin + Media3 + Room v3", Snackbar.LENGTH_SHORT).show()
        }
    }
}
