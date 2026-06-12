package com.ssafy.petcarebox.adapter

import android.content.Context
import android.util.Log // ✅ 로그 확인을 위해 추가
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.dto.UserOrderDetail
import com.ssafy.petcarebox.util.CommonUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ⚠️ 주의: import android.R.attr.data 가 있다면 반드시 삭제하세요!

class LatestOrderAdapter(
    private val context: Context,
    private val items: List<UserOrderDetail>
) : RecyclerView.Adapter<LatestOrderAdapter.LatestOrderHolder>() {

    interface ItemClickListener {
        fun onClick(view: View, position: Int, orderId: Int)
        fun onReorderClick(orderId: Int)
    }

    private var itemClickListener: ItemClickListener? = null

    fun setItemClickListener(listener: ItemClickListener) {
        this.itemClickListener = listener
    }

    inner class LatestOrderHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvOrderId: TextView = itemView.findViewById(R.id.orderId)
        private val tvMenuNames: TextView = itemView.findViewById(R.id.textMenuNames)
        private val tvMenuPrice: TextView = itemView.findViewById(R.id.textMenuPrice)
        private val tvMenuDate: TextView = itemView.findViewById(R.id.textMenuDate)
        private val btnGoOrder: ImageView = itemView.findViewById(R.id.btnGoOrder)
        private val ivMenuImage: ImageView? = itemView.findViewById(R.id.menuImage)

        private val dateFormat = SimpleDateFormat("yyyy.MM.dd", Locale.KOREA)

        fun bind(orderItem: UserOrderDetail) {
            tvOrderId.text = orderItem.orderId.toString()
            val nameText = if (orderItem.sumQuantity > 1) "${orderItem.productName} 외 ${orderItem.sumQuantity - 1}개" else orderItem.productName
            tvMenuNames.text = nameText
            tvMenuPrice.text = CommonUtils.makeComma(orderItem.sumPrice)
            tvMenuDate.text = dateFormat.format(Date(orderItem.orderDate))

            ivMenuImage?.let { imageView ->
                val raw = orderItem.img?.trim().orEmpty()

                // 디버그 로그 (필수)
                Log.d("LatestOrderAdapter", "package=${context.packageName}, rawImg=$raw")

                if (raw.isEmpty()) {
                    imageView.setImageResource(R.drawable.applogo)
                    return@let
                }

                // 확장자 제거 (마이페이지와 동일한 스타일)
                val imgName = raw.substringBeforeLast(".").trim()

                // drawable 먼저
                var resId = context.resources.getIdentifier(imgName, "drawable", context.packageName)

                // drawable에 없으면 mipmap도 시도
                if (resId == 0) {
                    resId = context.resources.getIdentifier(imgName, "mipmap", context.packageName)
                }

                Log.d("LatestOrderAdapter", "imgName=$imgName, resId=$resId")

                if (resId != 0) {
                    imageView.setImageResource(resId)
                } else {
                    imageView.setImageResource(R.drawable.applogo)
                }
            }

            itemView.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    itemClickListener?.onClick(it, pos, orderItem.orderId)
                }
            }

            btnGoOrder.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    itemClickListener?.onReorderClick(orderItem.orderId)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LatestOrderHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_latest_order, parent, false)
        return LatestOrderHolder(view)
    }

    override fun onBindViewHolder(holder: LatestOrderHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}