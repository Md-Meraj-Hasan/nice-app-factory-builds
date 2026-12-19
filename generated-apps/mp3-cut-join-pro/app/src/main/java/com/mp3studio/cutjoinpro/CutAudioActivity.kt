package com.mp3studio.cutjoinpro

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.snackbar.Snackbar
import com.mp3studio.cutjoinpro.databinding.ActivityCutAudioBinding

class CutAudioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCutAudioBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCutAudioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.switch_fade_effect.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.card_selected_file_cut.setOnClickListener {
            Snackbar.make(binding.root, "No file selected — Tap Pick MP3 (Supports 500MB+ files via SAF streaming)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_pick_mp3_cut.setOnClickListener {
            Snackbar.make(binding.root, "Pick MP3 File from Device (SAF)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_preview_cut.setOnClickListener {
            Snackbar.make(binding.root, "Preview Selected Segment (Media3)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_export_cut.setOnClickListener {
            Snackbar.make(binding.root, "Cut & Save to External Storage", Snackbar.LENGTH_SHORT).show()
        }
    }
}
