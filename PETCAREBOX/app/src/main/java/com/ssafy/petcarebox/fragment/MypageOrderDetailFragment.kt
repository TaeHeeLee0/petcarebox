package com.ssafy.petcarebox.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.petcarebox.activity.MainActivity
import com.ssafy.petcarebox.adapter.MypageOrderDetailListAdapter
import com.ssafy.petcarebox.databinding.FragmentOrderDetailBinding
import com.ssafy.petcarebox.dto.OrderDetailResponse
import com.ssafy.petcarebox.network.RetrofitClient
import com.ssafy.petcarebox.util.CommonUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MypageOrderDetailFragment : Fragment() {

    private lateinit var mainActivity: MainActivity
    private var _binding: FragmentOrderDetailBinding? = null
    private val binding get() = _binding!!

    private var orderId: Int = -1
    private val dateFormat = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.KOREA)

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            orderId = it.getInt("orderId", -1)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (orderId != -1) {
            loadOrderDetail()
        } else {
            Toast.makeText(requireContext(), "주문 정보를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
        }
    }

    /** 서버에서 주문 상세 데이터를 가져옴 */
    private fun loadOrderDetail() {
        RetrofitClient.api.getOrderDetail(orderId).enqueue(object : Callback<OrderDetailResponse> {
            override fun onResponse(
                call: Call<OrderDetailResponse>,
                response: Response<OrderDetailResponse>
            ) {
                if (response.isSuccessful) {
                    response.body()?.let { updateUI(it) }
                } else {
                    Toast.makeText(requireContext(), "데이터 로드 실패", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<OrderDetailResponse>, t: Throwable) {
                Toast.makeText(requireContext(), "서버 연결 실패", Toast.LENGTH_SHORT).show()
            }
        })
    }

    /** 서버 데이터를 기반으로 UI 업데이트 */
    private fun updateUI(data: OrderDetailResponse) {
        // 수정된 경로: data.order 내부의 orderTime에 접근
        val time = data.order?.orderTime ?: 0

        val dateStr = if (time > 0) {
            dateFormat.format(Date(time))
        } else {
            "주문 일자 정보 없음"
        }
        binding.tvOrderDate.text = dateStr

        // 총 가격 계산 (기존 유지)
        val totalPrice = data.items.sumOf { it.unitPrice * it.quantity }
        binding.tvTotalPrice.text = "${CommonUtils.makeComma(totalPrice)}"

        // 리사이클러뷰 (기존 유지)
        val detailAdapter = MypageOrderDetailListAdapter(requireContext(), data.items)
        binding.recyclerViewOrderDetailList.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = detailAdapter
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        @JvmStatic
        fun newInstance(key: String, value: Int) =
            MypageOrderDetailFragment().apply {
                arguments = Bundle().apply {
                    putInt(key, value)
                }
            }
    }
}