package com.anupass.slop3.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.anupass.slop3.databinding.ItemWhitelistBinding
import com.anupass.slop3.db.entity.WhitelistEntry

class WhitelistAdapter(
    private val onRemove: (WhitelistEntry) -> Unit
) : ListAdapter<WhitelistEntry, WhitelistAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemWhitelistBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemWhitelistBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: WhitelistEntry) {
            binding.tvUsername.text = entry.username
            binding.btnRemove.setOnClickListener { onRemove(entry) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<WhitelistEntry>() {
            override fun areItemsTheSame(a: WhitelistEntry, b: WhitelistEntry) =
                a.username == b.username

            override fun areContentsTheSame(a: WhitelistEntry, b: WhitelistEntry) = a == b
        }
    }
}
