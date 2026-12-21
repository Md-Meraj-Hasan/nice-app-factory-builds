package com.niceapp.expensemanagerpro

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.niceapp.expensemanagerpro.databinding.ActivityBudgetsBinding
import com.niceapp.expensemanagerpro.ui.RecordAdapter
import com.niceapp.expensemanagerpro.ui.UiRecord

class BudgetsCategoriesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBudgetsBinding
    private var adapter: RecordAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBudgetsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.list_categories_budgets.layoutManager = LinearLayoutManager(this)
        binding.list_categories_budgets.adapter = adapter

        adapter?.submitList(listOf(
            UiRecord(1L, "Nice Expense Manager Pro Entry 1", "Saved locally"),
            UiRecord(2L, "Nice Expense Manager Pro Entry 2", "Saved locally")
        ))

        binding.btn_save_monthly_budget.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("Save Monthly Budget")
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

        binding.btn_add_category.setOnClickListener {
            val input = android.widget.EditText(this).apply { hint = "Enter title..." }
            MaterialAlertDialogBuilder(this)
                .setTitle("Save Category")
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
    }}
