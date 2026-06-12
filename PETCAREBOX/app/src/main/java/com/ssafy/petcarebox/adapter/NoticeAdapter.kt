package com.ssafy.petcarebox.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.R

class NoticeAdapter(
    private val items: MutableList<String>,
    private val onDeleteClick: (position: Int) -> Unit
) : RecyclerView.Adapter<NoticeAdapter.NoticeHolder>() {

    inner class NoticeHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvContent: TextView = itemView.findViewById(R.id.textNoticeContent)
        private val btnDelete: ImageView = itemView.findViewById(R.id.imageNoticeDelete)

        fun bind(text: String) {
            tvContent.text = text

            btnDelete.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onDeleteClick(pos)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoticeHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_notice, parent, false)
        return NoticeHolder(view)
    }

    override fun onBindViewHolder(holder: NoticeHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}
