package com.ssafy.petcarebox.fragment

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.activity.LoginActivity
import com.ssafy.petcarebox.databinding.FragmentJoinBinding
import com.ssafy.petcarebox.dto.JoinRequest
import com.ssafy.petcarebox.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class JoinFragment : Fragment() {

    private var _binding: FragmentJoinBinding? = null
    private val binding get() = _binding!!
    private lateinit var loginActivity: LoginActivity

    // 아이디 중복 확인 여부
    private var isIdChecked = false
    private var checkedId = ""

    override fun onAttach(context: Context) {
        super.onAttach(context)
        loginActivity = context as LoginActivity
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJoinBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. 초기화
        setupBreedSpinner(R.array.dog_breeds)

        // 2. 리스너 설정
        initListeners()

        // 3. 아이디 변경 감지 (변경 시 중복확인 해제)
        initIdWatcher()
    }

    private fun setupBreedSpinner(arrayResId: Int) {
        val items = resources.getStringArray(arrayResId)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, items)
        binding.spinnerBreed.adapter = adapter
    }

    private fun initListeners() {
        // [New] 아이디 중복 확인 버튼
        binding.btnConfirm.setOnClickListener {
            val id = binding.editTextJoinID.text.toString().trim()
            if (id.isEmpty()) {
                Toast.makeText(requireContext(), "아이디를 입력하세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            checkId(id)
        }

        binding.rbDog.setOnClickListener { setupBreedSpinner(R.array.dog_breeds) }
        binding.rbCat.setOnClickListener { setupBreedSpinner(R.array.cat_breeds) }

        binding.btnJoin.setOnClickListener {
            join()
        }
    }

    // [New] 아이디 중복 체크 (서버 통신)
    private fun checkId(id: String) {
        RetrofitClient.api.checkId(id).enqueue(object : Callback<Boolean> {
            override fun onResponse(call: Call<Boolean>, response: Response<Boolean>) {
                if (response.isSuccessful) {
                    val isAvailable = response.body() ?: false

                    if (isAvailable) {
                        // [성공] 사용 가능 -> 초록색
                        isIdChecked = true
                        checkedId = id
                        binding.btnConfirm.backgroundTintList =
                            ContextCompat.getColorStateList(requireContext(), android.R.color.holo_green_dark)
                        Toast.makeText(requireContext(), "사용 가능한 아이디입니다.", Toast.LENGTH_SHORT).show()
                    } else {
                        // [실패] 중복됨 -> 빨간색 (시각적 피드백 추가!)
                        isIdChecked = false
                        binding.btnConfirm.backgroundTintList =
                            ContextCompat.getColorStateList(requireContext(), android.R.color.holo_red_dark)
                        Toast.makeText(requireContext(), "이미 사용 중인 아이디입니다.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            override fun onFailure(call: Call<Boolean>, t: Throwable) {
                Toast.makeText(requireContext(), "서버 연결 실패", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun join() {
        val id = binding.editTextJoinID.text.toString().trim()
        val pw = binding.editTextJoinPW.text.toString().trim()
        val name = binding.editTextJoinName.text.toString().trim()

        // 아이디 중복 체크 여부 확인
        if (!isIdChecked || id != checkedId) {
            Toast.makeText(requireContext(), "아이디 중복 확인을 해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val petName = binding.etPetName.text.toString().trim()
        val petType = if (binding.rbDog.isChecked) "DOG" else "CAT"
        var petBreed = binding.spinnerBreed.selectedItem.toString()
        if (petBreed == "품종을 선택하세요") petBreed = "믹스"

        val petAgeStr = binding.etPetAge.text.toString().trim()
        val petWeightStr = binding.etPetWeight.text.toString().trim()

        if (pw.isEmpty() || name.isEmpty()) {
            Toast.makeText(requireContext(), "필수 정보를 모두 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val petAge = if (petAgeStr.isNotEmpty()) petAgeStr.toInt() else 0
        val petWeight = if (petWeightStr.isNotEmpty()) petWeightStr.toDouble() else 0.0

        val request = JoinRequest(id, pw, name, petName, petType, petBreed, petAge, petWeight)

        RetrofitClient.api.join(request).enqueue(object : Callback<String> {
            override fun onResponse(call: Call<String>, response: Response<String>) {
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "회원가입 완료! 로그인 해주세요.", Toast.LENGTH_SHORT).show()
                    loginActivity.openFragment(1)
                } else {
                    Toast.makeText(requireContext(), "가입 실패", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<String>, t: Throwable) {
                Toast.makeText(requireContext(), "서버 연결 실패", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun initIdWatcher() {
        binding.editTextJoinID.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s.toString().trim() != checkedId) {
                    isIdChecked = false
                    // 버튼 색 원래대로 (갈색)
                    binding.btnConfirm.backgroundTintList =
                        ContextCompat.getColorStateList(requireContext(), R.color.brown) // brown 색상이 없으면 #8B5A2B 직접 지정
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}