package com.ssafy.petcarebox.fragment

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.databinding.FragmentAiPlanBinding
import com.ssafy.petcarebox.dto.Pet
import com.ssafy.petcarebox.network.Message
import com.ssafy.petcarebox.network.OpenAiApi
import com.ssafy.petcarebox.network.OpenAiRequest
import com.ssafy.petcarebox.network.OpenAiResponse
import com.ssafy.petcarebox.network.RetrofitClient
import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AiPlanFragment : Fragment(R.layout.fragment_ai_plan) {

    private var _binding: FragmentAiPlanBinding? = null
    private val binding get() = _binding!!

    // SSAFY GMS 키
    private val GMS_KEY = "Bearer S14P02DF05-e5240a56-3f80-44f6-ae6c-b9cf3d0d0c07"

    private lateinit var currentPet: Pet

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAiPlanBinding.bind(view)

        loadPetInfo()

        binding.btnGenerate.setOnClickListener {
            if (!::currentPet.isInitialized) {
                Toast.makeText(context, "반려동물 정보를 불러오는 중입니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val issue = binding.etHealthIssue.text.toString().trim()
            if (issue.isEmpty()) {
                Toast.makeText(context, "건강 고민을 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // gpt-4o-mini 호출
            generatePlan(issue)
        }
    }

    private fun loadPetInfo() {
        val userId = ApplicationClass.sharedPreferencesUtil.getUser().id
        if (userId.isEmpty()) {
            Toast.makeText(context, "로그인 정보가 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        RetrofitClient.api.getPets(userId).enqueue(object : Callback<List<Pet>> {
            override fun onResponse(call: Call<List<Pet>>, response: Response<List<Pet>>) {
                if (response.isSuccessful) {
                    val pets = response.body()
                    if (!pets.isNullOrEmpty()) {
                        currentPet = pets[0]
                        updatePetUI()
                    } else {
                        binding.tvPetNameAndBreed.text = "반려동물 없음"
                        binding.tvPetDetail.text = "마이페이지에서 반려동물을 등록해주세요."
                        binding.btnGenerate.isEnabled = false
                    }
                } else {
                    Toast.makeText(context, "반려동물 정보를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Pet>>, t: Throwable) {
                Toast.makeText(context, "서버 연결 실패: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updatePetUI() {
        binding.tvPetNameAndBreed.text = "${currentPet.name} (${currentPet.breed})"
        binding.tvPetDetail.text = "${currentPet.age}살 · ${currentPet.weight}kg"

        if (currentPet.type.equals("CAT", ignoreCase = true)) {
            binding.ivPetProfile.setImageResource(R.drawable.icon_cat)
        } else {
            binding.ivPetProfile.setImageResource(R.drawable.icon_dog)
        }
    }

    private fun generatePlan(issue: String) {
        // 1. UI 상태 변경 (로딩 시작)
        binding.progressBar.visibility = View.VISIBLE
        binding.btnGenerate.isEnabled = false

        // [수정] 결과창을 미리 보이게 하고, 안내 문구를 설정합니다.
        binding.tvResult.visibility = View.VISIBLE
        binding.tvResult.text = "AI가 꼼꼼하게 맞춤 플랜을 생성 중입니다...\n최대 1~2분이 소요될 수 있습니다. 잠시만 기다려주세요! 🐾"

        val petTypeName = if (currentPet.type.equals("DOG", ignoreCase = true)) "강아지" else "고양이"

        val prompt = """
            [반려동물 정보]
            - 이름: ${currentPet.name}
            - 종: $petTypeName (${currentPet.breed})
            - 나이: ${currentPet.age}살
            - 몸무게: ${currentPet.weight}kg
            
            [보호자의 고민]
            "$issue"
            
            위 정보를 바탕으로 수의학적 관점에서 1주일치 식단과 케어 플랜을 작성해줘.
            답변은 한국어로 친절하게 해줘.
        """.trimIndent()

        // 타임아웃 120초(2분) 설정
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(120, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://gms.ssafy.io/gmsapi/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(OpenAiApi::class.java)

        val request = OpenAiRequest(
            model = "gpt-4o-mini",
            messages = listOf(
                Message("developer", "당신은 반려동물 헬스케어 전문가 AI입니다."),
                Message("user", prompt)
            )
        )

        api.generatePlan(GMS_KEY, request).enqueue(object : Callback<OpenAiResponse> {
            override fun onResponse(call: Call<OpenAiResponse>, response: Response<OpenAiResponse>) {
                // 로딩 종료
                binding.progressBar.visibility = View.GONE
                binding.btnGenerate.isEnabled = true

                if (response.isSuccessful && response.body() != null) {
                    val choices = response.body()!!.choices
                    if (choices.isNotEmpty()) {
                        // 결과가 도착하면 안내 문구가 실제 답변으로 바뀝니다.
                        binding.tvResult.text = choices[0].message.content
                    }
                } else {
                    binding.tvResult.text = "오류 발생: ${response.code()} ${response.message()}"
                }
            }

            override fun onFailure(call: Call<OpenAiResponse>, t: Throwable) {
                // 로딩 종료
                binding.progressBar.visibility = View.GONE
                binding.btnGenerate.isEnabled = true

                // 에러 메시지 표시
                binding.tvResult.text = "네트워크 오류가 발생했습니다.\n다시 시도해주세요.\n(${t.message})"
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}