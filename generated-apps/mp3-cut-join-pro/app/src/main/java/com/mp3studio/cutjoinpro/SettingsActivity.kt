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

        binding.switch_dark_theme.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.switch_export_alerts.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.card_storage_path.setOnClickListener {
            Snackbar.make(binding.root, "External Storage Output: Internal/Music/MP3CutPro (MediaStore Scoped)", Snackbar.LENGTH_SHORT).show()
        }

        binding.card_buffer_engine.setOnClickListener {
            Snackbar.make(binding.root, "Large File Engine: Active — 64KB Chunk Streaming (Low RAM Mode)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_share_app.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "MP3 Cut & Join Pro — Fast, smooth standalone Kotlin MP3 Cutter and Joiner engineered for large audio files using chunked streaming buffers, SAF file picker, Media3 playback preview, Room history tracking, and direct saving to external storage.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share MP3 Cut & Join Pro"))
        }

        binding.card_about_app.setOnClickListener {
            Snackbar.make(binding.root, "About: MP3 Cut & Join Pro v1.0 | Kotlin + Media3 + Room", Snackbar.LENGTH_SHORT).show()
        }
    }
}
