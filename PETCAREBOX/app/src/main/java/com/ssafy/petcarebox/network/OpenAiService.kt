package com.ssafy.petcarebox.network

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

// ✅ [수정] 모델 기본값을 "gpt-4o-mini"로 변경
data class OpenAiRequest(
    val model: String = "gpt-4o-mini",
    val messages: List<Message>
)

data class Message(val role: String, val content: String)

data class OpenAiResponse(val choices: List<Choice>)
data class Choice(val message: Message)

interface OpenAiApi {
    @Headers("Content-Type: application/json")
    // ✅ [수정] 문서에 명시된 정확한 GMS 엔드포인트 경로 적용
    // Base URL(https://gms.ssafy.io/gmsapi/) 뒤에 붙는 경로입니다.
    @POST("api.openai.com/v1/chat/completions")
    fun generatePlan(
        @retrofit2.http.Header("Authorization") token: String,
        @Body request: OpenAiRequest
    ): Call<OpenAiResponse>
}