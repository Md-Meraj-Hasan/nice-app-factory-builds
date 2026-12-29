package com.niceappfactory.buildloginspector

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.snackbar.Snackbar
import com.niceappfactory.buildloginspector.databinding.ActivitySettingsBinding
import com.niceappfactory.buildloginspector.storage.SafStorageManager

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    private val createGenericFileLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { targetUri ->
        val sourceUri = MainActivity.lastSelectedFileUri
        if (targetUri != null && sourceUri != null) {
            val result = SafStorageManager.copyUriSafely(this, sourceUri, targetUri)
            result.onSuccess { bytes ->
                Snackbar.make(binding.root, "Saved copy (${SafStorageManager.formatFileSize(bytes)}).", Snackbar.LENGTH_LONG).show()
            }.onFailure { err ->
                Snackbar.make(binding.root, "Save failed: ${err.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.switchSettingsDarkTheme.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.btnSettingsExportBackup.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "First pick a source file via SAF.", Snackbar.LENGTH_LONG).show()
            } else {
                createGenericFileLauncher.launch("exported_copy")
            }
        }
    }}
