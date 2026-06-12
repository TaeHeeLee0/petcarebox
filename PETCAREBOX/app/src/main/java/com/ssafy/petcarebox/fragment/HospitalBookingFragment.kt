//package com.ssafy.petcarebox.fragment
//
//import android.content.Context
//import android.os.Bundle
//import android.util.Log
//import android.view.View
//import android.widget.Toast
//import androidx.fragment.app.Fragment
//import androidx.recyclerview.widget.LinearLayoutManager
//import com.ssafy.petcarebox.ApplicationClass
//import com.ssafy.petcarebox.R
//import com.ssafy.petcarebox.activity.MainActivity
//import com.ssafy.petcarebox.adapter.HospitalListAdapter
//import com.ssafy.petcarebox.adapter.MyBookingAdapter
//import com.ssafy.petcarebox.databinding.FragmentHospitalBookingBinding
//import com.ssafy.petcarebox.dto.ReservationDto
//import com.ssafy.petcarebox.dto.Store
//import com.ssafy.petcarebox.network.RetrofitClient
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class HospitalBookingFragment : Fragment(R.layout.fragment_hospital_booking) {
//
//    private var _binding: FragmentHospitalBookingBinding? = null
//    private val binding get() = _binding!!
//
//    private lateinit var mainActivity: MainActivity
//
//    private val hospitals = mutableListOf<Store>()
//    private val myBookings = mutableListOf<Pair<ReservationDto, String>>()
//
//    private lateinit var hospitalAdapter: HospitalListAdapter
//    private lateinit var myBookingAdapter: MyBookingAdapter
//
//    override fun onAttach(context: Context) {
//        super.onAttach(context)
//        mainActivity = context as MainActivity
//    }
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//        _binding = FragmentHospitalBookingBinding.bind(view)
//
//        initRecycler()
//        loadHospitals()
//        loadMyBookings()
//    }
//
//    override fun onResume() {
//        super.onResume()
//        loadMyBookings()
//    }
//
//    private fun initRecycler() {
//        // ✅ 상단: 예약 현황(가로)
//        myBookingAdapter = MyBookingAdapter(myBookings) { resv, storeName ->
//            parentFragmentManager.beginTransaction()
//                .replace(R.id.frame_layout_main, ReservationDetailFragment.newInstance(resv, storeName))
//                .addToBackStack(null)
//                .commit()
//        }
//
//        // 🔥 이게 빠져서 "나의 예약 현황"이 안 떴던 거임
//        binding.rvMyBookings.apply {
//            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
//            adapter = myBookingAdapter
//        }
//
//        // ✅ 하단: 병원 리스트(세로)
//        hospitalAdapter = HospitalListAdapter(hospitals) { store ->
//            parentFragmentManager.beginTransaction()
//                .replace(R.id.frame_layout_main, BookingDetailFragment.newInstance(store))
//                .addToBackStack(null)
//                .commit()
//        }
//
//        binding.rvHospitals.apply {
//            layoutManager = LinearLayoutManager(requireContext())
//            adapter = hospitalAdapter
//        }
//    }
//
//    private fun loadHospitals() {
//        RetrofitClient.api.getStores().enqueue(object : Callback<List<Store>> {
//            override fun onResponse(call: Call<List<Store>>, response: Response<List<Store>>) {
//                if (!response.isSuccessful) {
//                    Toast.makeText(requireContext(), "병원 목록 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
//                    return
//                }
//                val list = response.body().orEmpty().filter { it.type == "HOSPITAL" }
//                Log.d("HospitalBooking", "hospitals size=${list.size}")
//                hospitalAdapter.submitList(list)
//            }
//
//            override fun onFailure(call: Call<List<Store>>, t: Throwable) {
//                Toast.makeText(requireContext(), "서버 통신 실패", Toast.LENGTH_SHORT).show()
//            }
//        })
//    }
//
//    private fun loadMyBookings() {
//        val userId = ApplicationClass.sharedPreferencesUtil.getUser().id
//        if (userId.isBlank()) {
//            Log.d("HospitalBooking", "userId blank -> skip")
//            return
//        }
//
//        Log.d("HospitalBooking", "getReservations userId=$userId")
//
//        RetrofitClient.api.getReservations(userId).enqueue(object : Callback<List<ReservationDto>> {
//            override fun onResponse(call: Call<List<ReservationDto>>, response: Response<List<ReservationDto>>) {
//                if (!response.isSuccessful) {
//                    Toast.makeText(requireContext(), "예약 조회 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
//                    Log.d("HospitalBooking", "getReservations failed code=${response.code()}")
//                    return
//                }
//
//                val all = response.body().orEmpty()
//                Log.d("HospitalBooking", "reservations all size=${all.size}")
//
//                val bookedHosp = all
//                    .filter { it.service == "HOSPITAL_BOOKING" && it.status == "BOOKED" }
//                    .sortedByDescending { it.id }
//
//                Log.d("HospitalBooking", "booked hospital size=${bookedHosp.size}")
//
//                // 예약이 없으면 비우기
//                if (bookedHosp.isEmpty()) {
//                    myBookingAdapter.submitList(emptyList())
//                    return
//                }
//
//                // storeId -> 병원명 매핑
//                RetrofitClient.api.getStores().enqueue(object : Callback<List<Store>> {
//                    override fun onResponse(call: Call<List<Store>>, res2: Response<List<Store>>) {
//                        val stores = res2.body().orEmpty()
//                        val map = stores.associateBy({ it.id.toLong() }, { it.name })
//
//                        val uiList = bookedHosp.map { it to (map[it.storeId] ?: "병원") }
//                        Log.d("HospitalBooking", "uiList size=${uiList.size}, first=${uiList.firstOrNull()}")
//
//                        myBookingAdapter.submitList(uiList)
//                    }
//
//                    override fun onFailure(call: Call<List<Store>>, t: Throwable) {
//                        val uiList = bookedHosp.map { it to "병원" }
//                        myBookingAdapter.submitList(uiList)
//                    }
//                })
//            }
//
//            override fun onFailure(call: Call<List<ReservationDto>>, t: Throwable) {
//                Toast.makeText(requireContext(), "서버 통신 실패", Toast.LENGTH_SHORT).show()
//                Log.d("HospitalBooking", "getReservations onFailure: ${t.message}", t)
//            }
//        })
//    }
//
//    override fun onDestroyView() {
//        super.onDestroyView()
//        _binding = null
//    }
//}


package com.ssafy.petcarebox.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.activity.MainActivity
import com.ssafy.petcarebox.adapter.HospitalListAdapter
import com.ssafy.petcarebox.adapter.MyBookingAdapter
import com.ssafy.petcarebox.databinding.FragmentHospitalBookingBinding
import com.ssafy.petcarebox.dto.ReservationDto
import com.ssafy.petcarebox.dto.Store
import com.ssafy.petcarebox.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HospitalBookingFragment : Fragment(R.layout.fragment_hospital_booking) {

    private var _binding: FragmentHospitalBookingBinding? = null
    private val binding get() = _binding!!

    private lateinit var mainActivity: MainActivity

    private val hospitals = mutableListOf<Store>()
    private val myBookings = mutableListOf<Pair<ReservationDto, String>>() // (예약, 병원명)

    private lateinit var hospitalAdapter: HospitalListAdapter
    private lateinit var myBookingAdapter: MyBookingAdapter

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHospitalBookingBinding.bind(view)

        initRecycler()
        loadHospitals()
        loadMyBookings()
    }

    override fun onResume() {
        super.onResume()
        loadMyBookings() // 예약 완료 후 돌아오면 갱신
    }

    private fun initRecycler() {
        // ✅ 상단: 나의 예약 현황(가로) - 여기 연결이 빠져있어서 안뜬거임!
        myBookingAdapter = MyBookingAdapter(myBookings) { resv, storeName ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.frame_layout_main, ReservationDetailFragment.newInstance(resv, storeName))
                .addToBackStack(null)
                .commit()
        }

        binding.rvMyBookings.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = myBookingAdapter
        }

        // ✅ 하단: 병원 리스트(세로)
        hospitalAdapter = HospitalListAdapter(hospitals) { store ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.frame_layout_main, BookingDetailFragment.newInstance(store))
                .addToBackStack(null)
                .commit()
        }

        binding.rvHospitals.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = hospitalAdapter
        }
    }

    private fun loadHospitals() {
        RetrofitClient.api.getStores().enqueue(object : Callback<List<Store>> {
            override fun onResponse(call: Call<List<Store>>, response: Response<List<Store>>) {
                if (!response.isSuccessful) {
                    Toast.makeText(requireContext(), "병원 목록 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
                    return
                }
                val list = response.body().orEmpty().filter { it.type == "HOSPITAL" }
                Log.d("HB", "병원 목록 size=${list.size}")
                hospitalAdapter.submitList(list)
            }

            override fun onFailure(call: Call<List<Store>>, t: Throwable) {
                Toast.makeText(requireContext(), "서버 통신 실패", Toast.LENGTH_SHORT).show()
                Log.e("HB", "병원 목록 실패", t)
            }
        })
    }

    private fun loadMyBookings() {
        val userId = ApplicationClass.sharedPreferencesUtil.getUser().id
        if (userId.isBlank()) return

        Log.d("HB", "예약 조회 시작 userId=$userId")

        RetrofitClient.api.getReservations(userId).enqueue(object : Callback<List<ReservationDto>> {
            override fun onResponse(call: Call<List<ReservationDto>>, response: Response<List<ReservationDto>>) {
                if (!response.isSuccessful) {
                    Toast.makeText(requireContext(), "예약 조회 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
                    Log.d("HB", "예약 조회 실패 code=${response.code()}")
                    return
                }

                val all = response.body().orEmpty()
                Log.d("HB", "예약 전체 size=${all.size}")

                val bookedHosp = all
                    .filter { it.service == "HOSPITAL_BOOKING" && it.status == "BOOKED" }
                    .sortedByDescending { it.id }

                Log.d("HB", "병원예약(BOOKED) size=${bookedHosp.size}")

                // 병원명 매핑
                RetrofitClient.api.getStores().enqueue(object : Callback<List<Store>> {
                    override fun onResponse(call: Call<List<Store>>, res2: Response<List<Store>>) {
                        val stores = res2.body().orEmpty()
                        val map = stores.associateBy({ it.id.toLong() }, { it.name })

                        val uiList = bookedHosp.map { it to (map[it.storeId] ?: "병원") }

                        Log.d("HB", "상단 예약 uiList size=${uiList.size}")
                        myBookingAdapter.submitList(uiList)

                        // 🔥 혹시 어댑터 submitList가 내부적으로 notify를 안 하면 이거 필요
                        // myBookingAdapter.notifyDataSetChanged()
                    }

                    override fun onFailure(call: Call<List<Store>>, t: Throwable) {
                        val uiList = bookedHosp.map { it to "병원" }
                        Log.d("HB", "상단 예약 uiList(store fail) size=${uiList.size}")
                        myBookingAdapter.submitList(uiList)
                        Log.e("HB", "getStores 실패", t)
                    }
                })
            }

            override fun onFailure(call: Call<List<ReservationDto>>, t: Throwable) {
                Toast.makeText(requireContext(), "서버 통신 실패", Toast.LENGTH_SHORT).show()
                Log.e("HB", "예약 조회 실패", t)
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
