package com.niceappfactory.buildloginspector

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.niceappfactory.buildloginspector.databinding.ActivityHomeBinding
import com.niceappfactory.buildloginspector.permissions.PermissionHelper
import com.niceappfactory.buildloginspector.storage.TempAttachmentManager

data class SelectedQueueItem(val uri: Uri, val name: String, val meta: String)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private var activeTempSessionId: String? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val denied = results.values.any { !it }
        if (denied) {
            Snackbar.make(binding.root, "Permission denied. You can still pick audio via SAF.", Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        TempAttachmentManager.sweepExpiredSessions(this)
        activeTempSessionId = TempAttachmentManager.createSessionId("app")

        binding.btnHomeOpenImport.setOnClickListener {
            startActivity(Intent(this, ImportActivity::class.java))
        }

        binding.btnHomeOpenInspector.setOnClickListener {
            startActivity(Intent(this, InspectorActivity::class.java))
        }

        binding.btnHomeOpenHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        binding.btnHomeOpenSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.fabHomeNewRun.setOnClickListener {
            startActivity(Intent(this, ImportActivity::class.java))
        }

        val missing = PermissionHelper.missingPermissions(this, arrayOf(*PermissionHelper.notificationPermissionOrEmpty()))
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing)
        }
    }
    override fun onDestroy() {
        activeTempSessionId?.let { TempAttachmentManager.markSessionForCleanup(this, it) }
        super.onDestroy()
    }

    companion object {
        var lastSelectedFileUri: Uri? = null
        var lastSelectedFolderUri: Uri? = null
        val selectedAudioQueue = mutableListOf<SelectedQueueItem>()
    }
}
