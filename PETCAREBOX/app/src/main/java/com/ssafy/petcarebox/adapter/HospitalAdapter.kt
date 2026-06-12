package com.ssafy.petcarebox.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.databinding.ListItemHospitalBinding
import com.ssafy.petcarebox.dto.Store

class HospitalAdapter(
    private val items: List<Store>,
    private val onClick: (Store) -> Unit
) : RecyclerView.Adapter<HospitalAdapter.VH>() {

    inner class VH(private val binding: ListItemHospitalBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Store) {
            binding.tvName.text = item.name
            binding.tvAddress.text = item.address
            binding.tvTime.text = "${item.openTime} ~ ${item.closeTime}"
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ListItemHospitalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    override fun getItemCount(): Int = items.size
}
