package com.ssafy.petcarebox.activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ssafy.petcarebox.*
import com.ssafy.petcarebox.databinding.ActivityMainBinding
import com.ssafy.petcarebox.dto.OrderDetail
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.ssafy.petcarebox.dto.FcmTokenUpsertRequest
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.fragment.HomeFragment
import com.ssafy.petcarebox.fragment.MapFragment
import com.ssafy.petcarebox.fragment.MenuDetailFragment
import com.ssafy.petcarebox.fragment.MypageFragment
import com.ssafy.petcarebox.network.RetrofitClient
import com.ssafy.petcarebox.fragment.MypageOrderDetailFragment
import com.ssafy.petcarebox.fragment.OrderFragment
import com.ssafy.petcarebox.fragment.ShoppingListFragment
import com.ssafy.petcarebox.fragment.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class MainActivity : AppCompatActivity() {

    // 장바구니 목록
    val shoppingList = mutableListOf<OrderDetail>()

    private val binding: ActivityMainBinding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)

        requestNotificationPermission()
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        uploadFcmToken()

        // 가장 첫 화면은 홈 화면의 Fragment로 지정
        supportFragmentManager.beginTransaction()
            .replace(R.id.frame_layout_main, HomeFragment())
            .commit()

        binding.bottomNavigation.apply {
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.navigation_page_1 -> {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.frame_layout_main, HomeFragment())
                            .commit()
                        true
                    }

                    R.id.navigation_page_2 -> {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.frame_layout_main, OrderFragment())
                            .commit()
                        true
                    }

                    R.id.navigation_page_3 -> {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.frame_layout_main, MypageFragment())
                            .commit()
                        true
                    }

                    else -> false
                }
            }

            // 재선택시 다시 렌더링 하지 않도록
            setOnItemReselectedListener { item ->
                if (selectedItemId != item.itemId) {
                    selectedItemId = item.itemId
                }
            }
        }
    }

    private fun uploadFcmToken() {
        // 1. 저장된 토큰 가져오기 (ApplicationClass에서 저장한 것)
        val token = ApplicationClass.sharedPreferencesUtil.getFcmToken()

        // 2. 로그인된 유저 ID 가져오기
        val user = ApplicationClass.sharedPreferencesUtil.getUser()

        if (token.isNotEmpty() && user.id.isNotEmpty()) {
            val req = FcmTokenUpsertRequest(user.id, token)

            // Retrofit으로 서버에 전송
            RetrofitClient.api.upsertFcmToken(req).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Log.d("FCM", "토큰 서버 등록 성공: ${user.id}")
                    } else {
                        Log.w("FCM", "토큰 서버 등록 실패 응답: ${response.code()}")
                    }
                }
                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Log.e("FCM", "토큰 서버 등록 실패", t)
                }
            })
        } else {
            Log.d("FCM", "토큰 또는 유저정보 없음 (로그인 전일 수 있음)")
        }
    }

    fun openFragment(index: Int, key: String, value: Int) {
        moveFragment(index, key, value)
    }

    fun openFragment(index: Int) {
        moveFragment(index, "", 0)
    }

    private fun moveFragment(index: Int, key: String, value: Int) {
        val transaction = supportFragmentManager.beginTransaction()
        when (index) {
            // 장바구니
            1 -> transaction.replace(R.id.frame_layout_main, ShoppingListFragment())
                .addToBackStack(null)

            // 주문 상세 보기
            2 -> transaction.replace(
                R.id.frame_layout_main,
                MypageOrderDetailFragment.newInstance(key, value)
            ).addToBackStack(null)

            // 메뉴(펫용품) 상세 보기
            3 -> transaction.replace(
                R.id.frame_layout_main,
                MenuDetailFragment.newInstance(key, value)
            ).addToBackStack(null)

            // 지도 화면
            4 -> transaction.replace(R.id.frame_layout_main, MapFragment())
                .addToBackStack(null)

            // 로그아웃
            5 -> {
                logout()
            }

            6 -> transaction.replace(R.id.frame_layout_main, MyPetFragment())
                .addToBackStack(null)

            7 -> transaction.replace(R.id.frame_layout_main, HospitalBookingFragment())
                .addToBackStack(null)

            8 -> transaction.replace(R.id.frame_layout_main, AiPlanFragment())
                .addToBackStack(null)

        }
        transaction.commit()
    }

    // preference 지우고 LoginActivity로 화면 이동.
    private fun logout() {
        // 저장된 로그인 정보 삭제
        ApplicationClass.sharedPreferencesUtil.deleteUser()

        // 로그인 화면으로 이동 (백스택 제거)
        val intent = Intent(this, LoginActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }

    fun hideBottomNav(state: Boolean) {
        if (state) binding.bottomNavigation.visibility = View.GONE
        else binding.bottomNavigation.visibility = View.VISIBLE
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS
            val granted = ContextCompat.checkSelfPermission(this, permission)

            if (granted != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(permission),
                    1001
                )
            }
        }
    }

    fun openChatBot() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frame_layout_main, ChatBotFragment())
            .addToBackStack(null) // 뒤로가기 시 이전 화면으로
            .commit()
    }


    // 장바구니 기능
    fun addOrderDetailsToShoppingList(details: List<OrderDetail>) {
        // shoppingList: MutableList<OrderDetail> 가 MainActivity에 이미 있다고 가정
        for (d in details) {
            val existing = shoppingList.firstOrNull { it.productId == d.productId }
            if (existing != null) {
                // 동일 상품이면 수량만 더함
                existing.quantity += d.quantity
            } else {
                // 새 상품이면 장바구니에 추가
                // (OrderDetail dto가 mutable이면 그대로 add 가능)
                shoppingList.add(
                    OrderDetail(d.productId, d.quantity).apply {
                        // 화면 표시용 필드들까지 복사 (있다면)
                        unitPrice = d.unitPrice
                        img = d.img
                        productName = d.productName
                        productType = d.productType
                    }
                )
            }
        }
    }
}
