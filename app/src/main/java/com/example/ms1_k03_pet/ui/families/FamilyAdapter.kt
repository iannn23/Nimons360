package com.example.ms1_k03_pet.ui.families

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.ms1_k03_pet.data.model.Family
import com.example.ms1_k03_pet.databinding.ItemFamilyBinding

class FamilyAdapter(
    private val pinnedIds: Set<Int>,
    private val onItemClick: (Family) -> Unit,
    private val onPinClick: (Family) -> Unit
) : ListAdapter<Family, FamilyAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemFamilyBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(family: Family) {
            binding.tvFamilyName.text = family.name
            val memberCount = family.members?.size ?: 0
            binding.tvMemberCount.text = "$memberCount members"

            // Load icon pakai Coil
            binding.ivFamilyIcon.load(family.iconUrl) {
                crossfade(true)
                placeholder(android.R.drawable.ic_menu_gallery)
            }

            // Pin icon
            val isPinned = pinnedIds.contains(family.id)
            binding.btnPin.setImageResource(
                if (isPinned) android.R.drawable.btn_star_big_on
                else android.R.drawable.btn_star_big_off
            )

            binding.root.setOnClickListener { onItemClick(family) }
            binding.btnPin.setOnClickListener { onPinClick(family) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFamilyBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<Family>() {
        override fun areItemsTheSame(old: Family, new: Family) = old.id == new.id
        override fun areContentsTheSame(old: Family, new: Family) = old == new
    }
}