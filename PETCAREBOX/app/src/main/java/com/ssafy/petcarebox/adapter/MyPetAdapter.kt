package com.ssafy.petcarebox.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.databinding.ListItemPetBinding
import com.ssafy.petcarebox.dto.Pet

class MyPetAdapter(
    private val items: MutableList<Pet>,
    private val itemClickListener: ItemClickListener
) : RecyclerView.Adapter<MyPetAdapter.VH>() {

    interface ItemClickListener {
        fun onEditClick(pet: Pet)
        fun onDeleteClick(petId: Int)
    }

    inner class VH(val binding: ListItemPetBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            // 버튼 클릭 리스너 설정
            binding.btnEdit.setOnClickListener {
                itemClickListener.onEditClick(items[bindingAdapterPosition])
            }
            binding.btnDelete.setOnClickListener {
                itemClickListener.onDeleteClick(items[bindingAdapterPosition].id)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ListItemPetBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val pet = items[position]

        holder.binding.tvPetName.text = pet.name

        // ✅ [수정] 특이사항이 있으면 같이 표시
        var infoText = "${pet.type} / ${pet.breed} · ${pet.age}살 · ${pet.weight}kg"
        if (pet.healthIssue.isNotEmpty()) {
            holder.binding.tvHealthIssue.text = "⚠️ ${pet.healthIssue}"
            holder.binding.tvHealthIssue.visibility = android.view.View.VISIBLE
        } else {
            holder.binding.tvHealthIssue.visibility = android.view.View.GONE
        }

        holder.binding.tvPetInfo.text = infoText
    }

    fun submitList(newItems: List<Pet>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}

