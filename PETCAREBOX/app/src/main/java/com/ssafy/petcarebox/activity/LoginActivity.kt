package com.ssafy.petcarebox.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.FragmentManager
import com.ssafy.petcarebox.ApplicationClass.Companion.sharedPreferencesUtil
import com.ssafy.petcarebox.databinding.ActivityLoginBinding
import com.ssafy.petcarebox.fragment.JoinFragment
import com.ssafy.petcarebox.fragment.LoginFragment

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 키보드(IME) + 시스템바 인셋을 동시에 처리
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                maxOf(imeInsets.bottom, systemBars.bottom)
            )
            insets
        }

        // 이미 로그인한 사용자면 바로 메인으로 이동
        val user = sharedPreferencesUtil.getUser()
        if (!user.id.isNullOrEmpty()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // 기본 화면 (로그인 프래그먼트)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(binding.frameLayoutLogin.id, LoginFragment())
                .commit()
        }
    }

    /** 프래그먼트 전환 **/
    fun openFragment(index: Int) {
        val transaction = supportFragmentManager.beginTransaction()
        when (index) {
            1 -> transaction.replace(binding.frameLayoutLogin.id, LoginFragment())
            2 -> transaction.replace(binding.frameLayoutLogin.id, JoinFragment()).addToBackStack(null)
            3 -> {
                supportFragmentManager.popBackStack(
                    null,
                    FragmentManager.POP_BACK_STACK_INCLUSIVE
                )
                transaction.replace(binding.frameLayoutLogin.id, LoginFragment())
            }
        }
        transaction.commit()
    }
}
