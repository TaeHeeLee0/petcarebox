package com.ssafy.petcarebox.fragment

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.petcarebox.ApplicationClass // ApplicationClass import 필요
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.adapter.ChatAdapter
import com.ssafy.petcarebox.chat.ChatBot
import com.ssafy.petcarebox.chat.ChatText
import com.ssafy.petcarebox.databinding.FragmentAiChatBinding
import com.ssafy.petcarebox.llm.Helper
import com.ssafy.petcarebox.llm.RagSystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatBotFragment : Fragment(R.layout.fragment_ai_chat) {

    private var _binding: FragmentAiChatBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ChatAdapter
    private var isInit = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAiChatBinding.bind(view)

        adapter = ChatAdapter(mutableListOf())
        binding.rvChat.adapter = adapter

        // [수정 1] 화면 깜빡임/떨림 방지 (필수!)
        binding.rvChat.itemAnimator = null

        binding.rvChat.layoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }

        // 1. 모델 초기화 & RAG 데이터 로드
        lifecycleScope.launch {
            withContext(Dispatchers.Default) {
                Helper.initialize(requireContext()) { msg, ok ->
                    lifecycleScope.launch(Dispatchers.Main) {
                        if (isAdded) {
                            isInit = ok

                            // ✅ [수정 2] 모델 로드 후, 반려동물 이름으로 환영 문구 설정
                            if (ok) {
                                val user = ApplicationClass.sharedPreferencesUtil.getUser()
                                val petName = if (user.petName.isNotEmpty()) user.petName else "반려동물"
                                binding.tvModel.text = "${petName}의 고민, 무엇이든 물어보세요! 🐾"
                            } else {
                                binding.tvModel.text = "모델 로드 실패: $msg"
                            }
                        }
                    }
                }
            }
        }

        binding.btnSend.setOnClickListener {
            val userText = binding.etInput.text.toString().trim()
            if (userText.isEmpty()) return@setOnClickListener

            // [UI] 사용자 말풍선 추가
            adapter.addChat(ChatText("나", userText))
            binding.etInput.setText("")
            // 사용자가 보낼 때는 부드럽게 올라가도 됨
            binding.rvChat.smoothScrollToPosition(adapter.itemCount - 1)

            if (!isInit) {
                Toast.makeText(requireContext(), "모델 로딩 중입니다...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // [UI] 입력 잠금 및 봇 로딩 말풍선
            binding.btnSend.isEnabled = false
            binding.etInput.isEnabled = false
            val botPos = adapter.addChat(ChatBot("펫케어 AI", "답변 생성 중..."))
            // 봇 말풍선이 생길 때도 부드럽게
            binding.rvChat.smoothScrollToPosition(adapter.itemCount - 1)

            // 2. 컨텍스트 구성
            val contextData = buildContextString(userText)

            val user = ApplicationClass.sharedPreferencesUtil.getUser()


            // 3. LLM 추론 요청
            Helper.runInference(
                input = userText,
                retrievedInfo = contextData,
                healthIssue = user.petHealthIssue,
                resultListener = { partial, done ->
                    lifecycleScope.launch(Dispatchers.Main) {
                        if (!isAdded) return@launch

                        if (!done) {
                            adapter.updatePartialChat(ChatBot("펫케어 AI", partial), botPos)
                            // ✅ [수정 3] 생성 중에는 애니메이션 없이 즉시 이동 (떨림 방지)
                            binding.rvChat.scrollToPosition(adapter.itemCount - 1)
                        } else {
                            if (partial.isNotEmpty()) {
                                adapter.updatePartialChat(ChatBot("펫케어 AI", partial), botPos)
                            }
                            // 답변 완료 후에는 부드럽게 정렬 확인
                            binding.rvChat.smoothScrollToPosition(adapter.itemCount - 1)

                            binding.btnSend.isEnabled = true
                            binding.etInput.isEnabled = true
                        }
                    }
                }
            )
        }
    }

    // 사용자 정보와 RAG 검색 결과를 합쳐서 하나의 문자열로 만드는 함수
    private fun buildContextString(query: String): String {
        val sb = StringBuilder()

        // 1) 로그인한 사용자 정보 가져오기 (ApplicationClass의 SharedPreferencesUtil 사용 가정)
        val user = ApplicationClass.sharedPreferencesUtil.getUser()

        // 2) 사용자 정보 포맷팅
        sb.append("[현재 로그인한 사용자 정보]\n")
        sb.append("- 이름: ${user.name}\n") // 예: 김싸피
        sb.append("- 보유 스탬프: ${user.stamps}개\n")
        // User.kt에 있는 펫 정보 활용
        if (user.petName.isNotEmpty()) {
            sb.append("- 반려동물: ${user.petName} (${user.petType})\n")
        }
        sb.append("\n")

        // 3) 질문과 관련된 지식 검색 (RAG)
        val ragResult = RagSystem.search(query)
        if (!ragResult.isNullOrEmpty()) {
            sb.append("[관련 지식 가이드]\n")
            sb.append(ragResult)
        }

        return sb.toString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}