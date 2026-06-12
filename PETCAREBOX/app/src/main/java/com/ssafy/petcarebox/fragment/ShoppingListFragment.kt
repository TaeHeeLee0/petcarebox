//package com.ssafy.petcarebox.fragment
//
//import android.Manifest
//import android.content.Context
//import android.content.pm.PackageManager
//import android.content.res.ColorStateList
//import android.graphics.Color
//import android.location.Location
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.Toast
//import androidx.core.content.ContextCompat
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
//import androidx.core.view.updatePadding
//import androidx.fragment.app.Fragment
//import androidx.recyclerview.widget.LinearLayoutManager
//import com.google.android.gms.location.FusedLocationProviderClient
//import com.google.android.gms.location.LocationServices
//import com.google.android.gms.location.Priority
//import com.google.android.gms.tasks.CancellationTokenSource
//import com.ssafy.petcarebox.ApplicationClass
//import com.ssafy.petcarebox.R
//import com.ssafy.petcarebox.activity.MainActivity
//import com.ssafy.petcarebox.adapter.ShoppingListAdapter
//import com.ssafy.petcarebox.databinding.FragmentShoppingListBinding
//import com.ssafy.petcarebox.dto.CreateOrderRequest
//import com.ssafy.petcarebox.dto.CreateOrderResponse
//import com.ssafy.petcarebox.dto.CreateReservationRequest
//import com.ssafy.petcarebox.dto.CreateReservationResponse
//import com.ssafy.petcarebox.dto.OrderItem
//import com.ssafy.petcarebox.network.RetrofitClient
//import com.ssafy.petcarebox.util.CommonUtils
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class ShoppingListFragment : Fragment() {
//
//    private lateinit var shoppingListAdapter: ShoppingListAdapter
//    private lateinit var mainActivity: MainActivity
//
//    private var _binding: FragmentShoppingListBinding? = null
//    private val binding get() = _binding!!
//
//    /**
//     * ✅ true = 매장(픽업) 선택
//     * ✅ false = T-OUT(테이크아웃) 선택
//     *
//     * 첫 화면은 매장 선택 상태로 시작
//     */
//    private var isShopPickup: Boolean = true
//
//    private val storeLat = 37.5013
//    private val storeLng = 127.0397
//
//    private lateinit var fusedLocationClient: FusedLocationProviderClient
//    private val cancelTokenSource = CancellationTokenSource()
//
//    override fun onAttach(context: Context) {
//        super.onAttach(context)
//        mainActivity = context as MainActivity
//    }
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        mainActivity.hideBottomNav(true)
//    }
//
//    override fun onCreateView(
//        inflater: LayoutInflater,
//        container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View {
//        _binding = FragmentShoppingListBinding.inflate(inflater, container, false)
//        return binding.root
//    }
//
//    private fun applySystemBarInsets(rootView: View) {
//        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            view.updatePadding(
//                left = view.paddingLeft,
//                top = view.paddingTop,
//                right = view.paddingRight,
//                bottom = systemBars.bottom
//            )
//            insets
//        }
//    }
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        applySystemBarInsets(binding.root)
//
//        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
//
//        initRecyclerView()
//        initButtons()
//        updateSummary()
//
//        // ✅ 첫 화면 진입 시 버튼 색 적용 (매장 = 파랑)
//        updateOrderTypeUI()
//    }
//
//    // ✅ NFC 태그 후 돌아오면 장바구니 비우기
//    override fun onResume() {
//        super.onResume()
//
//        if (consumeCartClearPending()) {
//            mainActivity.shoppingList.clear()
//            updateSummary()
//            if (::shoppingListAdapter.isInitialized) {
//                shoppingListAdapter.notifyDataSetChanged()
//            }
//            Toast.makeText(requireContext(), "주문이 완료되어 장바구니를 비웠습니다.", Toast.LENGTH_SHORT).show()
//        }
//    }
//
//    private fun initRecyclerView() {
//        shoppingListAdapter = ShoppingListAdapter(requireContext(), mainActivity.shoppingList)
//        binding.recyclerViewShoppingList.apply {
//            layoutManager = LinearLayoutManager(requireContext())
//            adapter = shoppingListAdapter
//        }
//    }
//
//    /**
//     * ✅ 여기(ShoppingListFragment 안)에 넣는 게 맞음.
//     * onViewCreated()에서 initButtons() 호출하니까 자동으로 연결됨.
//     */
//    private fun initButtons() {
//
//        // ✅ 매장 선택
//        binding.btnShop.setOnClickListener {
//            isShopPickup = true
//            updateOrderTypeUI()
//            Toast.makeText(requireContext(), "매장에서 이용하기로 선택했습니다.", Toast.LENGTH_SHORT).show()
//        }
//
//        // ✅ T-OUT 선택
//        binding.btnTakeout.setOnClickListener {
//            isShopPickup = false
//            updateOrderTypeUI()
//            Toast.makeText(requireContext(), "T-out(테이크아웃)으로 선택했습니다.", Toast.LENGTH_SHORT).show()
//        }
//
//        // 주문하기
//        binding.btnOrder.setOnClickListener {
//            if (mainActivity.shoppingList.isEmpty()) {
//                Toast.makeText(requireContext(), "장바구니가 비어 있습니다.", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            if (isShopPickup) {
//                // 매장: 예약 생성 후 NFC 찍으라고 안내(토스트)
//                createReservationThenShowNfcGuide()
//            } else {
//                // T-OUT: 거리 체크 후 주문 진행
//                checkTakeoutAndOrder()
//            }
//        }
//    }
//
//    /**
//     * 매장 주문: 예약 생성(서버) -> "NFC 찍어라" 토스트
//     */
//    private fun createReservationThenShowNfcGuide() {
//        val currentUser = ApplicationClass.sharedPreferencesUtil.getUser()
//        val userId = currentUser.id
//
//        if (userId.isEmpty()) {
//            Toast.makeText(requireContext(), "로그인 정보가 없습니다.", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        val storeId = 1L
//        val items = mainActivity.shoppingList.map {
//            CreateReservationRequest.Item(
//                productId = it.productId.toLong(),
//                quantity = it.quantity
//            )
//        }
//
//        val request = CreateReservationRequest(
//            userId = userId,
//            storeId = storeId,
//            service = "ORDER",
//            items = items
//        )
//
//        RetrofitClient.api.createReservation(request)
//            .enqueue(object : Callback<CreateReservationResponse> {
//                override fun onResponse(
//                    call: Call<CreateReservationResponse>,
//                    response: Response<CreateReservationResponse>
//                ) {
//                    if (response.isSuccessful) {
//                        val reservationId = response.body()?.reservationId ?: -1L
//
//                        Toast.makeText(
//                            requireContext(),
//                            "예약이 저장되었습니다. (예약번호: $reservationId)",
//                            Toast.LENGTH_SHORT
//                        ).show()
//
//                        // ✅ 다이얼로그 말고 토스트로 안내
//                        Toast.makeText(
//                            requireContext(),
//                            "매장에서 테이블 NFC를 찍어 주문을 완료해 주세요.",
//                            Toast.LENGTH_LONG
//                        ).show()
//
//                        // ❗여기서는 “예약만” 된 상태라 장바구니 비우면 안 됨.
//                        // 실제 주문 성공은 NFC Activity에서 플래그 세팅 후,
//                        // 장바구니 화면으로 돌아오면 onResume에서 비움.
//                    } else {
//                        Toast.makeText(requireContext(), "예약 생성 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
//                    }
//                }
//
//                override fun onFailure(call: Call<CreateReservationResponse>, t: Throwable) {
//                    Toast.makeText(requireContext(), "예약 요청 실패: ${t.message}", Toast.LENGTH_SHORT).show()
//                }
//            })
//    }
//
//    private fun checkTakeoutAndOrder() {
//        val fineGranted = ContextCompat.checkSelfPermission(
//            requireContext(),
//            Manifest.permission.ACCESS_FINE_LOCATION
//        ) == PackageManager.PERMISSION_GRANTED
//
//        val coarseGranted = ContextCompat.checkSelfPermission(
//            requireContext(),
//            Manifest.permission.ACCESS_COARSE_LOCATION
//        ) == PackageManager.PERMISSION_GRANTED
//
//        if (!fineGranted && !coarseGranted) {
//            requestPermissions(
//                arrayOf(
//                    Manifest.permission.ACCESS_FINE_LOCATION,
//                    Manifest.permission.ACCESS_COARSE_LOCATION
//                ),
//                REQ_LOCATION_PERMISSION_TAKEOUT
//            )
//            return
//        }
//
//        fusedLocationClient.getCurrentLocation(
//            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
//            cancelTokenSource.token
//        ).addOnSuccessListener { location ->
//            if (location == null) {
//                Toast.makeText(requireContext(), "현재 위치를 가져올 수 없습니다.", Toast.LENGTH_SHORT).show()
//                return@addOnSuccessListener
//            }
//
//            val result = FloatArray(1)
//            Location.distanceBetween(
//                location.latitude, location.longitude,
//                storeLat, storeLng,
//                result
//            )
//            val meter = result[0]
//
//            if (meter >= 200f) {
//                val msg = "매장과의 거리가 200m 이상입니다.\n현재 거리: 약 %.0f m\n\n정말 T-out으로 주문하시겠습니까?"
//                    .format(meter)
//
//                android.app.AlertDialog.Builder(requireContext())
//                    .setTitle("거리 안내")
//                    .setMessage(msg)
//                    .setPositiveButton("예, 주문할게요") { dialog, _ ->
//                        makeOrder()
//                        dialog.dismiss()
//                    }
//                    .setNegativeButton("아니오") { dialog, _ -> dialog.dismiss() }
//                    .show()
//            } else {
//                makeOrder()
//            }
//        }.addOnFailureListener {
//            Toast.makeText(requireContext(), "현재 위치를 가져올 수 없습니다.", Toast.LENGTH_SHORT).show()
//        }
//    }
//
//    override fun onRequestPermissionsResult(
//        requestCode: Int,
//        permissions: Array<out String>,
//        grantResults: IntArray
//    ) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
//
//        if (requestCode == REQ_LOCATION_PERMISSION_TAKEOUT) {
//            if (grantResults.isNotEmpty() && grantResults.any { it == PackageManager.PERMISSION_GRANTED }) {
//                checkTakeoutAndOrder()
//            } else {
//                Toast.makeText(requireContext(), "위치 권한이 없어 T-out 주문을 사용할 수 없습니다.", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }
//
//    /**
//     * ✅ 버튼 색 확실하게 바꾸는 버전
//     * - 선택됨: 파란 배경 + 흰 글씨
//     * - 선택안됨: 흰 배경 + 파란 글씨
//     *
//     * setBackgroundResource가 안 먹는 기기/스타일(MaterialButton tint)도 있어서
//     * backgroundTintList로 “색을 강제로 고정”함.
//     */
//    private fun updateOrderTypeUI() {
//        val primary = ContextCompat.getColor(requireContext(), R.color.ui_primary)       // 파랑
//        val onPrimary = ContextCompat.getColor(requireContext(), R.color.ui_on_primary) // 흰
//        val white = Color.WHITE
//
//        if (isShopPickup) {
//            // ✅ 매장 선택
//            binding.btnShop.apply {
//                backgroundTintList = ColorStateList.valueOf(primary)
//                setTextColor(onPrimary)
//                isSelected = true
//            }
//            binding.btnTakeout.apply {
//                backgroundTintList = ColorStateList.valueOf(white)
//                setTextColor(primary)
//                isSelected = false
//            }
//        } else {
//            // ✅ T-OUT 선택
//            binding.btnShop.apply {
//                backgroundTintList = ColorStateList.valueOf(white)
//                setTextColor(primary)
//                isSelected = false
//            }
//            binding.btnTakeout.apply {
//                backgroundTintList = ColorStateList.valueOf(primary)
//                setTextColor(onPrimary)
//                isSelected = true
//            }
//        }
//    }
//
//    private fun updateSummary() {
//        var totalCount = 0
//        var totalPrice = 0
//        for (item in mainActivity.shoppingList) {
//            totalCount += item.quantity
//            totalPrice += item.quantity * item.unitPrice
//        }
//        binding.textShoppingCount.text = "총 ${totalCount}개"
//        binding.textShoppingMoney.text = CommonUtils.makeComma(totalPrice)
//    }
//
//    private fun makeOrder() {
//        val currentUser = ApplicationClass.sharedPreferencesUtil.getUser()
//        val userId = currentUser.id
//
//        if (userId.isEmpty()) {
//            Toast.makeText(requireContext(), "로그인 정보가 없습니다.", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        if (mainActivity.shoppingList.isEmpty()) {
//            Toast.makeText(requireContext(), "장바구니가 비어있습니다.", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        val orderType = if (isShopPickup) "PICKUP" else "DELIVERY"
//        val orderItems = mainActivity.shoppingList.map {
//            OrderItem(productId = it.productId, quantity = it.quantity)
//        }
//
//        val request = CreateOrderRequest(
//            userId = userId,
//            storeId = 1L,
//            orderType = orderType,
//            items = orderItems
//        )
//
//        RetrofitClient.api.createOrder(request).enqueue(object : Callback<CreateOrderResponse> {
//            override fun onResponse(
//                call: Call<CreateOrderResponse>,
//                response: Response<CreateOrderResponse>
//            ) {
//                if (response.isSuccessful) {
//                    Toast.makeText(requireContext(), "주문이 완료되었습니다!", Toast.LENGTH_SHORT).show()
//
//                    view?.postDelayed({
//                        refreshUserFromServer(currentUser)
//                    }, 300)
//
//                    // ✅ T-OUT은 즉시 장바구니 비움
//                    clearCartUi()
//                    mainActivity.onBackPressed()
//                } else {
//                    Toast.makeText(requireContext(), "주문 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
//                }
//            }
//
//            override fun onFailure(call: Call<CreateOrderResponse>, t: Throwable) {
//                Toast.makeText(requireContext(), "서버 연결 실패: ${t.message}", Toast.LENGTH_SHORT).show()
//            }
//        })
//    }
//
//    private fun clearCartUi() {
//        mainActivity.shoppingList.clear()
//        updateSummary()
//        if (::shoppingListAdapter.isInitialized) {
//            shoppingListAdapter.notifyDataSetChanged()
//        }
//    }
//
//    /**
//     * ✅ NFC Activity에서 true로 저장해둔 플래그를 여기서 소비(한 번만)
//     */
//    private fun consumeCartClearPending(): Boolean {
//        val sp = requireContext().getSharedPreferences(ApplicationClass.PREFS_NAME, Context.MODE_PRIVATE)
//        val pending = sp.getBoolean(ApplicationClass.KEY_CART_CLEAR_PENDING, false)
//        if (pending) {
//            sp.edit().putBoolean(ApplicationClass.KEY_CART_CLEAR_PENDING, false).apply()
//        }
//        return pending
//    }
//
//    private fun refreshUserFromServer(currentUser: com.ssafy.petcarebox.dto.User) {
//        val loginRequest = com.ssafy.petcarebox.dto.LoginRequest(currentUser.id, currentUser.pass)
//
//        RetrofitClient.api.login(loginRequest).enqueue(object : Callback<com.ssafy.petcarebox.dto.LoginResponse> {
//            override fun onResponse(
//                call: Call<com.ssafy.petcarebox.dto.LoginResponse>,
//                response: Response<com.ssafy.petcarebox.dto.LoginResponse>
//            ) {
//                if (response.isSuccessful && response.body() != null) {
//                    val res = response.body()!!
//
//                    val updatedUser = com.ssafy.petcarebox.dto.User(
//                        id = res.id,
//                        name = res.name,
//                        pass = currentUser.pass,
//                        stamps = res.stamps,
//                        petName = res.petName ?: "",
//                        petType = res.petType ?: "dog"
//                    )
//
//                    ApplicationClass.sharedPreferencesUtil.setUser(updatedUser)
//                }
//            }
//
//            override fun onFailure(call: Call<com.ssafy.petcarebox.dto.LoginResponse>, t: Throwable) {
//                // 로그만
//            }
//        })
//    }
//
//    override fun onDestroyView() {
//        cancelTokenSource.cancel()
//        _binding = null
//        super.onDestroyView()
//    }
//
//    override fun onDestroy() {
//        mainActivity.hideBottomNav(false)
//        super.onDestroy()
//    }
//
//    companion object {
//        private const val REQ_LOCATION_PERMISSION_TAKEOUT = 3001
//    }
//}

package com.ssafy.petcarebox.fragment

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.activity.MainActivity
import com.ssafy.petcarebox.adapter.ShoppingListAdapter
import com.ssafy.petcarebox.databinding.FragmentShoppingListBinding
import com.ssafy.petcarebox.dto.CreateOrderRequest
import com.ssafy.petcarebox.dto.CreateOrderResponse
import com.ssafy.petcarebox.dto.CreateReservationRequest
import com.ssafy.petcarebox.dto.CreateReservationResponse
import com.ssafy.petcarebox.dto.OrderItem
import com.ssafy.petcarebox.dto.Store
import com.ssafy.petcarebox.network.RetrofitClient
import com.ssafy.petcarebox.util.CommonUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ShoppingListFragment : Fragment() {

    private lateinit var shoppingListAdapter: ShoppingListAdapter
    private lateinit var mainActivity: MainActivity

    private var _binding: FragmentShoppingListBinding? = null
    private val binding get() = _binding!!

    /**
     * ✅ true = 매장(픽업) 선택
     * ✅ false = T-OUT(테이크아웃) 선택
     *
     * 첫 화면은 매장 선택 상태로 시작
     */
    private var isShopPickup: Boolean = true

    // ✅ (기존 하드코딩 좌표는 제거 / 미사용)
    // private val storeLat = 37.5013
    // private val storeLng = 127.0397

    // ✅ OrderFragment 로직처럼 서버에서 제휴 병원(Store) 목록 받아서 최단거리 계산에 사용
    private var storeList: List<Store> = emptyList()

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val cancelTokenSource = CancellationTokenSource()

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainActivity.hideBottomNav(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShoppingListBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun applySystemBarInsets(rootView: View) {
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(
                left = view.paddingLeft,
                top = view.paddingTop,
                right = view.paddingRight,
                bottom = systemBars.bottom
            )
            insets
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        applySystemBarInsets(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        initRecyclerView()
        initButtons()
        updateSummary()

        // ✅ 첫 화면 진입 시 버튼 색 적용 (매장 = 파랑)
        updateOrderTypeUI()

        // ✅ 추가: 제휴 병원(Store) 목록 미리 로딩
        loadStores()
    }

    // ✅ NFC 태그 후 돌아오면 장바구니 비우기
    override fun onResume() {
        super.onResume()

        if (consumeCartClearPending()) {
            mainActivity.shoppingList.clear()
            updateSummary()
            if (::shoppingListAdapter.isInitialized) {
                shoppingListAdapter.notifyDataSetChanged()
            }
            Toast.makeText(requireContext(), "주문이 완료되어 장바구니를 비웠습니다.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initRecyclerView() {
        shoppingListAdapter = ShoppingListAdapter(requireContext(), mainActivity.shoppingList)
        binding.recyclerViewShoppingList.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = shoppingListAdapter
        }
    }

    /**
     * ✅ 여기(ShoppingListFragment 안)에 넣는 게 맞음.
     * onViewCreated()에서 initButtons() 호출하니까 자동으로 연결됨.
     */
    private fun initButtons() {

        // ✅ 매장 선택
        binding.btnShop.setOnClickListener {
            isShopPickup = true
            updateOrderTypeUI()
            Toast.makeText(requireContext(), "매장에서 이용하기로 선택했습니다.", Toast.LENGTH_SHORT).show()
        }

        // ✅ T-OUT 선택
        binding.btnTakeout.setOnClickListener {
            isShopPickup = false
            updateOrderTypeUI()
            Toast.makeText(requireContext(), "T-out(테이크아웃)으로 선택했습니다.", Toast.LENGTH_SHORT).show()
        }

        // 주문하기
        binding.btnOrder.setOnClickListener {
            if (mainActivity.shoppingList.isEmpty()) {
                Toast.makeText(requireContext(), "장바구니가 비어 있습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isShopPickup) {
                // ✅ 매장: 거리 체크 다이얼로그 후 주문
                checkTakeoutAndOrder()
            } else {
                // ✅ T-OUT: 예약 생성 후 NFC 안내
                createReservationThenShowNfcGuide()
            }
        }
    }

    /**
     * ✅ 서버에서 제휴 병원(Store) 목록 가져오기
     * - OrderFragment와 동일한 방식으로 storeList를 확보해둠
     */
    private fun loadStores() {
        RetrofitClient.api.getStores().enqueue(object : Callback<List<Store>> {
            override fun onResponse(call: Call<List<Store>>, response: Response<List<Store>>) {
                storeList = if (response.isSuccessful) {
                    response.body() ?: emptyList()
                } else {
                    emptyList()
                }
            }

            override fun onFailure(call: Call<List<Store>>, t: Throwable) {
                storeList = emptyList()
            }
        })
    }

    /**
     * ✅ 내 위치 기준 "가장 가까운 제휴 병원(Store)"의 거리/이름 계산
     * @return Pair(거리 meters, 병원 이름) or null
     */
    private fun findNearestStoreDistance(current: Location): Pair<Float, String>? {
        if (storeList.isEmpty()) return null

        var minDistance = Float.MAX_VALUE
        var nearestName = ""

        for (store in storeList) {
            val results = FloatArray(1)
            Location.distanceBetween(
                current.latitude, current.longitude,
                store.lat, store.lng,
                results
            )

            if (results[0] < minDistance) {
                minDistance = results[0]
                nearestName = store.name
            }
        }

        return if (minDistance != Float.MAX_VALUE) Pair(minDistance, nearestName) else null
    }

    /**
     * 매장 주문: 예약 생성(서버) -> "NFC 찍어라" 토스트
     */
    private fun createReservationThenShowNfcGuide() {
        val currentUser = ApplicationClass.sharedPreferencesUtil.getUser()
        val userId = currentUser.id

        if (userId.isEmpty()) {
            Toast.makeText(requireContext(), "로그인 정보가 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        val storeId = 1L
        val items = mainActivity.shoppingList.map {
            CreateReservationRequest.Item(
                productId = it.productId.toLong(),
                quantity = it.quantity
            )
        }

        val request = CreateReservationRequest(
            userId = userId,
            storeId = storeId,
            service = "ORDER",
            items = items
        )

        RetrofitClient.api.createReservation(request)
            .enqueue(object : Callback<CreateReservationResponse> {
                override fun onResponse(
                    call: Call<CreateReservationResponse>,
                    response: Response<CreateReservationResponse>
                ) {
                    if (response.isSuccessful) {
                        val reservationId = response.body()?.reservationId ?: -1L

                        Toast.makeText(
                            requireContext(),
                            "예약이 저장되었습니다.",
                            Toast.LENGTH_SHORT
                        ).show()

                        // ✅ 다이얼로그 말고 토스트로 안내
                        Toast.makeText(
                            requireContext(),
                            "매장에서 테이블 NFC를 찍어 주문을 완료해 주세요.",
                            Toast.LENGTH_LONG
                        ).show()

                        // ❗여기서는 “예약만” 된 상태라 장바구니 비우면 안 됨.
                        // 실제 주문 성공은 NFC Activity에서 플래그 세팅 후,
                        // 장바구니 화면으로 돌아오면 onResume에서 비움.
                    } else {
                        Toast.makeText(requireContext(), "예약 생성 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<CreateReservationResponse>, t: Throwable) {
                    Toast.makeText(requireContext(), "예약 요청 실패: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun checkTakeoutAndOrder() {
        val fineGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                REQ_LOCATION_PERMISSION_TAKEOUT
            )
            return
        }

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            cancelTokenSource.token
        ).addOnSuccessListener { location ->
            if (location == null) {
                Toast.makeText(requireContext(), "현재 위치를 가져올 수 없습니다.", Toast.LENGTH_SHORT).show()
                return@addOnSuccessListener
            }

            // ✅ 변경 핵심: 내 위치 기준 "가장 가까운 제휴 병원" 거리로 계산
            val nearest = findNearestStoreDistance(location)
            if (nearest == null) {
                Toast.makeText(requireContext(), "제휴 병원 정보를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                return@addOnSuccessListener
            }

            val meter = nearest.first
            val nearestName = nearest.second

            if (meter >= 200f) {
                val msg = "제휴 병원(${nearestName})과의 거리가 200m 이상입니다.\n현재 거리: 약 %.0f m\n\n정말 매장으로 주문하시겠습니까?"
                    .format(meter)

                android.app.AlertDialog.Builder(requireContext())
                    .setTitle("거리 안내")
                    .setMessage(msg)
                    .setPositiveButton("예, 주문할게요") { dialog, _ ->
                        makeOrder()
                        dialog.dismiss()
                    }
                    .setNegativeButton("아니오") { dialog, _ -> dialog.dismiss() }
                    .show()
            } else {
                makeOrder()
            }
        }.addOnFailureListener {
            Toast.makeText(requireContext(), "현재 위치를 가져올 수 없습니다.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQ_LOCATION_PERMISSION_TAKEOUT) {
            if (grantResults.isNotEmpty() && grantResults.any { it == PackageManager.PERMISSION_GRANTED }) {
                checkTakeoutAndOrder()
            } else {
                Toast.makeText(requireContext(), "위치 권한이 없어 T-out 주문을 사용할 수 없습니다.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * ✅ 버튼 색 확실하게 바꾸는 버전
     * - 선택됨: 파란 배경 + 흰 글씨
     * - 선택안됨: 흰 배경 + 파란 글씨
     *
     * setBackgroundResource가 안 먹는 기기/스타일(MaterialButton tint)도 있어서
     * backgroundTintList로 “색을 강제로 고정”함.
     */
    private fun updateOrderTypeUI() {
        val primary = ContextCompat.getColor(requireContext(), R.color.ui_primary)       // 파랑
        val onPrimary = ContextCompat.getColor(requireContext(), R.color.ui_on_primary) // 흰
        val white = Color.WHITE

        if (isShopPickup) {
            // ✅ 매장 선택
            binding.btnShop.apply {
                backgroundTintList = ColorStateList.valueOf(primary)
                setTextColor(onPrimary)
                isSelected = true
            }
            binding.btnTakeout.apply {
                backgroundTintList = ColorStateList.valueOf(white)
                setTextColor(primary)
                isSelected = false
            }
        } else {
            // ✅ T-OUT 선택
            binding.btnShop.apply {
                backgroundTintList = ColorStateList.valueOf(white)
                setTextColor(primary)
                isSelected = false
            }
            binding.btnTakeout.apply {
                backgroundTintList = ColorStateList.valueOf(primary)
                setTextColor(onPrimary)
                isSelected = true
            }
        }
    }

    private fun updateSummary() {
        var totalCount = 0
        var totalPrice = 0
        for (item in mainActivity.shoppingList) {
            totalCount += item.quantity
            totalPrice += item.quantity * item.unitPrice
        }
        binding.textShoppingCount.text = "총 ${totalCount}개"
        binding.textShoppingMoney.text = CommonUtils.makeComma(totalPrice)
    }

    private fun makeOrder() {
        val currentUser = ApplicationClass.sharedPreferencesUtil.getUser()
        val userId = currentUser.id

        if (userId.isEmpty()) {
            Toast.makeText(requireContext(), "로그인 정보가 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        if (mainActivity.shoppingList.isEmpty()) {
            Toast.makeText(requireContext(), "장바구니가 비어있습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        val orderType = if (isShopPickup) "PICKUP" else "DELIVERY"
        val orderItems = mainActivity.shoppingList.map {
            OrderItem(productId = it.productId, quantity = it.quantity)
        }

        val request = CreateOrderRequest(
            userId = userId,
            storeId = 1L,
            orderType = orderType,
            items = orderItems
        )

        RetrofitClient.api.createOrder(request).enqueue(object : Callback<CreateOrderResponse> {
            override fun onResponse(
                call: Call<CreateOrderResponse>,
                response: Response<CreateOrderResponse>
            ) {
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "주문이 완료되었습니다!", Toast.LENGTH_SHORT).show()

                    view?.postDelayed({
                        refreshUserFromServer(currentUser)
                    }, 300)

                    // ✅ T-OUT은 즉시 장바구니 비움
                    clearCartUi()
                    mainActivity.onBackPressed()
                } else {
                    Toast.makeText(requireContext(), "주문 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<CreateOrderResponse>, t: Throwable) {
                Toast.makeText(requireContext(), "서버 연결 실패: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun clearCartUi() {
        mainActivity.shoppingList.clear()
        updateSummary()
        if (::shoppingListAdapter.isInitialized) {
            shoppingListAdapter.notifyDataSetChanged()
        }
    }

    /**
     * ✅ NFC Activity에서 true로 저장해둔 플래그를 여기서 소비(한 번만)
     */
    private fun consumeCartClearPending(): Boolean {
        val sp = requireContext().getSharedPreferences(ApplicationClass.PREFS_NAME, Context.MODE_PRIVATE)
        val pending = sp.getBoolean(ApplicationClass.KEY_CART_CLEAR_PENDING, false)
        if (pending) {
            sp.edit().putBoolean(ApplicationClass.KEY_CART_CLEAR_PENDING, false).apply()
        }
        return pending
    }

    private fun refreshUserFromServer(currentUser: com.ssafy.petcarebox.dto.User) {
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
                }
            }

            override fun onFailure(call: Call<com.ssafy.petcarebox.dto.LoginResponse>, t: Throwable) {
                // 로그만
            }
        })
    }

    override fun onDestroyView() {
        cancelTokenSource.cancel()
        _binding = null
        super.onDestroyView()
    }

    override fun onDestroy() {
        mainActivity.hideBottomNav(false)
        super.onDestroy()
    }

    companion object {
        private const val REQ_LOCATION_PERMISSION_TAKEOUT = 3001
    }
}
