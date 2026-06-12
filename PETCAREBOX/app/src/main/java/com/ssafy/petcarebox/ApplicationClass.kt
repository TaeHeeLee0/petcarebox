package com.ssafy.petcarebox

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.ssafy.petcarebox.util.SharedPreferencesUtil

//private const val TAG = "ApplicationClass_싸피"
class ApplicationClass : Application() {

    companion object {
        lateinit var sharedPreferencesUtil: SharedPreferencesUtil
        private const val TAG = "App_싸피"

        @Volatile
        var cartClearRequested: Boolean = false

        const val PREFS_NAME = "petcarebox_prefs"
        const val KEY_CART_CLEAR_PENDING = "CART_CLEAR_PENDING"
    }

    override fun onCreate() {
        super.onCreate()
        sharedPreferencesUtil = SharedPreferencesUtil(this)

        try {
            // ✅ Firebase 초기화 시도
            val app = FirebaseApp.initializeApp(this)
            if (app == null) {
                Log.w(TAG, "FirebaseApp 초기화 실패 (google-services.json / Gradle 설정 확인 필요)")
                return
            }

            // ✅ 초기화 성공했을 때만 토큰 요청
            FirebaseMessaging.getInstance().token
                .addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        Log.w(TAG, "FCM 토큰 가져오기 실패", task.exception)
                        return@addOnCompleteListener
                    }

                    val token = task.result
                    Log.d(TAG, "FCM 토큰(App에서): $token")
                    sharedPreferencesUtil.setFcmToken(token)
                }

        } catch (e: Exception) {
            Log.w(TAG, "Firebase 초기화 중 예외 발생", e)
        }
    }
}
