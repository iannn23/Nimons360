package com.example.ms1_k03_pet.ui.families

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.ms1_k03_pet.R
import com.example.ms1_k03_pet.data.model.Family
import com.example.ms1_k03_pet.databinding.ItemFamilyBinding

class FamilyAdapter(
    private val onFamilyClick: (Family) -> Unit,
    private val onPinClick: (Family) -> Unit,
    private val isPinnedSection: Boolean
) : ListAdapter<Family, FamilyAdapter.FamilyViewHolder>(DiffCallback) {

    inner class FamilyViewHolder(private val binding: ItemFamilyBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(family: Family) {
            binding.tvFamilyName.text = family.name
            binding.ivFamilyIcon.load(family.iconUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_launcher_foreground) // Placeholder bawaan
            }

            if (isPinnedSection) {
                binding.btnPin.setImageResource(android.R.drawable.btn_star_big_on)
            } else {
                binding.btnPin.setImageResource(android.R.drawable.btn_star_big_off)
            }

            binding.root.setOnClickListener { onFamilyClick(family) }
            binding.btnPin.setOnClickListener { onPinClick(family) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FamilyViewHolder {
        val binding = ItemFamilyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FamilyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FamilyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Family>() {
            override fun areItemsTheSame(oldItem: Family, newItem: Family) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Family, newItem: Family) = oldItem == newItem
        }
    }
}