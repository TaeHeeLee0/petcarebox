package com.ssafy.petcarebox.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.ssafy.petcarebox.R

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // 2초(2000ms) 뒤에 LoginActivity로 이동
        Handler(Looper.getMainLooper()).postDelayed({
            // 이동할 Intent 생성
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)

            // 뒤로가기 눌렀을 때 스플래시로 다시 안 돌아오게 종료
            finish()
        }, 2000)
    }
}