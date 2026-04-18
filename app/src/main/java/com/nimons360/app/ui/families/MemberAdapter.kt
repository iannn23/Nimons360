package com.nimons360.app.ui.families

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nimons360.app.R
import com.nimons360.app.data.remote.dto.MemberDto
import com.nimons360.app.databinding.ItemMemberBinding

class MemberAdapter : RecyclerView.Adapter<MemberAdapter.ViewHolder>() {

    private val members = mutableListOf<MemberDto>()

    fun submitList(newList: List<MemberDto>) {
        members.clear()
        members.addAll(newList)
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemMemberBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(member: MemberDto) {
            binding.tvMemberName.text = member.fullName
            binding.tvMemberEmail.text = member.email
            
            // For now, using a placeholder or a generated avatar since MemberDto might not have avatarUrl
            // In a real app, member.avatarUrl would be used
            binding.ivMemberAvatar.load("https://ui-avatars.com/api/?name=${member.fullName}&background=random") {
                crossfade(true)
                placeholder(R.color.slate_200)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(members[position])
    }

    override fun getItemCount(): Int = members.size
}
