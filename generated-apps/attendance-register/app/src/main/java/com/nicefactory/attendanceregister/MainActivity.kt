package com.nicefactory.attendanceregister

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.nicefactory.attendanceregister.databinding.ActivityMainBinding
import com.nicefactory.attendanceregister.permissions.PermissionHelper
import com.nicefactory.attendanceregister.storage.TempAttachmentManager
import com.nicefactory.attendanceregister.ui.RecordAdapter
import com.nicefactory.attendanceregister.ui.UiRecord

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var adapter: RecordAdapter? = null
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
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        TempAttachmentManager.sweepExpiredSessions(this)
        activeTempSessionId = TempAttachmentManager.createSessionId("app")

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.recentRecordsList.layoutManager = LinearLayoutManager(this)
        binding.recentRecordsList.adapter = adapter

        adapter?.submitList(listOf(
            UiRecord(1L, "24s", "Saved locally"),
            UiRecord(2L, "at org.gradle.workers.internal.DefaultWorkerServer.execute(D", "Saved locally"),
            UiRecord(3L, "at org.gradle.workers.internal.NoIsolationWorkerFactory$1$1.", "Saved locally"),
            UiRecord(4L, "at org.gradle.internal.classloader.ClassLoaderUtils.executeI", "Saved locally"),
            UiRecord(5L, "at org.gradle.workers.internal.NoIsolationWorkerFactory$1.la", "Saved locally")
        ))

        binding.searchToolsInput.doOnTextChanged { text, _, _, _ ->
            adapter?.filter(text?.toString().orEmpty())
        }

        binding.toolCard1.setOnClickListener {
            startActivity(Intent(this, 24sActivity::class.java))
        }

        binding.toolCard2.setOnClickListener {
            startActivity(Intent(this, AtOrgGradleWorkersInActivity4::class.java))
        }

        binding.toolCard3.setOnClickListener {
            startActivity(Intent(this, AtOrgGradleWorkersInActivity4::class.java))
        }

        binding.toolCard4.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("at org.gradle.internal.classloader.ClassLoaderUtils.executeI")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val title = input.text?.toString()?.trim().orEmpty()
                    if (title.isNotEmpty()) {
                        adapter?.addItem(title, "Added locally")
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.toolCard5.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("at org.gradle.workers.internal.NoIsolationWorkerFactory$1.la")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val title = input.text?.toString()?.trim().orEmpty()
                    if (title.isNotEmpty()) {
                        adapter?.addItem(title, "Added locally")
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.navSettingsCard.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.fabPrimaryAction.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("Add Entry")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val title = input.text?.toString()?.trim().orEmpty()
                    if (title.isNotEmpty()) {
                        adapter?.addItem(title, "Added locally")
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        val missing = PermissionHelper.missingPermissions(this, arrayOf("android.permission.BLUETOOTH_CONNECT", "android.permission.BLUETOOTH_SCAN", "android.permission.USE_BIOMETRIC"))
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing)
        }
    }
    override fun onDestroy() {
        activeTempSessionId?.let { TempAttachmentManager.markSessionForCleanup(this, it) }
        super.onDestroy()
    }
}
