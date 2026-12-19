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

        binding.cardStoragePath.setOnClickListener {
            Snackbar.make(binding.root, "External Storage Output: Internal/Music/MP3CutPro (MediaStore IS_PENDING Safe)", Snackbar.LENGTH_SHORT).show()
        }

        binding.cardBufferEngine.setOnClickListener {
            Snackbar.make(binding.root, "Large File Engine: Active — 64KB Chunk Streaming (Low RAM Mode)", Snackbar.LENGTH_SHORT).show()
        }

        binding.cardOpenLogsSettings.setOnClickListener {
            startActivity(Intent(this, ExportLogsActivity::class.java))
        }

        binding.btnShareApp.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "MP3 Cut & Join Pro — Fast, smooth standalone Kotlin MP3 Cutter and Joiner engineered for large audio files using chunked 64KB streaming buffers, SAF file picker, Media3 playback preview, resilient Room export/failed-log diagnostics, atomic MediaStore saving to external storage, and safe WorkManager background exports.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share MP3 Cut & Join Pro"))
        }

        binding.cardAboutApp.setOnClickListener {
            Snackbar.make(binding.root, "About: MP3 Cut & Join Pro v1.0.2 | Kotlin + Media3 + Room (Safe Logging)", Snackbar.LENGTH_SHORT).show()
        }
    }
}
