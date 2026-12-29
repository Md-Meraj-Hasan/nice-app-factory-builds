package com.niceappfactory.buildloginspector.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.niceappfactory.buildloginspector.databinding.ItemRecordBinding

data class UiRecord(
    val id: Long,
    val title: String,
    val subtitle: String,
    val uriString: String = ""
)

class RecordAdapter(
    private val onClick: (UiRecord) -> Unit,
    private val onLongClick: (UiRecord) -> Unit = {}
) : RecyclerView.Adapter<RecordAdapter.VH>() {

    private val items = mutableListOf<UiRecord>()
    private val allItems = mutableListOf<UiRecord>()

    fun submitList(list: List<UiRecord>) {
        allItems.clear()
        allItems.addAll(list)
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    fun addItem(title: String, subtitle: String, uriString: String = "") {
        val next = UiRecord(System.currentTimeMillis(), title, subtitle, uriString)
        allItems.add(0, next)
        items.add(0, next)
        notifyItemInserted(0)
    }

    fun removeItem(item: UiRecord) {
        allItems.removeAll { it.id == item.id && it.uriString == item.uriString }
        val idx = items.indexOfFirst { it.id == item.id && it.uriString == item.uriString }
        if (idx >= 0) {
            items.removeAt(idx)
            notifyItemRemoved(idx)
        } else {
            notifyDataSetChanged()
        }
    }

    fun filter(query: String) {
        val q = query.trim().lowercase()
        items.clear()
        if (q.isEmpty()) {
            items.addAll(allItems)
        } else {
            items.addAll(allItems.filter {
                it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q)
            })
        }
        notifyDataSetChanged()
    }

    inner class VH(val binding: ItemRecordBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemRecordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.recordTitle.text = item.title
        holder.binding.recordSubtitle.text = item.subtitle
        holder.binding.root.setOnClickListener { onClick(item) }
        holder.binding.root.setOnLongClickListener {
            onLongClick(item)
            true
        }
    }

    override fun getItemCount(): Int = items.size
}
