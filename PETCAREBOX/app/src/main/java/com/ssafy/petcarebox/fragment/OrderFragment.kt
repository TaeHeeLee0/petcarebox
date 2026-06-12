package com.ssafy.petcarebox.fragment

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.activity.MainActivity
import com.ssafy.petcarebox.adapter.MenuAdapter
import com.ssafy.petcarebox.databinding.FragmentOrderBinding
import com.ssafy.petcarebox.dto.Product
import com.ssafy.petcarebox.dto.Store
import com.ssafy.petcarebox.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// 하단 주문 탭 - 펫용품 목록 + [가장 가까운 매장 거리 안내]
class OrderFragment : Fragment() {

    private lateinit var mainActivity: MainActivity
    private var _binding: FragmentOrderBinding? = null
    private val binding get() = _binding!!

    // 메뉴 리스트
    private var productList = mutableListOf<Product>() // 전체 리스트
    private var filteredList = mutableListOf<Product>() // 화면 표시용
    private lateinit var menuAdapter: MenuAdapter

    // 위치 관련
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var cancellationTokenSource: CancellationTokenSource? = null
    private var currentLocation: Location? = null // 내 위치

    // 매장 리스트 (거리 계산용)
    private var storeList = listOf<Store>()

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. 위치 클라이언트 초기화
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())

        // 2. 어댑터 및 RecyclerView 설정
        initAdapter()

        // 3. 서버에서 데이터 로드 (매장 목록 -> 상품 목록)
        loadStoresAndProducts()

        // 4. 이벤트 리스너 설정
        initListeners()

        // 5. 위치 권한 체크 및 요청
        checkLocationPermission()
    }

    // 데이터 로드 후 펫 정보에 따라 자동 필터링
    private fun loadStoresAndProducts() {
        // 1) 매장 목록 가져오기 (거리 계산용)
        RetrofitClient.api.getStores().enqueue(object : Callback<List<Store>> {
            override fun onResponse(call: Call<List<Store>>, response: Response<List<Store>>) {
                if (response.isSuccessful) {
                    storeList = response.body() ?: emptyList()
                    // 매장 목록을 가져온 후 위치 요청 (거리를 바로 띄우기 위해)
                    if (currentLocation == null) requestLocation()
                }
            }
            override fun onFailure(call: Call<List<Store>>, t: Throwable) {
                // 실패해도 상품 목록은 불러와야 함
            }
        })

        // 2) 상품 목록 가져오기
        RetrofitClient.api.getProducts().enqueue(object : Callback<List<Product>> {
            override fun onResponse(call: Call<List<Product>>, response: Response<List<Product>>) {
                if (response.isSuccessful) {
                    productList.clear()
                    productList.addAll(response.body() ?: emptyList())

                    // 데이터 로드 완료 후, 사용자 펫 정보에 맞춰 필터링
                    applyUserPetFilter()
                }
            }
            override fun onFailure(call: Call<List<Product>>, t: Throwable) {
                Toast.makeText(requireContext(), "상품 목록 로드 실패", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // 사용자 펫 타입에 따른 자동 필터링 로직
    private fun applyUserPetFilter() {
        val user = ApplicationClass.sharedPreferencesUtil.getUser()

        // 기본값: 강아지
        var typeToSelect = "dog"

        // 펫 타입 확인 (cat이면 고양이 선택)
        if (user.petType.equals("cat", ignoreCase = true)) {
            typeToSelect = "cat"
        }

        // 라디오 버튼 UI 업데이트 및 필터링 실행
        if (typeToSelect == "cat") {
            binding.rbCat.isChecked = true
            filterProduct("cat")
        } else {
            binding.rbDog.isChecked = true
            filterProduct("dog")
        }
    }

    private fun initAdapter() {
        menuAdapter = MenuAdapter(requireContext(), filteredList)

        // 아이템 클릭 시 상세 화면 이동
        menuAdapter.itemClickListner = object : MenuAdapter.ItemClickListener {
            override fun onClick(view: View, position: Int, productId: Int) {
                // ✅ [수정] 4번은 지도(Map)이므로, 3번(MenuDetail)으로 변경
                mainActivity.openFragment(3, "productId", productId)
            }
        }

        binding.recyclerViewMenu.apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            adapter = menuAdapter
        }
    }

    private fun initListeners() {
        // 라디오 그룹 리스너 (강아지/고양이/전체)
        binding.rgCategory.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.rbAll.id -> filterProduct("all")
                binding.rbDog.id -> filterProduct("dog")
                binding.rbCat.id -> filterProduct("cat")
                binding.rbFood.id -> filterProduct("food")
                binding.rbSnack.id -> filterProduct("snack")
            }
        }

        // 플로팅 버튼 (장바구니 이동)
        binding.floatingBtn.setOnClickListener {
            mainActivity.openFragment(1) // ShoppingListFragment index
        }

        // 지도 아이콘 클릭 (지도 탭 이동)
        binding.btnMap.setOnClickListener {
            // ✅ [수정] 4번이 MapFragment 일 가능성이 높음
            mainActivity.openFragment(4)
        }
    }

    // ✅ [수정] 전체/이름/이미지 기반 필터링 + 리스트 복사 버그 수정
    private fun filterProduct(filterType: String) {
        filteredList.clear()

        if (productList.isEmpty()) {
            menuAdapter.updateData(ArrayList(filteredList))
            return
        }

        when (filterType) {
            "all" -> {
                filteredList.addAll(productList)
            }
            "food", "snack" -> {
                // 서버에서 정의한 type (food/snack) 기반 필터링
                for (product in productList) {
                    if (product.type.equals(filterType, ignoreCase = true)) {
                        filteredList.add(product)
                    }
                }
            }
            "cat" -> {
                for (product in productList) {
                    if (product.name.contains("고양이") || product.img.contains("cat")) {
                        filteredList.add(product)
                    }
                }
            }
            "dog" -> {
                for (product in productList) {
                    if (!product.name.contains("고양이") && !product.img.contains("cat")) {
                        filteredList.add(product)
                    }
                }
            }
        }

        menuAdapter.updateData(ArrayList(filteredList))
    }

    // 가장 가까운 매장 거리 업데이트 (안전장치 추가됨)
    private fun updateNearestDistance() {
        // 화면이 파괴되었으면(_binding이 null) 중단
        if (_binding == null) return

        if (currentLocation == null || storeList.isEmpty()) return

        var minDistance = Float.MAX_VALUE
        var nearestStoreName = ""

        for (store in storeList) {
            val results = FloatArray(1)
            Location.distanceBetween(
                currentLocation!!.latitude, currentLocation!!.longitude,
                store.lat, store.lng,
                results
            )
            if (results[0] < minDistance) {
                minDistance = results[0]
                nearestStoreName = store.name
            }
        }

        if (minDistance != Float.MAX_VALUE) {
            val distKm = String.format("%.1f", minDistance / 1000)
            binding.tvDistance.text = "가장 가까운 매장(${nearestStoreName})까지 ${distKm}km"
        }
    }

    // -------------------------
    // 위치 권한 및 요청 로직
    // -------------------------
    private fun checkLocationPermission() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (hasPermissions(permissions)) {
            requestLocation()
        } else {
            ActivityCompat.requestPermissions(requireActivity(), permissions, 1001)
        }
    }

    private fun hasPermissions(permissions: Array<String>): Boolean {
        for (permission in permissions) {
            if (ContextCompat.checkSelfPermission(requireContext(), permission)
                != PackageManager.PERMISSION_GRANTED
            ) return false
        }
        return true
    }

    private fun requestLocation() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        cancellationTokenSource = CancellationTokenSource()
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource!!.token
        ).addOnSuccessListener { location ->
            // [안전장치] 화면 종료 체크
            if (_binding == null) return@addOnSuccessListener

            if (location != null) {
                currentLocation = location
                updateNearestDistance()
            } else {
                binding.tvDistance.text = "위치를 찾을 수 없습니다."
            }
        }.addOnFailureListener {
            if (_binding != null) {
                binding.tvDistance.text = "위치 정보를 가져올 수 없습니다."
            }
        }
    }

    override fun onDestroyView() {
        cancellationTokenSource?.cancel()
        _binding = null
        super.onDestroyView()
    }
}