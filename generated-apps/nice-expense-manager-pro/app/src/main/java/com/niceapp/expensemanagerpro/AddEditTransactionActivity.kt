package com.niceapp.expensemanagerpro

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.niceapp.expensemanagerpro.databinding.ActivityAddTransactionBinding

class AddEditTransactionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTransactionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSaveTransaction.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Save Transaction")
                .setMessage("Nice Expense Manager Pro — Validated form to add or edit an income or expense transaction including amount, description, category, payment method, date and time, optional notes, and delete/share actions.")
                .setPositiveButton("Close", null)
                .setNeutralButton("Share") { _, _ ->
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Nice Expense Manager Pro: Save Transaction")
                    }
                    startActivity(Intent.createChooser(shareIntent, "Share Save Transaction"))
                }
                .show()
        }

        binding.btnShareTransaction.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Nice Expense Manager Pro — Offline-first Native Android personal finance and expense management app built in Kotlin with Material 3, Room local database, real-time balance and budget alerts, custom categories, daily/weekly/monthly/yearly analytics, strongly typed android.net.Uri SAF-based CSV/PDF exports and backup/restore, multi-currency (SAR, INR, USD), EN/HI localization, and Light/Dark themes.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share Nice Expense Manager Pro"))
        }

        binding.btnDeleteTransaction.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Delete Transaction (Confirmation Required)")
                .setMessage("Nice Expense Manager Pro — Validated form to add or edit an income or expense transaction including amount, description, category, payment method, date and time, optional notes, and delete/share actions.")
                .setPositiveButton("Close", null)
                .setNeutralButton("Share") { _, _ ->
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Nice Expense Manager Pro: Delete Transaction (Confirmation Required)")
                    }
                    startActivity(Intent.createChooser(shareIntent, "Share Delete Transaction (Confirmation Required)"))
                }
                .show()
        }
    }}
