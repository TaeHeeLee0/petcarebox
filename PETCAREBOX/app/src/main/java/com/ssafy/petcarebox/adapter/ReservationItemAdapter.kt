package com.ssafy.petcarebox.fragment

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.databinding.ItemReservationItemBinding
import com.ssafy.petcarebox.dto.ReservationItemDto

class ReservationItemAdapter(
    private var items: List<ReservationItemDto>
) : RecyclerView.Adapter<ReservationItemAdapter.VH>() {

    fun submitList(newItems: List<ReservationItemDto>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemReservationItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class VH(private val binding: ItemReservationItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ReservationItemDto) {
            binding.tvName.text = item.productName ?: "상품"
            binding.tvQty.text = "수량: ${item.quantity}"
            binding.tvPrice.text = item.unitPrice?.let { "단가: ${it}원" } ?: ""
        }
    }
}
