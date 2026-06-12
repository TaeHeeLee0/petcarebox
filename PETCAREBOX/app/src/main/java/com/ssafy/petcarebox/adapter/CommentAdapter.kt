package com.ssafy.petcarebox.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.dto.Comment

class CommentAdapter(
    private var items: List<Comment>,
    private val onEdit: (Comment) -> Unit,
    private val onDelete: (Comment) -> Unit
) : RecyclerView.Adapter<CommentAdapter.CommentHolder>() {

    private val currentUserId = ApplicationClass.sharedPreferencesUtil.getUser().id

    inner class CommentHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // ✅ 레이아웃 변경에 따른 뷰 연결
        private val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBarItem)
        private val tvContent: TextView = itemView.findViewById(R.id.textNoticeContent)
        private val ivEdit: ImageView = itemView.findViewById(R.id.iv_modify_comment)
        private val ivDelete: ImageView = itemView.findViewById(R.id.iv_delete_comment)

        fun bind(item: Comment) {
            // ✅ 1. 별점을 RatingBar에 적용
            ratingBar.rating = item.rating.toFloat()

            // ✅ 2. 텍스트뷰에는 작성자 ID와 내용만 표시
            tvContent.text = "${item.userId} : ${item.comment}"

            // ✅ 3. 내 댓글인 경우에만 수정/삭제 버튼 노출
            if (item.userId == currentUserId) {
                ivEdit.visibility = View.VISIBLE
                ivDelete.visibility = View.VISIBLE
            } else {
                ivEdit.visibility = View.GONE
                ivDelete.visibility = View.GONE
            }

            // 클릭 리스너 연결
            ivEdit.setOnClickListener { onEdit(item) }
            ivDelete.setOnClickListener { onDelete(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_comment, parent, false)
        return CommentHolder(view)
    }

    override fun onBindViewHolder(holder: CommentHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun replaceAll(newItems: List<Comment>?) {
        if (newItems != null) {
            this.items = newItems
            notifyDataSetChanged()
        }
    }
}