package com.ssafy.petcarebox.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.activity.LoginActivity
import com.ssafy.petcarebox.activity.MainActivity
import com.ssafy.petcarebox.adapter.MypageOrderListAdapter
import com.ssafy.petcarebox.databinding.FragmentMypageBinding
import com.ssafy.petcarebox.dto.UserOrderDetail
import com.ssafy.petcarebox.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MypageFragment : Fragment() {

    private lateinit var mainActivity: MainActivity
    private var _binding: FragmentMypageBinding? = null
    private val binding get() = _binding!!

    private val orderList = ArrayList<UserOrderDetail>()
    private lateinit var mypageOrderListAdapter: MypageOrderListAdapter

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMypageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initListener()
        initAdapter()

        refreshUserInfo()
        loadOrderList()
    }

    /** 1. 사용자 등급 및 기본 뷰 설정 */
    private fun initView() {
        val user = ApplicationClass.sharedPreferencesUtil.getUser()

        binding.textUserName.text = if (!user.petName.isNullOrEmpty()) {
            "${user.petName} 보호자님"
        } else {
            "${user.name} 보호자님"
        }

        updateGradeUI(user.stamps)
    }

    override fun onResume() {
        super.onResume()
        refreshUserInfo()
        loadOrderList()
    }

    /** 2. 서버로부터 최신 사용자 데이터 수신 */
    private fun refreshUserInfo() {
        val currentUser = ApplicationClass.sharedPreferencesUtil.getUser()
        if (currentUser.id == "") return

        val loginRequest = com.ssafy.petcarebox.dto.LoginRequest(currentUser.id, currentUser.pass)

        RetrofitClient.api.login(loginRequest).enqueue(object : Callback<com.ssafy.petcarebox.dto.LoginResponse> {
            override fun onResponse(
                call: Call<com.ssafy.petcarebox.dto.LoginResponse>,
                response: Response<com.ssafy.petcarebox.dto.LoginResponse>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val res = response.body()!!

                    val updatedUser = com.ssafy.petcarebox.dto.User(
                        id = res.id,
                        name = res.name,
                        pass = currentUser.pass,
                        stamps = res.stamps,
                        petName = res.petName ?: "",
                        petType = res.petType ?: "dog"
                    )
                    ApplicationClass.sharedPreferencesUtil.setUser(updatedUser)

                    initView()
                }
            }

            override fun onFailure(call: Call<com.ssafy.petcarebox.dto.LoginResponse>, t: Throwable) {
                // 필요 시 작성
            }
        })
    }

    /** 3. 스탬프 수에 따른 등급 및 프로그레스바 로직 */
    private fun updateGradeUI(stamps: Int) {
        // 등급 이름, 다음 목표(maxProgress) 설정
        val (gradeName, maxProgress) = when {
            stamps >= 100 -> "🏆 펫 마스터" to stamps // 만렙이면 꽉 차게
            stamps >= 60 -> "💖 러블리 집사" to 100
            stamps >= 30 -> "🍀 프로 집사" to 60
            stamps >= 10 -> "🌱 새싹 집사" to 30
            else -> "🥚 예비 집사" to 10
        }

        binding.textUserLevel.text = gradeName

        // 등급 텍스트 색상 변경
        when {
            stamps >= 100 -> binding.textUserLevel.setTextColor(resources.getColor(R.color.ui_primary, null))
            else -> binding.textUserLevel.setTextColor(resources.getColor(R.color.ui_text_primary, null))
        }

        // 프로그레스바 설정
        binding.proBarUserLevel.max = maxProgress
        binding.proBarUserLevel.progress = stamps

        // ✅ [추가] 남은 스탬프 개수 계산 및 표시
        if (stamps >= 100) {
            binding.textRemainingStamps.text = "(최고 등급 달성!)"
            binding.textRemainingStamps.setTextColor(resources.getColor(R.color.ui_primary, null))
        } else {
            val remaining = maxProgress - stamps
            binding.textRemainingStamps.text = "(다음 등급까지 ${remaining}개)"
            binding.textRemainingStamps.setTextColor(resources.getColor(R.color.ui_text_secondary, null))
        }
    }

    private fun loadOrderList() {
        val user = ApplicationClass.sharedPreferencesUtil.getUser()
        RetrofitClient.api.getOrders(user.id).enqueue(object : Callback<List<UserOrderDetail>> {
            override fun onResponse(call: Call<List<UserOrderDetail>>, response: Response<List<UserOrderDetail>>) {
                if (response.isSuccessful) {
                    orderList.clear()
                    response.body()?.let { orderList.addAll(it) }
                    mypageOrderListAdapter.notifyDataSetChanged()
                }
            }

            override fun onFailure(call: Call<List<UserOrderDetail>>, t: Throwable) {
                Toast.makeText(requireContext(), "주문 내역 로드 실패", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun initAdapter() {
        mypageOrderListAdapter = MypageOrderListAdapter(requireContext(), orderList)
        mypageOrderListAdapter.setItemClickListener(object : MypageOrderListAdapter.ItemClickListener {
            override fun onClick(view: View, position: Int, orderId: Int) {
                mainActivity.openFragment(2, "orderId", orderId)
            }
        })

        binding.recyclerViewOrder.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = mypageOrderListAdapter
        }
    }

    private fun initListener() {
        // ✅ 기존: 내 반려동물
        binding.btnMyPets.setOnClickListener {
            mainActivity.openFragment(6)
        }

        // ✅ 신규: 병원 예약 버튼
        // ⚠️ openFragment 인덱스는 MainActivity에서 HospitalBookingFragment로 연결되도록 추가해야 함
        binding.btnHospitalBooking.setOnClickListener {
            mainActivity.openFragment(7) // <-- 여기 7은 예시. MainActivity에서 매핑 필요
        }

        binding.btnAiCarePlan.setOnClickListener {
            // 8번 인덱스로 이동 (AiPlanFragment)
            mainActivity.openFragment(8)
        }

        binding.logout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("로그아웃")
                .setMessage("정말 로그아웃 하시겠습니까?")
                .setPositiveButton("확인") { _, _ ->
                    ApplicationClass.sharedPreferencesUtil.deleteUser()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("취소", null)
                .show()
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
