package com.ssafy.petcarebox.fragment

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.databinding.FragmentBookingDetailBinding
import com.ssafy.petcarebox.dto.CreateReservationRequest
import com.ssafy.petcarebox.dto.CreateReservationResponse
import com.ssafy.petcarebox.dto.Store
import com.ssafy.petcarebox.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar

class BookingDetailFragment : Fragment(R.layout.fragment_booking_detail) {

    private var _binding: FragmentBookingDetailBinding? = null
    private val binding get() = _binding!!

    private var storeId: Long = -1
    private var storeName: String = ""
    private var openTime: String = "10:00"
    private var closeTime: String = "20:00"

    private var selectedDateMillis: Long = System.currentTimeMillis()
    private var selectedTime: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentBookingDetailBinding.bind(view)

        storeId = arguments?.getLong(ARG_STORE_ID) ?: -1
        storeName = arguments?.getString(ARG_STORE_NAME).orEmpty()
        openTime = arguments?.getString(ARG_OPEN_TIME) ?: "10:00"
        closeTime = arguments?.getString(ARG_CLOSE_TIME) ?: "20:00"

        binding.tvStoreName.text = storeName
        binding.tvStoreHours.text = "영업시간: $openTime ~ $closeTime"

        // 날짜 선택
        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val cal = Calendar.getInstance()
            cal.set(year, month, dayOfMonth, 0, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
            selectedDateMillis = cal.timeInMillis
        }

        // 시간 슬롯 생성
        val times = buildTimeSlots(openTime, closeTime)
        val timeAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            times
        )
        binding.spTime.adapter = timeAdapter

        selectedTime = times.firstOrNull()

        binding.spTime.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedTime = times.getOrNull(position)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    selectedTime = null
                }
            }

        binding.btnSubmit.setOnClickListener {
            Log.d("RESV", "btnSubmit clicked")   // ✅ 이거 찍혀야 함
            submitBooking()
        }
    }

//    private fun submitBooking() {
//        val userId = ApplicationClass.sharedPreferencesUtil.getUser().id
//
//        Log.d("RESV", "submitBooking() called userId=$userId storeId=$storeId selectedDateMillis=$selectedDateMillis selectedTime=$selectedTime")
//        Log.d("HB", "submitBooking() 들어옴 storeId=$storeId date=$selectedDateMillis time=$selectedTime")
//
//
//        if (userId.isBlank()) {
//            Toast.makeText(requireContext(), "로그인이 필요합니다.", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        val timeStr = selectedTime
//        if (timeStr.isNullOrBlank()) {
//            Toast.makeText(requireContext(), "예약 시간을 선택하세요.", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        val minutes = toMinutes(timeStr)
//        if (minutes == null) {
//            Toast.makeText(requireContext(), "잘못된 시간 형식입니다.", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        val reservedAt = selectedDateMillis + minutes * 60_000L
//        val memo = binding.etMemo.text.toString().trim()
//
//        val req = CreateReservationRequest(
//            userId = userId,
//            storeId = storeId,
//            service = "HOSPITAL_BOOKING",
//            reservedAt = reservedAt,
//            memo = memo
//        )
//
//        RetrofitClient.api.createReservation(req)
//            .enqueue(object : Callback<CreateReservationResponse> {
//                override fun onResponse(
//                    call: Call<CreateReservationResponse>,
//                    response: Response<CreateReservationResponse>
//                ) {
//                    if (response.isSuccessful) {
//                        Toast.makeText(requireContext(), "예약 완료!", Toast.LENGTH_SHORT).show()
//                        parentFragmentManager.popBackStack()
//                    } else {
//                        Toast.makeText(
//                            requireContext(),
//                            "예약 실패: ${response.code()}",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    }
//                }
//
//                override fun onFailure(call: Call<CreateReservationResponse>, t: Throwable) {
//                    Toast.makeText(requireContext(), "서버 통신 실패", Toast.LENGTH_SHORT).show()
//                }
//            })
//    }
private fun submitBooking() {
    val userId = ApplicationClass.sharedPreferencesUtil.getUser().id

    // 1) 함수 진입 로그 (이게 안 찍히면 버튼 클릭이 submitBooking으로 안 들어오는 거)
    Log.d("HB", "submitBooking() 들어옴 userId=$userId storeId=$storeId date=$selectedDateMillis time=$selectedTime")

    if (userId.isBlank()) {
        Toast.makeText(requireContext(), "로그인이 필요합니다.", Toast.LENGTH_SHORT).show()
        return
    }

    // ✅ 날짜 선택 안 했을 때 바로 막기 (이거 안 하면 reservedAt이 이상해질 수 있음)
    // selectedDateMillis가 Long? 인 경우:
    if (selectedDateMillis == null || selectedDateMillis == 0L) {
        Toast.makeText(requireContext(), "예약 날짜를 선택하세요.", Toast.LENGTH_SHORT).show()
        return
    }

    val timeStr = selectedTime
    if (timeStr.isNullOrBlank()) {
        Toast.makeText(requireContext(), "예약 시간을 선택하세요.", Toast.LENGTH_SHORT).show()
        return
    }

    val minutes = toMinutes(timeStr)
    if (minutes == null) {
        Toast.makeText(requireContext(), "잘못된 시간 형식입니다.", Toast.LENGTH_SHORT).show()
        return
    }

    val reservedAt = selectedDateMillis!! + minutes * 60_000L
    val memo = binding.etMemo.text.toString().trim()

    val req = CreateReservationRequest(
        userId = userId,
        storeId = storeId,
        service = "HOSPITAL_BOOKING",
        reservedAt = reservedAt,
        memo = memo
    )

    // 2) POST 직전 로그 (이게 찍히는데도 POST가 OkHttp에 안 보이면 Retrofit/인터셉터 문제)
    Log.d("HB", "POST 직전 /api/v1/reservations req=$req")

    RetrofitClient.api.createReservation(req)
        .enqueue(object : Callback<CreateReservationResponse> {
            override fun onResponse(
                call: Call<CreateReservationResponse>,
                response: Response<CreateReservationResponse>
            ) {
                // 3) 응답 로그 (성공/실패 코드 + 에러바디)
                Log.d(
                    "HB",
                    "POST onResponse code=${response.code()} body=${response.body()} err=${response.errorBody()?.string()}"
                )

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "예약 완료!", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "예약 실패: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<CreateReservationResponse>, t: Throwable) {
                // 4) 실패 로그
                Log.e("HB", "POST onFailure", t)
                Toast.makeText(requireContext(), "서버 통신 실패", Toast.LENGTH_SHORT).show()
            }
        })
}


    // ---------- 시간 관련 유틸 ----------

    private fun buildTimeSlots(open: String, close: String): List<String> {
        val o = toMinutes(open) ?: return emptyList()
        val c = toMinutes(close) ?: return emptyList()
        if (o >= c) return emptyList()

        val list = mutableListOf<String>()
        var cur = o
        while (cur < c) {
            list.add(String.format("%02d:%02d", cur / 60, cur % 60))
            cur += 30
        }
        return list
    }

    private fun toMinutes(hhmm: String): Int? {
        val sp = hhmm.split(":")
        if (sp.size != 2) return null
        val h = sp[0].toIntOrNull() ?: return null
        val m = sp[1].toIntOrNull() ?: return null
        return h * 60 + m
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_STORE_ID = "store_id"
        private const val ARG_STORE_NAME = "store_name"
        private const val ARG_OPEN_TIME = "open_time"
        private const val ARG_CLOSE_TIME = "close_time"

        fun newInstance(store: com.ssafy.petcarebox.dto.Store): BookingDetailFragment {
            val fragment = BookingDetailFragment()
            val args = Bundle()

            args.putLong(ARG_STORE_ID, store.id.toLong()) // ✅ 여기 수정
            args.putString(ARG_STORE_NAME, store.name)
            args.putString(ARG_OPEN_TIME, store.openTime)
            args.putString(ARG_CLOSE_TIME, store.closeTime)

            fragment.arguments = args
            return fragment
        }
    }

}
