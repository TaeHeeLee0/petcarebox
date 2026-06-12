package com.ssafy.petcarebox.llm

import android.content.Context
import android.util.Log
import com.google.mediapipe.tasks.genai.llminference.GraphOptions
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession
import java.io.File

private const val TAG = "PetCareBoxLlmHelper"
private const val MODEL_FILE_NAME = "gemma3-1b-it-int4.litertlm" // 모델명 확인

private const val DEFAULT_MAX_TOKEN = 1024 // 답변 길이 약간 늘림
private const val DEFAULT_TOPK = 40
private const val DEFAULT_TOPP = 0.8f // 조금 더 명확한 답변을 위해 낮춤
private const val DEFAULT_TEMPERATURE = 0.8f

typealias ResultListener = (partialResult: String, done: Boolean) -> Unit

object Helper {
    private var engine: LlmInference? = null
    private var session: LlmInferenceSession? = null

    // 페르소나 설정
    private const val SYSTEM_INSTRUCTION = """
    당신은 반려동물 케어 서비스 '펫케어 박스'의 AI 상담원입니다.
    
    [절대 규칙]
    1. 사용자의 질문에 **즉시 구체적인 상품이나 방법을 추천**하세요.
    2. **"어떤 걸 좋아하시나요?", "추천해 드릴까요?" 같은 되묻는 질문은 금지합니다.**
    3. [참고 정보]가 있다면 그 내용을 요약해서 말해주고, 없다면 당신이 아는 일반적인 지식으로 '오리고기 져키', '덴탈껌' 같은 구체적인 예시를 3가지 이상 들어주세요.
    4. 질문자가 '강아지'를 언급했다면 절대 '고양이' 정보를 섞지 마세요.
    5. 의학적 조언이 필요해 보이면 "정확한 진단은 수의사와 상담하세요"라고 덧붙이세요.
    """

    fun initialize(context: Context, onDone: (String, Boolean) -> Unit) {
        Log.d(TAG, "initialize()")

        // 1. RAG 데이터 로드
        RagSystem.loadKnowledge(context)

        // 2. 모델 파일 준비 (내부 저장소 확인 -> 없으면 Assets에서 복사)
        val modelFile = File(context.filesDir, MODEL_FILE_NAME)

        if (!modelFile.exists()) {
            Log.d(TAG, "모델 파일이 내부 저장소에 없습니다. Assets에서 복사를 시도합니다.")
            val success = copyModelFromAssets(context, MODEL_FILE_NAME, modelFile)
            if (!success) {
                onDone("모델 파일 복사 실패. Assets에 파일이 있는지 확인하세요.", false)
                return
            }
        } else {
            Log.d(TAG, "모델 파일이 이미 존재합니다: ${modelFile.path}")
        }

        // 3. 모델 로드 및 추론 엔진 생성
        try {
            val options = LlmInference.LlmInferenceOptions.builder()
                .setModelPath(modelFile.path)
                .setMaxTokens(DEFAULT_MAX_TOKEN)
                .setPreferredBackend(LlmInference.Backend.GPU) // GPU 사용
                .setMaxNumImages(0)
                .build()

            engine = LlmInference.createFromOptions(context, options)
            createSession()

            onDone("모델 로드 완료! 챗봇을 시작할 수 있습니다.", true)
        } catch (e: Exception) {
            Log.e(TAG, "initialize failed", e)
            onDone("모델 로드 실패: ${e.message}\n(GPU 미지원 기기일 수 있습니다)", false)
        }
    }

    // 📂 Assets에서 내부 저장소로 파일 복사하는 함수
    private fun copyModelFromAssets(context: Context, fileName: String, destFile: File): Boolean {
        return try {
            context.assets.open(fileName).use { inputStream ->
                destFile.outputStream().use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            Log.d(TAG, "모델 복사 성공: ${destFile.length()} bytes")
            true
        } catch (e: Exception) {
            Log.e(TAG, "모델 복사 중 오류 발생", e)
            false
        }
    }

    // retrievedInfo 파라미터 추가
    fun runInference(
        input: String,
        retrievedInfo: String? = null,
        healthIssue: String = "", // ✅ [추가] 펫 특이사항
        resultListener: ResultListener
    ) {
        val s = session ?: run {
            resultListener("", true)
            return
        }

        try {
            resetSession()

            val fullPrompt = StringBuilder()

            fullPrompt.append("<start_of_turn>user\n")

            // ✅ [수정] 시스템 지침과 함께 특이사항을 프롬프트에 주입
            fullPrompt.append(SYSTEM_INSTRUCTION).append("\n")

            if (healthIssue.isNotEmpty()) {
                fullPrompt.append("\n[반려동물 특이사항]\n")
                fullPrompt.append("현재 상담 중인 반려동물은 **$healthIssue** 상태입니다. 답변 시 이 점을 반드시 고려하여 안전한 조언을 해주세요.\n")
                Log.d(TAG, "Health Issue Applied: $healthIssue")
            }

            if (!retrievedInfo.isNullOrEmpty()) {
                fullPrompt.append("\n[참고 정보]\n$retrievedInfo\n")
                Log.d(TAG, "RAG Context Applied: $retrievedInfo")
            }

            fullPrompt.append("\n질문: $input<end_of_turn>\n<start_of_turn>model\n")

            session?.addQueryChunk(fullPrompt.toString())
            session?.generateResponseAsync(resultListener)
        } catch (e: Exception) {
            Log.e(TAG, "runInference failed", e)
            resultListener("\n(오류 발생: ${e.message})", true)
        }
    }

    private fun createSession() {
        val eng = engine ?: return
        session = LlmInferenceSession.createFromOptions(
            eng,
            LlmInferenceSession.LlmInferenceSessionOptions.builder()
                .setTopK(DEFAULT_TOPK)
                .setTopP(DEFAULT_TOPP)
                .setTemperature(DEFAULT_TEMPERATURE)
                .setGraphOptions(
                    GraphOptions.builder()
                        .setEnableVisionModality(false)
                        .build()
                )
                .build()
        )
    }

    private fun resetSession() {
        try {
            session?.close()
            createSession()
        } catch (e: Exception) {
            Log.e(TAG, "resetSession failed", e)
        }
    }

    fun cleanUp() {
        try { session?.close() } catch (_: Exception) {}
        try { engine?.close() } catch (_: Exception) {}
        session = null
        engine = null
    }
}