package com.ssafy.petcarebox.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.activity.MainActivity
import com.ssafy.petcarebox.adapter.CommentAdapter
import com.ssafy.petcarebox.databinding.FragmentMenuDetailBinding
import com.ssafy.petcarebox.dto.Comment
import com.ssafy.petcarebox.dto.CommentCreateRequest
import com.ssafy.petcarebox.dto.OrderDetail
import com.ssafy.petcarebox.dto.Product
import com.ssafy.petcarebox.network.RetrofitClient
import com.ssafy.petcarebox.util.CommonUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// 상품 상세 화면
class MenuDetailFragment : Fragment() {

    private lateinit var mainActivity: MainActivity
    private var _binding: FragmentMenuDetailBinding? = null
    private val binding get() = _binding!!

    private var productId = -1
    private var product: Product = Product()

    private var quantity = 1 // 선택된 수량을 저장할 변수

    // 리뷰 관련
    private lateinit var commentAdapter: CommentAdapter
    private val commentList = mutableListOf<Comment>()
    private val api = RetrofitClient.api

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            productId = it.getInt("productId", -1)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. 초기 데이터 로드 (서버)
        initData()

        // 2. 이벤트 리스너 설정
        initListener()

        // 3. 리뷰 어댑터 연결
        initCommentAdapter()
    }

    // 서버에서 상품 정보 가져오기
    private fun initData() {
        if (productId == -1) {
            Toast.makeText(requireContext(), "잘못된 상품 정보입니다.", Toast.LENGTH_SHORT).show()
            mainActivity.onBackPressed()
            return
        }

        api.getProduct(productId).enqueue(object : Callback<Product> {
            override fun onResponse(call: Call<Product>, response: Response<Product>) {
                if (response.isSuccessful && response.body() != null) {
                    product = response.body()!!
                    setDisplayInfo()
                } else {
                    Toast.makeText(requireContext(), "상품 정보를 불러올 수 없습니다.", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<Product>, t: Throwable) {
                Toast.makeText(requireContext(), "서버 연결 실패", Toast.LENGTH_SHORT).show()
            }
        })

        // 리뷰 목록 가져오기
        loadReviewsFromServer()
    }

    private fun setDisplayInfo() {
        if (product.img.isNotEmpty()) {
            var imgName = product.img
            if (imgName.contains(".")) {
                imgName = imgName.substring(0, imgName.lastIndexOf("."))
            }
            val imgResId = resources.getIdentifier(imgName, "drawable", requireContext().packageName)
            if (imgResId != 0) {
                binding.menuImage.setImageResource(imgResId)
            } else {
                binding.menuImage.setImageResource(R.drawable.applogo)
            }
        }
        binding.txtMenuName.text = product.name
        binding.txtMenuPrice.text = CommonUtils.makeComma(product.price)
    }

    private fun initCommentAdapter() {
        commentAdapter = CommentAdapter(
            items = commentList,
            onEdit = { comment ->
                // ✅ [수정] 수정 버튼 클릭 시 기존 데이터를 담은 다이얼로그 호출
                showEditReviewDialog(comment)
            },
            onDelete = { comment ->
                confirmDelete(comment)
            }
        )

        binding.recyclerViewMenuDetail.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = commentAdapter
        }
    }

    private fun initListener() {
        // [추가] 수량 감소 버튼 (-)
        binding.btnMinusCount.setOnClickListener {
            if (quantity > 1) {
                quantity--
                binding.textMenuCount.text = quantity.toString()
            }
        }

        // [추가] 수량 증가 버튼 (+)
        binding.btnAddCount.setOnClickListener {
            quantity++
            binding.textMenuCount.text = quantity.toString()
        }

        // 장바구니 담기
        binding.btnAddList.setOnClickListener {
            val orderDetail = OrderDetail(
                productId = product.id,
                quantity = quantity // ✅ 고정값 1 대신 선택된 quantity 사용
            ).apply {
                productName = product.name
                unitPrice = product.price
                img = product.img
                productType = product.type
            }
            mainActivity.addOrderDetailsToShoppingList(listOf(orderDetail))
            Toast.makeText(requireContext(), "${product.name} ${quantity}개를 담았습니다!", Toast.LENGTH_SHORT).show()
        }

        // ✅ [등록 버튼] 상세 화면의 EditText 텍스트 확인 후 별점 다이얼로그 호출
        binding.btnCreateComment.setOnClickListener {
            val content = binding.etCreateComment.text.toString().trim()
            val userId = ApplicationClass.sharedPreferencesUtil.getUser().id

            if (userId.isEmpty()) {
                Toast.makeText(requireContext(), "로그인이 필요합니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (content.isEmpty()) {
                Toast.makeText(requireContext(), "리뷰 내용을 입력해 주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            showRatingOnlyDialog(content)
        }
    }

    /** ✅ [신규 등록용] 별점만 입력받는 다이얼로그 */
    private fun showRatingOnlyDialog(reviewContent: String) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_menu_comment, null)

        val ratingBar = dialogView.findViewById<RatingBar>(R.id.ratingBarMenuDialogComment)
        val etInDialog = dialogView.findViewById<EditText>(R.id.etMenuDialogComment)

        // 다이얼로그 내 입력창 숨김 (ID가 확실한 것만 남김)
        etInDialog.visibility = View.GONE

        AlertDialog.Builder(requireContext())
            .setTitle("리뷰 작성")
            .setMessage("상품의 별점을 선택해 주세요.")
            .setView(dialogView)
            .setPositiveButton("등록") { _, _ ->
                val rating = ratingBar.rating.toDouble()
                val userId = ApplicationClass.sharedPreferencesUtil.getUser().id
                val request = CommentCreateRequest(userId, rating, reviewContent)
                registerComment(productId.toLong(), request)
            }
            .setNegativeButton("취소", null)
            .show()
    }

    /** ✅ [수정용] 기존 리뷰 정보를 불러와 별점과 텍스트를 수정하는 다이얼로그 */
    private fun showEditReviewDialog(comment: Comment) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_menu_comment, null)

        val ratingBar = dialogView.findViewById<RatingBar>(R.id.ratingBarMenuDialogComment)
        val etInDialog = dialogView.findViewById<EditText>(R.id.etMenuDialogComment)

        // 기존 데이터 세팅
        ratingBar.rating = comment.rating.toFloat()
        etInDialog.setText(comment.comment)

        // 수정 시에는 텍스트창 노출
        etInDialog.visibility = View.VISIBLE

        AlertDialog.Builder(requireContext())
            .setTitle("리뷰 수정")
            .setMessage("수정할 별점과 내용을 입력해 주세요.")
            .setView(dialogView)
            .setPositiveButton("수정") { _, _ ->
                val newRating = ratingBar.rating.toDouble()
                val newContent = etInDialog.text.toString().trim()
                val userId = ApplicationClass.sharedPreferencesUtil.getUser().id

                if (newContent.isEmpty()) {
                    Toast.makeText(requireContext(), "내용을 입력해 주세요.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val request = CommentCreateRequest(userId, newRating, newContent)
                registerComment(productId.toLong(), request)
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun registerComment(pId: Long, request: CommentCreateRequest) {
        api.registerComment(pId, request).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "리뷰가 처리되었습니다.", Toast.LENGTH_SHORT).show()
                    binding.etCreateComment.text.clear()
                    loadReviewsFromServer()
                } else {
                    Toast.makeText(requireContext(), "처리에 실패했습니다.", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(requireContext(), "통신 오류", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun loadReviewsFromServer() {
        api.getComments(productId.toLong()).enqueue(object : Callback<List<Comment>> {
            override fun onResponse(call: Call<List<Comment>>, response: Response<List<Comment>>) {
                if (response.isSuccessful) {
                    val list = response.body()
                    if (list != null) {
                        commentAdapter.replaceAll(list)
                        updateAverageRating(list)
                    }
                }
            }
            override fun onFailure(call: Call<List<Comment>>, t: Throwable) {}
        })
    }

    private fun updateAverageRating(list: List<Comment>) {
        if (list.isEmpty()) {
            binding.tvAverage.text = "0.0 점"
            binding.rbAverage.rating = 0.0f
            return
        }
        val avg = list.map { it.rating }.average()
        binding.tvAverage.text = String.format("%.1f 점", avg)
        binding.rbAverage.rating = avg.toFloat()
    }

    private fun confirmDelete(comment: Comment) {
        AlertDialog.Builder(requireContext())
            .setTitle("리뷰 삭제")
            .setMessage("정말 삭제하시겠습니까?")
            .setPositiveButton("삭제") { _, _ -> deleteReview(comment) }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun deleteReview(c: Comment) {
        api.deleteReview(c.id).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "삭제되었습니다.", Toast.LENGTH_SHORT).show()
                    loadReviewsFromServer()
                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {}
        })
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    override fun onDestroy() {
        mainActivity.hideBottomNav(false)
        super.onDestroy()
    }

    companion object {
        fun newInstance(key: String, value: Int): MenuDetailFragment {
            val fragment = MenuDetailFragment()
            val args = Bundle()
            args.putInt(key, value)
            fragment.arguments = args
            return fragment
        }
    }
}