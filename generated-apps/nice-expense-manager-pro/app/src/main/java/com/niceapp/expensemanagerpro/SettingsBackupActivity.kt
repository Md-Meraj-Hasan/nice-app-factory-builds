package com.niceapp.expensemanagerpro

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.niceapp.expensemanagerpro.databinding.ActivitySettingsBinding
import com.niceapp.expensemanagerpro.storage.SafStorageManager

class SettingsBackupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    private val openSingleFileLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            SafStorageManager.persistReadPermission(this, uri)
            MainActivity.lastSelectedFileUri = uri
            val info = SafStorageManager.readFileInfo(this, uri)
            Snackbar.make(binding.root, "Selected: ${info.displayName}", Snackbar.LENGTH_SHORT).show()
        }
    }

    private val openTreeLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            SafStorageManager.persistReadWritePermission(this, uri)
            MainActivity.lastSelectedFolderUri = uri
            Snackbar.make(binding.root, "Folder access saved across restarts.", Snackbar.LENGTH_SHORT).show()
        }
    }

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

        binding.switchDarkTheme.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.switchBiometricLock.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.btnBackupDatabase.setOnClickListener {
            if (MainActivity.lastSelectedFileUri == null) {
                Snackbar.make(binding.root, "First pick a source file via SAF.", Snackbar.LENGTH_LONG).show()
            } else {
                createGenericFileLauncher.launch("exported_copy")
            }
        }

        binding.btnRestoreDatabase.setOnClickListener { openSingleFileLauncher.launch(arrayOf("*/*")) }

        binding.btnChooseBackupFolder.setOnClickListener { openTreeLauncher.launch(null) }

        binding.btnClearAllData.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Clear All Data (Confirmation Required)")
                .setMessage("Nice Expense Manager Pro — App preferences for currency (SAR, INR, USD), theme (Light/Dark/System), language (English/Hindi), first day of month, optional biometric lock, strictly typed android.net.Uri SAF backup/restore, clear all data confirmation, and app version info.")
                .setPositiveButton("Close", null)
                .setNeutralButton("Share") { _, _ ->
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Nice Expense Manager Pro: Clear All Data (Confirmation Required)")
                    }
                    startActivity(Intent.createChooser(shareIntent, "Share Clear All Data (Confirmation Required)"))
                }
                .show()
        }
    }}
