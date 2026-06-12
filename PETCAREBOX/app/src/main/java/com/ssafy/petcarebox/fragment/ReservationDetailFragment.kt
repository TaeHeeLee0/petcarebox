//package com.ssafy.petcarebox.fragment
//
//import android.os.Bundle
//import android.view.View
//import android.widget.Toast
//import androidx.fragment.app.Fragment
//import androidx.recyclerview.widget.LinearLayoutManager
//import com.ssafy.petcarebox.ApplicationClass
//import com.ssafy.petcarebox.R
//import com.ssafy.petcarebox.databinding.FragmentReservationDetailBinding
//import com.ssafy.petcarebox.dto.ReservationDto
//import com.ssafy.petcarebox.dto.ReservationItemDto
//import com.ssafy.petcarebox.dto.UpdateReservationStatusRequest
//import com.ssafy.petcarebox.network.RetrofitClient
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//import java.text.SimpleDateFormat
//import java.util.Date
//import java.util.Locale
//
//class ReservationDetailFragment : Fragment(R.layout.fragment_reservation_detail) {
//
//    private var _binding: FragmentReservationDetailBinding? = null
//    private val binding get() = _binding!!
//
//    private lateinit var reservation: ReservationDto
//    private var storeName: String = "병원"
//
//    private lateinit var itemAdapter: ReservationItemAdapter
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//        _binding = FragmentReservationDetailBinding.bind(view)
//
//        reservation = requireArguments().getSerializable(ARG_RESV) as ReservationDto
//        storeName = requireArguments().getString(ARG_STORE_NAME) ?: "병원"
//
//        bindHeader()
////        initRecycler()
//        loadItems() // 병원예약이면 []가 정상일 수 있음
//
//        binding.btnCancel.setOnClickListener {
//            cancelReservation()
//        }
//    }
//
//    private fun bindHeader() {
//        binding.tvStoreName.text = storeName
////        binding.tvService.text = reservation.service
////        binding.tvStatus.text = reservation.status
//        binding.tvMemo.text = reservation.memo ?: "-"
//
//        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.KOREA)
//        binding.tvReservedAt.text = sdf.format(Date(reservation.reservedAt))
//    }
//
////    private fun initRecycler() {
////        itemAdapter = ReservationItemAdapter(emptyList())
////        binding.rvItems.apply {
////            layoutManager = LinearLayoutManager(requireContext())
////            adapter = itemAdapter
////        }
////    }
//
//    private fun loadItems() {
//        RetrofitClient.api.getReservationItems(reservation.id).enqueue(object : Callback<List<ReservationItemDto>> {
//            override fun onResponse(
//                call: Call<List<ReservationItemDto>>,
//                response: Response<List<ReservationItemDto>>
//            ) {
//                if (response.isSuccessful) {
//                    val list = response.body().orEmpty()
//                    itemAdapter.submitList(list)
////                    binding.tvItemEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
//                } else {
////                    binding.tvItemEmpty.visibility = View.VISIBLE
//                }
//            }
//
//            override fun onFailure(call: Call<List<ReservationItemDto>>, t: Throwable) {
////                binding.tvItemEmpty.visibility = View.VISIBLE
//            }
//        })
//    }
//
//    private fun cancelReservation() {
//        val userId = ApplicationClass.sharedPreferencesUtil.getUser().id
//        if (userId.isBlank()) {
//            Toast.makeText(requireContext(), "로그인이 필요합니다.", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        val req = UpdateReservationStatusRequest(
//            id = reservation.id,
//            status = "CANCELED"
//        )
//
//        RetrofitClient.api.updateReservationStatus(req).enqueue(object : Callback<Void> {
//            override fun onResponse(call: Call<Void>, response: Response<Void>) {
//                if (response.isSuccessful) {
//                    Toast.makeText(requireContext(), "예약 취소 완료", Toast.LENGTH_SHORT).show()
//                    parentFragmentManager.popBackStack() // 목록으로 돌아감
//                } else {
//                    Toast.makeText(requireContext(), "취소 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
//                }
//            }
//
//            override fun onFailure(call: Call<Void>, t: Throwable) {
//                Toast.makeText(requireContext(), "서버 통신 실패", Toast.LENGTH_SHORT).show()
//            }
//        })
//    }
//
//    override fun onDestroyView() {
//        super.onDestroyView()
//        _binding = null
//    }
//
//    companion object {
//        private const val ARG_RESV = "arg_resv"
//        private const val ARG_STORE_NAME = "arg_store_name"
//
//        fun newInstance(resv: ReservationDto, storeName: String): ReservationDetailFragment {
//            val f = ReservationDetailFragment()
//            val b = Bundle()
//            b.putSerializable(ARG_RESV, resv)
//            b.putString(ARG_STORE_NAME, storeName)
//            f.arguments = b
//            return f
//        }
//    }
//}

package com.ssafy.petcarebox.fragment

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.databinding.FragmentReservationDetailBinding
import com.ssafy.petcarebox.dto.ReservationDto
import com.ssafy.petcarebox.dto.UpdateReservationStatusRequest
import com.ssafy.petcarebox.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReservationDetailFragment : Fragment(R.layout.fragment_reservation_detail) {

    private var _binding: FragmentReservationDetailBinding? = null
    private val binding get() = _binding!!

    private var reservationId: Long = -1L
    private var storeName: String = ""
    private var reservedAt: Long = 0L
    private var memo: String? = null
    private var status: String = "BOOKED" // 버튼 표시 판단용(화면에는 안 보여줌)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentReservationDetailBinding.bind(view)

        reservationId = arguments?.getLong(ARG_ID) ?: -1L
        storeName = arguments?.getString(ARG_STORE_NAME).orEmpty()
        reservedAt = arguments?.getLong(ARG_RESERVED_AT) ?: 0L
        memo = arguments?.getString(ARG_MEMO)
        status = arguments?.getString(ARG_STATUS) ?: "BOOKED"

        // ✅ 병원명
        binding.tvStoreName.text = storeName

        // ✅ 날짜(라벨은 XML에 "날짜"로 고정되어 있으니 값만 세팅)
        binding.tvReservedAt.text = formatMillis(reservedAt)

        // ✅ 증상/특이사항
        binding.tvMemo.text = memo?.takeIf { it.isNotBlank() } ?: "-"

        // ✅ BOOKED가 아니면 취소 버튼 숨김(원하면 이 부분 제거해도 됨)
        binding.btnCancel.visibility = if (status == "BOOKED") View.VISIBLE else View.GONE

        binding.btnCancel.setOnClickListener {
            cancelReservation()
        }
    }

    private fun cancelReservation() {
        if (reservationId <= 0) {
            Toast.makeText(requireContext(), "예약 정보가 올바르지 않습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        // 서버에 상태 변경 요청: BOOKED -> CANCELED
        val req = UpdateReservationStatusRequest(
            id = reservationId,
            status = "CANCELED"
        )

        RetrofitClient.api.updateReservationStatus(req).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "예약이 취소되었습니다.", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack() // 이전 화면(예약 목록)으로
                } else {
                    Toast.makeText(requireContext(), "취소 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(requireContext(), "서버 통신 실패", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun formatMillis(ms: Long): String {
        if (ms <= 0) return "-"
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.KOREA)
        return sdf.format(Date(ms))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_ID = "arg_reservation_id"
        private const val ARG_STORE_NAME = "arg_store_name"
        private const val ARG_RESERVED_AT = "arg_reserved_at"
        private const val ARG_MEMO = "arg_memo"
        private const val ARG_STATUS = "arg_status"

        // ✅ Serializable/Parcelable 없이 필요한 값만 Bundle로 전달
        fun newInstance(resv: ReservationDto, storeName: String): ReservationDetailFragment {
            val f = ReservationDetailFragment()
            val b = Bundle()
            b.putLong(ARG_ID, resv.id)
            b.putString(ARG_STORE_NAME, storeName)
            b.putLong(ARG_RESERVED_AT, resv.reservedAt)
            b.putString(ARG_MEMO, resv.memo)
            b.putString(ARG_STATUS, resv.status)
            f.arguments = b
            return f
        }
    }
}
