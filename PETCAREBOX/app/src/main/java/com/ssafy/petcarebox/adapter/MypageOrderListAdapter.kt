package com.ssafy.petcarebox.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.databinding.ListItemOrderBinding
import com.ssafy.petcarebox.dto.UserOrderDetail
import com.ssafy.petcarebox.util.CommonUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// 마이페이지 주문 내역 어댑터
class MypageOrderListAdapter(
    private val context: Context,
    private val items: List<UserOrderDetail>
) : RecyclerView.Adapter<MypageOrderListAdapter.OrderHolder>() {

    interface ItemClickListener {
        fun onClick(view: View, position: Int, orderid: Int)
    }

    private var itemClickListener: ItemClickListener? = null

    fun setItemClickListener(itemClickListener: ItemClickListener) {
        this.itemClickListener = itemClickListener
    }

    inner class OrderHolder(
        private val binding: ListItemOrderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("yyyy.MM.dd", Locale.KOREA)

        fun bindInfo(data: UserOrderDetail) {
            binding.orderId.text = "${data.orderId}"

            // 이미지
            var imgName = data.img
            if (imgName.contains(".")) {
                imgName = imgName.substring(0, imgName.lastIndexOf("."))
            }

            val imgRes = context.resources.getIdentifier(
                imgName,
                "drawable",
                context.packageName
            )

            if (imgRes != 0) {
                binding.menuImage.setImageResource(imgRes)
            } else {
                // 리소스가 없을 경우 기본 이미지 설정
                binding.menuImage.setImageResource(com.ssafy.petcarebox.R.drawable.applogo)
            }

            // 상품명 + 외 n개
            val nameText = if (data.sumQuantity > 1) {
                "${data.productName} 외 ${data.sumQuantity - 1}개"
            } else {
                data.productName
            }
            binding.textMenuNames.text = nameText

            // 총 금액
            binding.textMenuPrice.text = CommonUtils.makeComma(data.sumPrice)

            // 날짜
            val dateStr = dateFormat.format(Date(data.orderDate))
            binding.textMenuDate.text = dateStr

            // 상태 텍스트 (간단하게 고정)
            binding.textCompleted.text = "주문완료"

            // 클릭
            binding.root.setOnClickListener {
                itemClickListener?.onClick(it, bindingAdapterPosition, data.orderId)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderHolder {
        val binding = ListItemOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderHolder, position: Int) {
        holder.bindInfo(items[position])
    }

    override fun getItemCount(): Int = items.size
}
