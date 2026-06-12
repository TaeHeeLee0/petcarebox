package com.ssafy.petcarebox.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.databinding.ListItemShoppingListBinding
import com.ssafy.petcarebox.dto.OrderDetail
import com.ssafy.petcarebox.util.CommonUtils

class ShoppingListAdapter(
    private val context: Context,
    private val items: MutableList<OrderDetail>,
    // 필요하면 나중에 합계 갱신용 콜백을 받을 수 있게 기본값 null
    private val onItemsChanged: (() -> Unit)? = null
) : RecyclerView.Adapter<ShoppingListAdapter.ShoppingListHolder>() {

    inner class ShoppingListHolder(
        private val binding: ListItemShoppingListBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        // ShoppingListAdapter.kt의 bindInfo 함수 수정

        fun bindInfo(item: OrderDetail) {
            // 1. 이름, 개수, 단가 설정 (기존 유지)
            binding.textShoppingMenuName.text = item.productName
            binding.textShoppingMenuCount.text = item.quantity.toString()
            binding.textShoppingMenuMoney.text = CommonUtils.makeComma(item.unitPrice)

            // 2. 합계 계산 (기존 유지)
            val total = item.unitPrice * item.quantity
            binding.textShoppingMenuMoneyAll.text = CommonUtils.makeComma(total)

            // ✅ 3. 이미지 로직 수정 (확장자 제거 및 패키지 경로 명시)
            var imgName = item.img ?: ""

            // 확장자(.png, .jpg 등) 제거
            if (imgName.contains(".")) {
                imgName = imgName.substringBeforeLast(".")
            }

            // 리소스 ID 찾기 (안정성을 위해 패키지명 명시 권장)
            val imgRes = context.resources.getIdentifier(
                imgName.lowercase().trim(),
                "drawable",
                "com.ssafy.petcarebox" // ✅ 본인의 실제 패키지명으로 확인
            )

            if (imgRes != 0) {
                binding.menuImage.setImageResource(imgRes)
            } else {
                // 리소스를 못 찾을 경우 기본 로고 표시
                binding.menuImage.setImageResource(com.ssafy.petcarebox.R.drawable.applogo)
            }

            // 4. 삭제 버튼 리스너 (기존 유지)
            binding.imageShoppingRemove.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    items.removeAt(pos)
                    notifyItemRemoved(pos)
                    onItemsChanged?.invoke()
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShoppingListHolder {
        val binding = ListItemShoppingListBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ShoppingListHolder(binding)
    }

    override fun onBindViewHolder(holder: ShoppingListHolder, position: Int) {
        holder.bindInfo(items[position])
    }

    override fun getItemCount(): Int = items.size
}
