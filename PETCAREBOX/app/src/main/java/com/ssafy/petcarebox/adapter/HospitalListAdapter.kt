package com.ssafy.petcarebox.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.databinding.ItemHospitalBinding
import com.ssafy.petcarebox.dto.Store

class HospitalListAdapter(
    private val items: MutableList<Store>,
    private val onClick: (Store) -> Unit
) : RecyclerView.Adapter<HospitalListAdapter.VH>() {

    inner class VH(val binding: ItemHospitalBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemHospitalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val store = items[position]
        holder.binding.tvHospitalName.text = store.name
        holder.binding.tvPhone.text = store.phone ?: ""
        holder.binding.tvAddress.text = store.address ?: ""
        holder.binding.tvHours.text = "영업시간: ${store.openTime} ~ ${store.closeTime}"

        val available = isReservableNow(store.openTime, store.closeTime)

        if (available) {
            holder.binding.tvBadge.text = "예약 가능"
            holder.binding.tvBadge.setBackgroundColor(0xFF1976D2.toInt()) // 파란배경
            holder.binding.tvBadge.setTextColor(0xFFFFFFFF.toInt())       // 흰글씨
        } else {
            holder.binding.tvBadge.text = "예약 불가"
            holder.binding.tvBadge.setBackgroundColor(0xFFE0E0E0.toInt()) // 연회색
            holder.binding.tvBadge.setTextColor(0xFF0D47A1.toInt())       // 진파랑
        }

        holder.binding.root.setOnClickListener { onClick(store) }
    }

    fun submitList(list: List<Store>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    private fun toMinutes(hhmm: String?): Int? {
        if (hhmm.isNullOrBlank() || !hhmm.contains(":")) return null
        val sp = hhmm.split(":")
        if (sp.size != 2) return null
        val h = sp[0].toIntOrNull() ?: return null
        val m = sp[1].toIntOrNull() ?: return null
        return h * 60 + m
    }

    private fun isReservableNow(open: String?, close: String?): Boolean {
        val o = toMinutes(open) ?: return false
        val c = toMinutes(close) ?: return false

        val now = java.util.Calendar.getInstance()
        val nowMin = now.get(java.util.Calendar.HOUR_OF_DAY) * 60 + now.get(java.util.Calendar.MINUTE)

        // 일반(10~20) / 야간(20~06) 모두 처리
        return if (o <= c) {
            nowMin in o until c
        } else {
            nowMin >= o || nowMin < c
        }
    }
}
