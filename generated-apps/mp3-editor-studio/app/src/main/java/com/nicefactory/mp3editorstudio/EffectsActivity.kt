package com.nicefactory.mp3editorstudio

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.mp3editorstudio.databinding.ActivityEffectsBinding
import com.nicefactory.mp3editorstudio.media.AudioPlaybackHelper
import com.nicefactory.mp3editorstudio.storage.LocalHistoryStore
import com.nicefactory.mp3editorstudio.ui.RecordAdapter
import com.nicefactory.mp3editorstudio.ui.UiRecord

class EffectsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEffectsBinding
    private var adapter: RecordAdapter? = null
    private var audioHelper: AudioPlaybackHelper? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEffectsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.undoHistoryList.layoutManager = LinearLayoutManager(this)
        binding.undoHistoryList.adapter = adapter

        refreshEffectHistory()

        audioHelper = AudioPlaybackHelper(this)

        val fxPrefs = getSharedPreferences("nice_app_audio_effects", Context.MODE_PRIVATE)
        binding.inputVolumePercent.setText(fxPrefs.getInt("volume_percent", 100).toString())
        binding.inputFadeInSec.setText(fxPrefs.getFloat("fade_in_sec", 0f).toString())
        binding.inputFadeOutSec.setText(fxPrefs.getFloat("fade_out_sec", 0f).toString())

        binding.effectPresets.setOnCheckedStateChangeListener { group, checkedIds ->
            val chipId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<com.google.android.material.chip.Chip>(chipId) ?: return@setOnCheckedStateChangeListener
            val label = chip.text?.toString().orEmpty().lowercase()
            when {
                label.contains("voice") -> {
                    binding.inputVolumePercent.setText("140")
                    binding.inputFadeInSec.setText("0.5")
                    binding.inputFadeOutSec.setText("0.5")
                }
                label.contains("fade") -> {
                    binding.inputVolumePercent.setText("95")
                    binding.inputFadeInSec.setText("2.5")
                    binding.inputFadeOutSec.setText("3.0")
                }
                label.contains("ringtone") -> {
                    binding.inputVolumePercent.setText("100")
                    binding.inputFadeInSec.setText("0.3")
                    binding.inputFadeOutSec.setText("1.5")
                }
                else -> {
                    binding.inputVolumePercent.setText("100")
                    binding.inputFadeInSec.setText("0.0")
                    binding.inputFadeOutSec.setText("0.0")
                }
            }
        }

        binding.btnApplyEffect.setOnClickListener {
            val volPct = binding.inputVolumePercent.text?.toString()?.trim()?.toIntOrNull()?.coerceIn(0, 200) ?: 100
            val fadeIn = binding.inputFadeInSec.text?.toString()?.trim()?.toFloatOrNull()?.coerceIn(0f, 30f) ?: 0f
            val fadeOut = binding.inputFadeOutSec.text?.toString()?.trim()?.toFloatOrNull()?.coerceIn(0f, 30f) ?: 0f
            val gain = (volPct / 100f).coerceIn(0f, 1f)
            getSharedPreferences("nice_app_audio_effects", Context.MODE_PRIVATE)
                .edit()
                .putInt("volume_percent", volPct)
                .putFloat("volume_gain", gain)
                .putFloat("fade_in_sec", fadeIn)
                .putFloat("fade_out_sec", fadeOut)
                .apply()
            audioHelper?.setVolume(gain)
            val summary = "Vol ${volPct}% · Fade In ${fadeIn}s · Fade Out ${fadeOut}s"
            LocalHistoryStore.record(this, "Effect Preset", "Effect · $summary", MainActivity.lastSelectedFileUri?.toString().orEmpty(), 0L)
            refreshEffectHistory()
            val note = if (volPct > 100 || fadeIn > 0f || fadeOut > 0f) {
                "Saved preset. Playback gain capped at 100%; DSP fade/boost export needs FFmpegKit/Media3 Transformer."
            } else {
                "Saved & applied volume: ${volPct}%."
            }
            Snackbar.make(binding.root, note, Snackbar.LENGTH_LONG).show()
        }
    }
    private fun refreshEffectHistory() {
        val rows = LocalHistoryStore.getAll(this)
            .filter { it.operation.startsWith("Effect") }
            .map { h -> UiRecord(h.id, h.title, h.operation, h.uriString) }
        adapter?.submitList(rows)
    }
    override fun onResume() {
        super.onResume()
        refreshEffectHistory()
    }

    override fun onDestroy() {
        audioHelper?.release()
        audioHelper = null
        super.onDestroy()
    }
}
