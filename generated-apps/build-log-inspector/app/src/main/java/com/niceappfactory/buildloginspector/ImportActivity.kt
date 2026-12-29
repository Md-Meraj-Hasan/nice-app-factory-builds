package com.niceappfactory.buildloginspector

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.niceappfactory.buildloginspector.databinding.ActivityImportBinding
import com.niceappfactory.buildloginspector.storage.SafStorageManager

class ImportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImportBinding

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.cardImportGuide.setOnClickListener { openSingleFileLauncher.launch(arrayOf("*/*")) }

        binding.btnImportSafFile.setOnClickListener { openSingleFileLauncher.launch(arrayOf("*/*")) }

        binding.btnImportSaveRun.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Analyze and Save Run")
                .setMessage("Build Log Inspector — Dedicated screen to pick a .log/.txt file via SAF or paste raw GitHub Actions/Gradle output with optional run metadata.")
                .setPositiveButton("Close", null)
                .setNeutralButton("Share") { _, _ ->
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Build Log Inspector: Analyze and Save Run")
                    }
                    startActivity(Intent.createChooser(shareIntent, "Share Analyze and Save Run"))
                }
                .show()
        }
    }}
