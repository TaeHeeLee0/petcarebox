package com.ssafy.petcarebox.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.chat.Chat
import com.ssafy.petcarebox.chat.ChatBot
import com.ssafy.petcarebox.chat.ChatText

class ChatAdapter(
    private val items: MutableList<Chat>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private companion object {
        private const val TYPE_BOT = 0
        private const val TYPE_TEXT = 1
    }

    class BotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMsg: TextView = itemView.findViewById(R.id.tvMsg)
        fun bind(chat: ChatBot) {
            tvMsg.text = "${chat.who}: ${chat.text}"
        }
    }

    class TextViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMsg: TextView = itemView.findViewById(R.id.tvMsg)
        fun bind(chat: ChatText) {
            tvMsg.text = "${chat.who}: ${chat.text}"
        }
    }

    override fun getItemViewType(position: Int): Int =
        when (items[position]) {
            is ChatText -> TYPE_TEXT
            else -> TYPE_BOT
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_TEXT -> TextViewHolder(inflater.inflate(R.layout.item_chat_text, parent, false))
            else -> BotViewHolder(inflater.inflate(R.layout.item_chat_bot, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is ChatText -> (holder as TextViewHolder).bind(item)
            is ChatBot -> (holder as BotViewHolder).bind(item)
        }
    }

    override fun getItemCount(): Int = items.size

    fun addChat(chat: Chat): Int {
        items.add(chat)
        notifyItemInserted(items.size - 1)
        return items.size - 1
    }

    /** ✅ position, 타입 둘 다 안전하게 체크 */
    fun updatePartialChat(chat: ChatBot, position: Int) {
        if (position < 0 || position >= items.size) return

        val acc = items[position]
        if (acc !is ChatBot) return

        acc.who = chat.who
        acc.text += chat.text
        notifyItemChanged(position)
    }
}
