//package com.ssafy.petcarebox.adapter
//
//import android.content.Context
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.ImageView
//import android.widget.TextView
//import androidx.recyclerview.widget.RecyclerView
//import com.ssafy.petcarebox.R
//import com.ssafy.petcarebox.databinding.ListItemMenuBinding
//import com.ssafy.petcarebox.dto.Product
//
//private const val TAG = "MenuAdapter_싸피"
//class MenuAdapter(val context: Context, val prodList:List<Product>) :RecyclerView.Adapter<MenuAdapter.MenuHolder>(){
//
//    inner class MenuHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
//        val menuName = itemView.findViewById<TextView>(R.id.textMenuNames)
//        val menuImage = itemView.findViewById<ImageView>(R.id.menuImage)
//
//        fun bindInfo(product : Product){
//            menuName.text = product.name
//
//            // [수정] 서버 데이터(cat.jpg)에서 확장자(.jpg) 제거하기
//            var imgName = product.img
//            if (imgName.contains(".")) {
//                imgName = imgName.substring(0, imgName.lastIndexOf("."))
//            }
//
//            // 이제 "cat"으로 리소스 찾기
//            val img = context.resources.getIdentifier(imgName, "drawable", context.packageName)
//
//            // 이미지가 있으면 설정, 없으면 기본 이미지(예: ic_launcher) 설정
//            if (img != 0) {
//                menuImage.setImageResource(img)
//            } else {
//                menuImage.setImageResource(R.mipmap.ic_launcher)
//            }
//
//            itemView.setOnClickListener{
//                itemClickListner.onClick(it, layoutPosition, prodList[layoutPosition].id)
//            }
//        }
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuHolder {
//        val binding = ListItemMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
//        return MenuHolder(binding.root)
//    }
//
//    override fun onBindViewHolder(holder: MenuHolder, position: Int) {
//        holder.apply{
//            bindInfo(prodList[position])
//        }
//    }
//
//    override fun getItemCount(): Int {
//        return prodList.size
//    }
//
//    //클릭 인터페이스 정의 사용하는 곳에서 만들어준다.
//    interface ItemClickListener {
//        fun onClick(view: View,  position: Int, productId:Int)
//    }
//    //클릭리스너 선언
//    lateinit var itemClickListner: ItemClickListener
//    //클릭리스너 등록 매소드
//    fun setItemClickListener(itemClickListener: ItemClickListener) {
//        this.itemClickListner = itemClickListener
//    }
//}

package com.ssafy.petcarebox.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.databinding.ListItemMenuBinding
import com.ssafy.petcarebox.dto.Product

private const val TAG = "MenuAdapter_싸피"

class MenuAdapter(
    private val context: Context,
    private val prodList: MutableList<Product>
) : RecyclerView.Adapter<MenuAdapter.MenuHolder>() {

    inner class MenuHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val menuName = itemView.findViewById<TextView>(R.id.textMenuNames)
        private val menuImage = itemView.findViewById<ImageView>(R.id.menuImage)

        fun bindInfo(product: Product) {
            menuName.text = product.name

            // 서버 데이터(cat.jpg / cat.png 등)에서 확장자 제거
            var imgName = product.img
            if (imgName.contains(".")) {
                imgName = imgName.substring(0, imgName.lastIndexOf("."))
            }

            // drawable 리소스 id 찾기
            val imgResId = context.resources.getIdentifier(imgName, "drawable", context.packageName)

            if (imgResId != 0) {
                menuImage.setImageResource(imgResId)
            } else {
                // 이미지가 없으면 기본 이미지
                menuImage.setImageResource(R.mipmap.ic_launcher)
            }

            itemView.setOnClickListener {
                if (::itemClickListner.isInitialized) {
                    itemClickListner.onClick(it, layoutPosition, prodList[layoutPosition].id)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuHolder {
        val binding = ListItemMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MenuHolder(binding.root)
    }

    override fun onBindViewHolder(holder: MenuHolder, position: Int) {
        holder.bindInfo(prodList[position])
    }

    override fun getItemCount(): Int = prodList.size

    /** ✅ 필터링/갱신용 */
    fun updateData(newItems: List<Product>) {
        prodList.clear()
        prodList.addAll(newItems)
        notifyDataSetChanged()
    }

    interface ItemClickListener {
        fun onClick(view: View, position: Int, productId: Int)
    }

    lateinit var itemClickListner: ItemClickListener

    fun setItemClickListener(itemClickListener: ItemClickListener) {
        this.itemClickListner = itemClickListener
    }
}
