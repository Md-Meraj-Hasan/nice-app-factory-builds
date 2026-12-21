package com.niceapp.expensemanagerpro

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.niceapp.expensemanagerpro.databinding.ActivityTransactionsBinding
import com.niceapp.expensemanagerpro.ui.RecordAdapter
import com.niceapp.expensemanagerpro.ui.UiRecord

class TransactionsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTransactionsBinding
    private var adapter: RecordAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransactionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RecordAdapter(
            onClick = { item ->
                Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                Snackbar.make(binding.root, "Selected: ${item.title}", Snackbar.LENGTH_SHORT).show()
            }
        )
        binding.list_all_transactions.layoutManager = LinearLayoutManager(this)
        binding.list_all_transactions.adapter = adapter

        adapter?.submitList(listOf(
            UiRecord(1L, "Nice Expense Manager Pro Entry 1", "Saved locally"),
            UiRecord(2L, "Nice Expense Manager Pro Entry 2", "Saved locally")
        ))

        binding.input_search_transactions.doOnTextChanged { text, _, _, _ ->
            adapter?.filter(text?.toString().orEmpty())
        }

        binding.tabs_sort_transactions.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                val label = tab?.text?.toString().orEmpty()
                adapter?.filter(if (label.equals("All", true)) "" else label)
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })

        binding.fab_add_transaction.setOnClickListener {
            startActivity(Intent(this, AddEditTransactionActivity::class.java))
        }
    }}
