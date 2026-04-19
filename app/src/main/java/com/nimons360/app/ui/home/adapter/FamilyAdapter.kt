package com.nimons360.app.ui.home.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nimons360.app.data.remote.dto.FamilyData
import com.nimons360.app.databinding.ItemFamilyBinding

class FamilyAdapter(
    private val showPin: Boolean = true,
    private val onClick: (FamilyData) -> Unit,
    private val onPinClick: ((FamilyData) -> Unit)? = null,
    private val isPinned: ((Int) -> Boolean)? = null
) : ListAdapter<FamilyData, FamilyAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFamilyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    inner class ViewHolder(private val binding: ItemFamilyBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FamilyData) {
            binding.tvFamilyName.text = item.name
            binding.tvIconInitial.text = item.name.firstOrNull()?.uppercase() ?: "F"

            val memberNames = item.members?.map { it.fullName } ?: emptyList()
            val displayedMembers = if (memberNames.size > 3) {
                memberNames.take(3).joinToString(", ") + "..."
            } else {
                memberNames.joinToString(", ")
            }
            binding.tvMembers.text = if (displayedMembers.isEmpty()) "No members" else displayedMembers

            binding.ivFamilyIcon.load(item.iconUrl) {
                listener(
                    onSuccess = { _, _ ->
                        binding.tvIconInitial.visibility = View.GONE
                    },
                    onError = { _, _ ->
                        binding.tvIconInitial.visibility = View.VISIBLE
                    }
                )
            }

            if (showPin) {
                binding.ivPin.visibility = View.VISIBLE
                val pinned = isPinned?.invoke(item.id) ?: false
                binding.ivPin.setImageResource(
                    if (pinned) android.R.drawable.btn_star_big_on 
                    else android.R.drawable.btn_star_big_off
                )
                
                // Add tinting logic
                val tintColor = if (pinned) {
                    itemView.context.getColor(com.nimons360.app.R.color.accent_orange)
                } else {
                    itemView.context.getColor(com.nimons360.app.R.color.slate_300)
                }
                binding.ivPin.setColorFilter(tintColor)

                binding.ivPin.setOnClickListener { onPinClick?.invoke(item) }
            } else {
                binding.ivPin.visibility = View.GONE
            }

            binding.root.setOnClickListener { onClick(item) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<FamilyData>() {
        override fun areItemsTheSame(oldItem: FamilyData, newItem: FamilyData): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: FamilyData, newItem: FamilyData): Boolean {
            return oldItem == newItem
        }
    }
}
