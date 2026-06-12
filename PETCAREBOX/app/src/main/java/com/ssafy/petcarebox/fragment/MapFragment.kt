package com.ssafy.petcarebox.fragment

import android.Manifest
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.activity.MainActivity
import com.ssafy.petcarebox.dto.Store
import com.ssafy.petcarebox.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MapFragment : Fragment(), OnMapReadyCallback {

    private lateinit var mainActivity: MainActivity
    private var googleMap: GoogleMap? = null

    // 서버에서 받아온 매장 리스트 저장
    private var storeList = listOf<Store>()

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_map, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager.findFragmentById(R.id.storeMap) as SupportMapFragment?
        mapFragment?.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        // 1. 내 위치 표시 권한 체크
        if (ActivityCompat.checkSelfPermission(
                requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap?.isMyLocationEnabled = true
        }

        // 2. 서버에서 매장 목록 가져오기
        getStoresFromServer()
    }

    private fun getStoresFromServer() {
        RetrofitClient.api.getStores().enqueue(object : Callback<List<Store>> {
            override fun onResponse(call: Call<List<Store>>, response: Response<List<Store>>) {
                if (response.isSuccessful) {
                    val list = response.body() ?: emptyList()
                    storeList = list

                    // 지도에 마커 찍기
                    drawMarkers()
                }
            }
            override fun onFailure(call: Call<List<Store>>, t: Throwable) {
                Toast.makeText(requireContext(), "매장 정보를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun drawMarkers() {
        if (googleMap == null || storeList.isEmpty()) return

        for (store in storeList) {
            val position = LatLng(store.lat, store.lng)

            // 타입에 따라 마커 색상 다르게 (선택사항)
            val iconColor = if (store.type == "HOSPITAL") {
                BitmapDescriptorFactory.HUE_RED
            } else {
                BitmapDescriptorFactory.HUE_BLUE
            }

            val marker = googleMap!!.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(store.name)
                    .snippet(store.type) // 스니펫에 타입 저장
                    .icon(BitmapDescriptorFactory.defaultMarker(iconColor))
            )
            // 마커 태그에 Store 객체 자체를 저장 (나중에 꺼내 쓰기 위함)
            marker?.tag = store
        }

        // 첫 번째 매장 위치로 카메라 이동
        if (storeList.isNotEmpty()) {
            val first = LatLng(storeList[0].lat, storeList[0].lng)
            googleMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(first, 14f))
        }

        // 마커 클릭 이벤트
        googleMap!!.setOnMarkerClickListener { marker ->
            val store = marker.tag as? Store
            if (store != null) {
                showStoreInfoDialog(store)
            }
            true // 이벤트 소비 (기본 동작인 지도 중심 이동 등 방지)
        }
    }

    // 매장 상세 정보 다이얼로그
    private fun showStoreInfoDialog(store: Store) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_map_store, null)

        // 뷰 바인딩
        val tvName = dialogView.findViewById<TextView>(R.id.tvStoreName)
        val tvAddress = dialogView.findViewById<TextView>(R.id.tvStoreAddress)
        val tvPhone = dialogView.findViewById<TextView>(R.id.tvStorePhone)
        val tvOpen = dialogView.findViewById<TextView>(R.id.tvStoreWeekdayTime) // id는 편의상 재사용

        tvName.text = store.name
        tvAddress.text = "주소: ${store.address}"
        tvPhone.text = "전화: ${store.phone}"
        tvOpen.text = "운영시간: ${store.openTime} ~ ${store.closeTime}"

        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("전화걸기") { _, _ ->
                startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${store.phone}")))
            }
            .setNegativeButton("닫기", null)
            .show()
    }
}