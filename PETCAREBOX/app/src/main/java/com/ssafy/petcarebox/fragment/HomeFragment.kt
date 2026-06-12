package com.ssafy.petcarebox.fragment

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.activity.MainActivity
import com.ssafy.petcarebox.activity.NfcActivity
import com.ssafy.petcarebox.adapter.LatestOrderAdapter
import com.ssafy.petcarebox.adapter.NoticeAdapter
import com.ssafy.petcarebox.databinding.FragmentHomeBinding
import com.ssafy.petcarebox.dto.OrderDetailResponse
import com.ssafy.petcarebox.dto.UserOrderDetail
import com.ssafy.petcarebox.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeFragment : Fragment() {

    companion object {
        // ✅ FCM 서비스가 알림 저장 후 이 액션으로 브로드캐스트를 날리면, 홈이 갱신됨
        const val ACTION_NOTICE_UPDATED = "com.ssafy.petcarebox.ACTION_NOTICE_UPDATED"
        private const val TAG = "HomeFragment_싸피"
    }

    private lateinit var mainActivity: MainActivity
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // 알림판 데이터 & 어댑터
    private val noticeList: MutableList<String> = mutableListOf()
    private lateinit var noticeAdapter: NoticeAdapter

    // 최근 주문 데이터 & 어댑터
    private val latestOrderList = mutableListOf<UserOrderDetail>()
    private lateinit var latestOrderAdapter: LatestOrderAdapter

    // ✅ 알림 갱신 브로드캐스트 수신기 (앱이 켜져있을 때 실시간 반영)
    private val noticeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_NOTICE_UPDATED) {
                Log.d(TAG, "브로드캐스트 수신: 알림판 갱신 시도")
                reloadNoticeFromPref()
            }
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()               // 1) 상단 문구 (OOO 보호자님)
        initNoticeAdapter()      // 2) 알림판 초기화
        initLatestOrderAdapter() // 3) 최근 주문 초기화
        getLatestOrderList()     // 4) 서버 데이터 로드
        initNfcCheckInButton()   // 5) NFC 버튼

        // 챗봇 버튼
        binding.fabChat.setOnClickListener {
            mainActivity.openChatBot()
        }
    }

    override fun onStart() {
        super.onStart()
        // ✅ 화면이 보일 때 브로드캐스트 등록
        val filter = IntentFilter(ACTION_NOTICE_UPDATED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.registerReceiver(
                requireContext(),
                noticeReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        } else {
            requireContext().registerReceiver(noticeReceiver, filter)
        }

        // ✅ 화면에 돌아올 때마다 알림판 최신화 (푸시 받고 앱 켰을 때 대비)
        reloadNoticeFromPref()
    }

    override fun onStop() {
        super.onStop()
        // ✅ 화면 안 보이면 브로드캐스트 해제 (메모리 누수 방지)
        try {
            requireContext().unregisterReceiver(noticeReceiver)
        } catch (_: Exception) {
            // 이미 해제된 경우 예외 무시
        }
    }

    /** 유저/펫 이름 표시 */
    private fun initView() {
        val user = ApplicationClass.sharedPreferencesUtil.getUser()
        binding.textUserName.text = if (!user.petName.isNullOrEmpty()) {
            "${user.petName} 보호자님"
        } else {
            "${user.name} 보호자님"
        }
    }

    /** 알림판 어댑터 초기화 */
    private fun initNoticeAdapter() {
        // 처음엔 빈 리스트로 시작하고 onStart에서 채움
        noticeAdapter = NoticeAdapter(noticeList) { position ->
            // 삭제 버튼 클릭 시 동작
            noticeList.removeAt(position)
            noticeAdapter.notifyItemRemoved(position)
            // 삭제된 상태를 다시 저장 (영구 반영)
            ApplicationClass.sharedPreferencesUtil.setNotice(noticeList)
            updateNoticeEmptyUi()
        }

        binding.recyclerViewNotice.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = noticeAdapter
        }
    }

    /** ✅ SharedPreferences에서 알림 다시 읽어서 UI 갱신 */
    private fun reloadNoticeFromPref() {
        val newList = ApplicationClass.sharedPreferencesUtil.getNotice() // 저장된 리스트 가져오기

        noticeList.clear()
        noticeList.addAll(newList)
        noticeAdapter.notifyDataSetChanged()

        updateNoticeEmptyUi() // "알림이 없습니다" 표시 여부 갱신
    }

    /** 알림 없을 때 UI 처리 */
    private fun updateNoticeEmptyUi() {
        if (noticeList.isEmpty()) {
            binding.textNoticeEmpty.visibility = View.VISIBLE
            binding.recyclerViewNotice.visibility = View.GONE
        } else {
            binding.textNoticeEmpty.visibility = View.GONE
            binding.recyclerViewNotice.visibility = View.VISIBLE
        }
    }

    /** 최근 주문 어댑터 설정 */
    private fun initLatestOrderAdapter() {
        latestOrderAdapter = LatestOrderAdapter(requireContext(), latestOrderList)

        latestOrderAdapter.setItemClickListener(object : LatestOrderAdapter.ItemClickListener {
            override fun onClick(view: View, position: Int, orderId: Int) {
                // 주문 상세 화면으로 이동 (탭 인덱스 2는 마이페이지 등 상황에 맞게)
                mainActivity.openFragment(2, "orderId", orderId)
            }

            override fun onReorderClick(orderId: Int) {
                // 재주문 로직 실행
                reorderFromServer(orderId)
            }
        })

        binding.recyclerViewLatestOrder.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = latestOrderAdapter
        }
    }

    /** 서버에서 최근 주문 내역 가져오기 */
    private fun getLatestOrderList() {
        val userId = ApplicationClass.sharedPreferencesUtil.getUser().id

        // ✅ [수정] ApplicationApi에 정의된 이름은 getOrders 입니다. (getOrderList -> getOrders)
        RetrofitClient.api.getOrders(userId).enqueue(object : Callback<List<UserOrderDetail>> {
            override fun onResponse(
                call: Call<List<UserOrderDetail>>,
                response: Response<List<UserOrderDetail>>
            ) {
                if (response.isSuccessful) {
                    val list = response.body() ?: emptyList()
                    latestOrderList.clear()
                    latestOrderList.addAll(list)
                    latestOrderAdapter.notifyDataSetChanged()
                }
            }

            override fun onFailure(call: Call<List<UserOrderDetail>>, t: Throwable) {
                Log.e(TAG, "최근 주문 내역 조회 실패", t)
            }
        })
    }

    /** 서버에서 상세 정보 받아와 장바구니 담기 (재주문) */
    private fun reorderFromServer(orderId: Int) {
        RetrofitClient.api.getOrderDetail(orderId).enqueue(object : Callback<OrderDetailResponse> {
            override fun onResponse(
                call: Call<OrderDetailResponse>,
                response: Response<OrderDetailResponse>
            ) {
                if (response.isSuccessful) {
                    val details = response.body()?.items

                    if (!details.isNullOrEmpty()) {
                        mainActivity.addOrderDetailsToShoppingList(details)
                        Toast.makeText(requireContext(), "장바구니에 담았습니다.", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "상품 정보를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(requireContext(), "재주문 정보를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<OrderDetailResponse>, t: Throwable) {
                Toast.makeText(requireContext(), "서버 연결 실패", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun initNfcCheckInButton() {
        binding.btnNfcCheckIn.setOnClickListener {
            startActivity(Intent(requireContext(), NfcActivity::class.java))
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}