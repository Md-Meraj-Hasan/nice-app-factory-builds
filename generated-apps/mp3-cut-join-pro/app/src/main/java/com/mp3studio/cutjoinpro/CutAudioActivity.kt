package com.mp3studio.cutjoinpro

import android.content.Intent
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
            Snackbar.make(binding.root, "No file selected — Pick MP3 via Local Storage or SAF (Supports 500MB+ streaming)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_browse_local_cut.setOnClickListener {
            startActivity(Intent(this, LocalFilePickerActivity::class.java))
        }

        binding.btn_pick_mp3_cut.setOnClickListener {
            Snackbar.make(binding.root, "Pick MP3 from Device (SAF + GET_CONTENT Fallback)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_preview_cut.setOnClickListener {
            Snackbar.make(binding.root, "Preview Selected Segment (Media3)", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_reset_trim.setOnClickListener {
            Snackbar.make(binding.root, "Reset Trim & Clear Selection", Snackbar.LENGTH_SHORT).show()
        }

        binding.btn_export_cut.setOnClickListener {
            Snackbar.make(binding.root, "Cut & Save to External Storage", Snackbar.LENGTH_SHORT).show()
        }
    }
}
