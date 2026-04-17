package com.nimons360.app.ui.families

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nimons360.app.databinding.ItemIconBinding

class IconAdapter(private val icons: List<String>, private val onIconSelected: (String) -> Unit) :
    RecyclerView.Adapter<IconAdapter.ViewHolder>() {

    private var selectedPosition = -1

    inner class ViewHolder(private val binding: ItemIconBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(url: String, position: Int) {
            binding.ivIcon.load(url)
            
            if (selectedPosition == position) {
                binding.ivIcon.borderWidth = 4
            } else {
                binding.ivIcon.borderWidth = 0
            }

            binding.root.setOnClickListener {
                val previousSelected = selectedPosition
                selectedPosition = position
                notifyItemChanged(previousSelected)
                notifyItemChanged(selectedPosition)
                onIconSelected(url)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemIconBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(icons[position], position)
    }

    override fun getItemCount(): Int = icons.size
}
