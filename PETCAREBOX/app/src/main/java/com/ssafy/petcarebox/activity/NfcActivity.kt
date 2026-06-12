//package com.ssafy.petcarebox.activity
//
//import android.app.PendingIntent
//import android.content.Intent
//import android.content.IntentFilter
//import android.media.AudioManager
//import android.media.ToneGenerator
//import android.nfc.NfcAdapter
//import android.nfc.Tag
//import android.os.Build
//import android.os.Bundle
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import com.ssafy.petcarebox.databinding.ActivityNfcBinding
//
//
//import com.ssafy.petcarebox.dto.OrderItem
//import androidx.appcompat.app.AlertDialog
//import com.ssafy.petcarebox.ApplicationClass
//import com.ssafy.petcarebox.dto.BookedReservationResponse
//import com.ssafy.petcarebox.dto.CreateOrderRequest
//import com.ssafy.petcarebox.dto.CreateOrderResponse
//import com.ssafy.petcarebox.dto.ReservationItemDto
//import com.ssafy.petcarebox.network.RetrofitClient
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//
//class NfcActivity : AppCompatActivity() {
//
//    private lateinit var binding: ActivityNfcBinding
//    private var nfcAdapter: NfcAdapter? = null
//    private lateinit var pendingIntent: PendingIntent
//    private lateinit var intentFilters: Array<IntentFilter>
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        binding = ActivityNfcBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//
//        // 1. NFC 어댑터 확인
//        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
//
//        if (nfcAdapter == null) {
//            binding.tvNfcState.text = "이 기기는 NFC를 지원하지 않습니다."
//        } else if (!nfcAdapter!!.isEnabled) {
//            binding.tvNfcState.text = "설정에서 NFC를 켜주세요."
//            Toast.makeText(this, "NFC를 켜주세요.", Toast.LENGTH_SHORT).show()
//        }
//
//        // 2. PendingIntent 설정
//        val intent = Intent(this, javaClass).apply {
//            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
//        }
//
//        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
//        } else {
//            PendingIntent.FLAG_UPDATE_CURRENT
//        }
//
//        pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)
//
//        // 필터 설정
//        val tagFilter = IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED)
//        intentFilters = arrayOf(tagFilter)
//    }
//
//    override fun onResume() {
//        super.onResume()
//        nfcAdapter?.enableForegroundDispatch(this, pendingIntent, intentFilters, null)
//    }
//
//    override fun onPause() {
//        super.onPause()
//        nfcAdapter?.disableForegroundDispatch(this)
//    }
//
//    // 3. 태그 감지 시 호출
//    override fun onNewIntent(intent: Intent) {
//        super.onNewIntent(intent)
//
//        if (NfcAdapter.ACTION_TAG_DISCOVERED == intent.action ||
//            NfcAdapter.ACTION_NDEF_DISCOVERED == intent.action) {
//
//            // 태그 ID 가져오기
//            val tag = intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)
//            val tagId = bytesToHex(tag?.id)
//
//            processTag(tagId)
//        }
//    }
//    private fun processTag(tagId: String) {
//        // 삑 소리
//        val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
//        toneGen.startTone(ToneGenerator.TONE_CDMA_PIP, 150)
//
//        binding.tvNfcState.text = "체크인 성공! 🎉"
//        binding.tvNfcResult.text = "예약 내역을 확인중입니다...\n(Tag: $tagId)"
//
//        val currentUser = ApplicationClass.sharedPreferencesUtil.getUser()
//        val userId = currentUser.id
//
//        if (userId.isEmpty()) {
//            Toast.makeText(this, "로그인 정보가 없습니다.", Toast.LENGTH_SHORT).show()
//            finish()
//            return
//        }
//
//        // ✅ Step2 임시: storeId 고정(예약 생성할 때도 1L로 넣었으니 일치)
//        val storeId = 1L
//
//        RetrofitClient.api.getBookedReservation(userId, storeId)
//            .enqueue(object : Callback<BookedReservationResponse> {
//                override fun onResponse(
//                    call: Call<BookedReservationResponse>,
//                    response: Response<BookedReservationResponse>
//                ) {
//                    if (!response.isSuccessful) {
//                        Toast.makeText(this@NfcActivity, "예약 조회 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
//                        finish()
//                        return
//                    }
//
//                    val body = response.body()
//                    val reservation = body?.reservation
//                    val items = body?.reservationItems ?: emptyList()
//
//                    if (reservation == null || items.isEmpty()) {
//                        binding.tvNfcResult.text = "예약 내역이 없습니다.\n(Tag: $tagId)"
//                        Toast.makeText(this@NfcActivity, "예약 내역이 없습니다.", Toast.LENGTH_SHORT).show()
//
//                        // 1초 뒤 종료
//                        binding.root.postDelayed({ finish() }, 1000)
//                        return
//                    }
//
//                    binding.tvNfcResult.text = "예약 내역을 찾았습니다.\n최종 확인이 필요합니다."
//                    showReservationConfirmDialog(storeId, items)
//                }
//
//                override fun onFailure(call: Call<BookedReservationResponse>, t: Throwable) {
//                    Toast.makeText(this@NfcActivity, "예약 조회 실패: ${t.message}", Toast.LENGTH_SHORT).show()
//                    finish()
//                }
//            })
//    }
//    private fun showReservationConfirmDialog(storeId: Long, items: List<ReservationItemDto>) {
//        val summary = buildString {
//            items.forEach { item ->
//                val name = item.productName ?: "상품(${item.productId})"
//                append("- $name × ${item.quantity}\n")
//            }
//        }
//
//        AlertDialog.Builder(this)
//            .setTitle("예약 상품 확인")
//            .setMessage("해당 상품들 맞으신가요?\n\n$summary")
//            .setCancelable(false)
//            .setPositiveButton("확인") { _, _ ->
//                createFinalOrder(storeId, items)
//            }
//            .setNegativeButton("취소") { _, _ ->
//                Toast.makeText(this, "주문을 취소했습니다.", Toast.LENGTH_SHORT).show()
//                finish()
//            }
//            .show()
//    }
//
//    private fun createFinalOrder(storeId: Long, items: List<ReservationItemDto>) {
//        val currentUser = ApplicationClass.sharedPreferencesUtil.getUser()
//        val userId = currentUser.id
//
//        val orderItems: List<OrderItem> = items.map { item ->
//            OrderItem(
//                productId = item.productId.toInt(),
//                quantity = item.quantity
//            )
//        }
//
//        val req = CreateOrderRequest(
//            userId = userId,
//            storeId = storeId,
//            orderType = "PICKUP",   // 매장 방문이므로 PICKUP
//            items = orderItems
//        )
//
//        RetrofitClient.api.createOrder(req)
//            .enqueue(object : Callback<CreateOrderResponse> {
//                override fun onResponse(call: Call<CreateOrderResponse>, response: Response<CreateOrderResponse>) {
//                    if (response.isSuccessful) {
//                        Toast.makeText(this@NfcActivity, "주문이 완료되었습니다!", Toast.LENGTH_LONG).show()
//                        // ✅ [A안 핵심] NFC로 주문 완료 성공했으면 장바구니 비우라는 신호 세팅
//                        ApplicationClass.cartClearRequested = true
//                        finish()
//                    } else {
//                        Toast.makeText(this@NfcActivity, "주문 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
//                    }
//                }
//
//                override fun onFailure(call: Call<CreateOrderResponse>, t: Throwable) {
//                    Toast.makeText(this@NfcActivity, "주문 요청 실패: ${t.message}", Toast.LENGTH_SHORT).show()
//                }
//            })
//    }
//
//    private fun bytesToHex(bytes: ByteArray?): String {
//        if (bytes == null) return "Unknown"
//        val sb = StringBuilder()
//        for (b in bytes) {
//            sb.append(String.format("%02X", b))
//        }
//        return sb.toString()
//    }
//}

package com.ssafy.petcarebox.activity

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.media.ToneGenerator
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.databinding.ActivityNfcBinding
import com.ssafy.petcarebox.dto.BookedReservationResponse
import com.ssafy.petcarebox.dto.CreateOrderRequest
import com.ssafy.petcarebox.dto.CreateOrderResponse
import com.ssafy.petcarebox.dto.OrderItem
import com.ssafy.petcarebox.dto.ReservationItemDto
import com.ssafy.petcarebox.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NfcActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNfcBinding
    private var nfcAdapter: NfcAdapter? = null
    private lateinit var pendingIntent: PendingIntent
    private lateinit var intentFilters: Array<IntentFilter>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNfcBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1) NFC 어댑터 확인
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (nfcAdapter == null) {
            binding.tvNfcState.text = "이 기기는 NFC를 지원하지 않습니다."
            Toast.makeText(this, "이 기기는 NFC를 지원하지 않습니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        } else if (!nfcAdapter!!.isEnabled) {
            binding.tvNfcState.text = "설정에서 NFC를 켜주세요."
            Toast.makeText(this, "NFC를 켜주세요.", Toast.LENGTH_SHORT).show()
        } else {
            binding.tvNfcState.text = "NFC 태그를 찍어 주문을 완료해 주세요."
        }

        // 2) Foreground Dispatch 설정
        val intent = Intent(this, javaClass).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }

        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)

        val tagFilter = IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED)
        intentFilters = arrayOf(tagFilter)
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter?.enableForegroundDispatch(this, pendingIntent, intentFilters, null)
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableForegroundDispatch(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        if (NfcAdapter.ACTION_TAG_DISCOVERED == intent.action ||
            NfcAdapter.ACTION_NDEF_DISCOVERED == intent.action ||
            NfcAdapter.ACTION_TECH_DISCOVERED == intent.action
        ) {
            val tag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(NfcAdapter.EXTRA_TAG, Tag::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)
            }

            val tagId = bytesToHex(tag?.id)
            processTag(tagId)
        }
    }

    private fun processTag(tagId: String) {
        // 삑 소리
        val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        toneGen.startTone(ToneGenerator.TONE_CDMA_PIP, 150)

        binding.tvNfcState.text = "체크인 성공! 🎉"
        binding.tvNfcResult.text = "예약 내역을 확인중입니다...\n"

        val currentUser = ApplicationClass.sharedPreferencesUtil.getUser()
        val userId = currentUser.id

        if (userId.isEmpty()) {
            Toast.makeText(this, "로그인 정보가 없습니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 예약 생성할 때 storeId를 1L로 넣고 있으니 동일하게 맞춤
        val storeId = 1L

        RetrofitClient.api.getBookedReservation(userId, storeId)
            .enqueue(object : Callback<BookedReservationResponse> {
                override fun onResponse(
                    call: Call<BookedReservationResponse>,
                    response: Response<BookedReservationResponse>
                ) {
                    if (!response.isSuccessful) {
                        Toast.makeText(this@NfcActivity, "예약 조회 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
                        finish()
                        return
                    }

                    val body = response.body()
                    val reservation = body?.reservation
                    val items = body?.reservationItems ?: emptyList()

                    if (reservation == null || items.isEmpty()) {
                        binding.tvNfcResult.text = "예약 내역이 없습니다.\n"
                        Toast.makeText(this@NfcActivity, "예약 내역이 없습니다.", Toast.LENGTH_SHORT).show()
                        binding.root.postDelayed({ finish() }, 900)
                        return
                    }

                    binding.tvNfcResult.text = "예약 내역을 찾았습니다.\n최종 확인이 필요합니다."
                    showReservationConfirmDialog(storeId, items)
                }

                override fun onFailure(call: Call<BookedReservationResponse>, t: Throwable) {
                    Toast.makeText(this@NfcActivity, "예약 조회 실패: ${t.message}", Toast.LENGTH_SHORT).show()
                    finish()
                }
            })
    }

    private fun showReservationConfirmDialog(storeId: Long, items: List<ReservationItemDto>) {
        val summary = buildString {
            items.forEach { item ->
                val name = item.productName ?: "상품(${item.productId})"
                append("- $name × ${item.quantity}\n")
            }
        }

        AlertDialog.Builder(this)
            .setTitle("예약 상품 확인")
            .setMessage("해당 상품들 맞으신가요?\n\n$summary")
            .setCancelable(false)
            .setPositiveButton("확인") { _, _ ->
                createFinalOrder(storeId, items)
            }
            .setNegativeButton("취소") { _, _ ->
                Toast.makeText(this, "주문을 취소했습니다.", Toast.LENGTH_SHORT).show()
                finish()
            }
            .show()
    }

    private fun createFinalOrder(storeId: Long, items: List<ReservationItemDto>) {
        val currentUser = ApplicationClass.sharedPreferencesUtil.getUser()
        val userId = currentUser.id

        val orderItems = items.map { item ->
            OrderItem(
                productId = item.productId.toInt(),
                quantity = item.quantity
            )
        }

        val req = CreateOrderRequest(
            userId = userId,
            storeId = storeId,
            orderType = "PICKUP",
            items = orderItems
        )

        RetrofitClient.api.createOrder(req)
            .enqueue(object : Callback<CreateOrderResponse> {
                override fun onResponse(
                    call: Call<CreateOrderResponse>,
                    response: Response<CreateOrderResponse>
                ) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@NfcActivity, "주문이 완료되었습니다!", Toast.LENGTH_LONG).show()

                        // ✅ A안 핵심: “장바구니 비워라” 플래그 저장
                        setCartClearPending()

                        finish()
                    } else {
                        Toast.makeText(this@NfcActivity, "주문 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<CreateOrderResponse>, t: Throwable) {
                    Toast.makeText(this@NfcActivity, "주문 요청 실패: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun setCartClearPending() {
        val sp = getSharedPreferences(ApplicationClass.PREFS_NAME, Context.MODE_PRIVATE)
        sp.edit().putBoolean(ApplicationClass.KEY_CART_CLEAR_PENDING, true).apply()
    }

    private fun bytesToHex(bytes: ByteArray?): String {
        if (bytes == null) return "Unknown"
        val sb = StringBuilder()
        for (b in bytes) sb.append(String.format("%02X", b))
        return sb.toString()
    }
}
