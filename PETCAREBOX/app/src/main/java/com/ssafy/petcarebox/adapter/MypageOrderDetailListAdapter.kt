package com.ssafy.petcarebox.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.dto.OrderDetail
import com.ssafy.petcarebox.util.CommonUtils

class MypageOrderDetailListAdapter(
    private val context: Context,
    private val orderDetail: List<OrderDetail>
) : RecyclerView.Adapter<MypageOrderDetailListAdapter.OrderDetailListHolder>() {

    inner class OrderDetailListHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val ivImage: ImageView = itemView.findViewById(R.id.menuImage)
        private val tvName: TextView = itemView.findViewById(R.id.textShoppingMenuName)
        private val tvPrice: TextView = itemView.findViewById(R.id.textShoppingMenuMoney)
        private val tvCount: TextView = itemView.findViewById(R.id.textShoppingMenuCount)
        private val tvTotal: TextView = itemView.findViewById(R.id.textShoppingMenuMoneyAll)

        fun bindInfo(item: OrderDetail) {
            // 이미지 확장자 제거 로직 추가
            var imgName = item.img
            if (imgName.contains(".")) {
                imgName = imgName.substring(0, imgName.lastIndexOf("."))
            }

            val imgRes = context.resources.getIdentifier(
                imgName,
                "drawable",
                context.packageName
            )

            if (imgRes != 0) {
                ivImage.setImageResource(imgRes)
            } else {
                ivImage.setImageResource(R.drawable.applogo)
            }

            // 이름 / 단가 / 수량 / 합계 설정
            tvName.text = item.productName
            tvPrice.text = CommonUtils.makeComma(item.unitPrice)
            tvCount.text = item.quantity.toString()

            val total = item.unitPrice * item.quantity
            tvTotal.text = CommonUtils.makeComma(total)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderDetailListHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_order_detail_list, parent, false)
        return OrderDetailListHolder(view)
    }

    override fun onBindViewHolder(holder: OrderDetailListHolder, position: Int) {
        holder.bindInfo(orderDetail[position])
    }

    override fun getItemCount(): Int = orderDetail.size
}
