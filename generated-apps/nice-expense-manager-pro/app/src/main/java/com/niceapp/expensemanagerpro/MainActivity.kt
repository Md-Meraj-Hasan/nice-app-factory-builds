package com.niceapp.expensemanagerpro

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.niceapp.expensemanagerpro.databinding.ActivityDashboardBinding
import com.niceapp.expensemanagerpro.permissions.PermissionHelper
import com.niceapp.expensemanagerpro.storage.TempAttachmentManager
import com.niceapp.expensemanagerpro.ui.RecordAdapter
import com.niceapp.expensemanagerpro.ui.UiRecord

data class SelectedQueueItem(val uri: Uri, val name: String, val meta: String)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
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
        binding = ActivityDashboardBinding.inflate(layoutInflater)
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
        binding.list_recent_transactions.layoutManager = LinearLayoutManager(this)
        binding.list_recent_transactions.adapter = adapter

        adapter?.submitList(listOf(
            UiRecord(1L, "Nice Expense Manager Pro Entry 1", "Saved locally"),
            UiRecord(2L, "Nice Expense Manager Pro Entry 2", "Saved locally")
        ))

        binding.card_monthly_budget_status.setOnClickListener {
            startActivity(Intent(this, BudgetsCategoriesActivity::class.java))
        }

        binding.card_income_vs_expense_chart.setOnClickListener {
            startActivity(Intent(this, ReportsAnalyticsActivity::class.java))
        }

        binding.card_category_expense_chart.setOnClickListener {
            startActivity(Intent(this, ReportsAnalyticsActivity::class.java))
        }

        binding.fab_dashboard_add.setOnClickListener {
            startActivity(Intent(this, AddEditTransactionActivity::class.java))
        }

        val missing = PermissionHelper.missingPermissions(this, arrayOf(*PermissionHelper.notificationPermissionOrEmpty(), "android.permission.USE_BIOMETRIC"))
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
