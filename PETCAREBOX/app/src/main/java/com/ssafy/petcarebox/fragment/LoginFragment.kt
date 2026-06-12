package com.ssafy.petcarebox.fragment

import com.ssafy.petcarebox.dto.LoginResponse
import com.ssafy.petcarebox.dto.User
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.activity.LoginActivity
import com.ssafy.petcarebox.activity.MainActivity
import com.ssafy.petcarebox.databinding.FragmentLoginBinding
import com.ssafy.petcarebox.dto.LoginRequest
import com.ssafy.petcarebox.network.RetrofitClient
// 네트워크 통신 라이브러리 (Retrofit)
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// 로그인 화면
private const val TAG = "LoginFragment_싸피"

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding: FragmentLoginBinding
        get() = _binding!!

    private lateinit var loginActivity: LoginActivity

    override fun onAttach(context: Context) {
        super.onAttach(context)
        loginActivity = context as LoginActivity
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListener()
    }

    private fun initListener() {
        binding.btnLogin.setOnClickListener {
            val id = binding.editTextLoginID.text.toString().trim()
            val pw = binding.editTextLoginPW.text.toString().trim()

            if (id.isEmpty() || pw.isEmpty()) {
                Toast.makeText(requireContext(), "아이디와 비밀번호를 입력하세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // [변경] 서버로 로그인 요청 보내기
            val request = LoginRequest(id, pw)

            RetrofitClient.api.login(request).enqueue(object : Callback<LoginResponse> {
                override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null) {
                            android.util.Log.d("LoginCheck", "서버에서 받은 특이사항: ${body.petHealthIssue}")
                            // [New] 서버에서 받은 petName, petType을 User 객체에 저장
                            val user = User(
                                id = body.id,
                                name = body.name,
                                pass = pw,
                                stamps = body.stamps,
                                petName = body.petName ?: "", // null 처리
                                petType = body.petType ?: "dog",
                                petHealthIssue = body.petHealthIssue ?: ""
                            )
                            ApplicationClass.sharedPreferencesUtil.putUser(user)

                            // 메인 화면으로 이동
                            val intent = Intent(requireContext(), MainActivity::class.java)
                            startActivity(intent)
                            requireActivity().finish()
                        }
                    } else {
                        // 서버가 400, 500 에러 등을 보냄 (로그인 실패)
                        Toast.makeText(requireContext(), "아이디 또는 비밀번호가 올바르지 않습니다.", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    // 통신 자체가 실패 (서버 꺼짐, 인터넷 연결 안됨 등)
                    Toast.makeText(requireContext(), "서버 연결 실패: ${t.message}", Toast.LENGTH_SHORT).show()
                    t.printStackTrace()
                }
            })
        }

        // 회원가입 버튼은 일단 유지 (나중에 서버 연동 필요)
        binding.btnJoin.setOnClickListener {
            loginActivity.openFragment(2)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
