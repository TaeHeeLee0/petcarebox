package com.ssafy.petcarebox.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.databinding.ItemMyBookingBinding
import com.ssafy.petcarebox.dto.ReservationDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MyBookingAdapter(
    private val items: MutableList<Pair<ReservationDto, String>>, // (예약, 병원명)
    private val onClick: (ReservationDto, String) -> Unit
) : RecyclerView.Adapter<MyBookingAdapter.VH>() {

    private val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.KOREA)

    inner class VH(val binding: ItemMyBookingBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemMyBookingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val (resv, storeName) = items[position]
        holder.binding.tvStoreName.text = storeName
        holder.binding.tvReservedAt.text = df.format(Date(resv.reservedAt))
        holder.binding.tvMemo.text = resv.memo ?: ""

        holder.binding.root.setOnClickListener {
            onClick(resv, storeName)
        }
    }

    fun submitList(list: List<Pair<ReservationDto, String>>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }
}
