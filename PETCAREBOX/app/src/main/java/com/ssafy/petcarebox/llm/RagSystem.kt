package com.ssafy.petcarebox.llm

import android.content.Context
import android.util.Log
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader

data class QaItem(
    val keywords: List<String>,
    val answer: String
)

object RagSystem {
    private const val TAG = "RagSystem"
    private var qaList: MutableList<QaItem> = mutableListOf()

    // 1. 앱 시작 시(또는 챗봇 진입 시) JSON 데이터 로드
    fun loadKnowledge(context: Context) {
        if (qaList.isNotEmpty()) return // 이미 로드됨

        try {
            val inputStream = context.assets.open("qa_data.json")
            val reader = BufferedReader(InputStreamReader(inputStream))
            val sb = StringBuilder()
            var line: String? = reader.readLine()
            while (line != null) {
                sb.append(line)
                line = reader.readLine()
            }
            reader.close()

            // JSON 파싱
            val jsonArray = JSONArray(sb.toString())
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val answer = obj.getString("answer")
                val keywordsArr = obj.getJSONArray("keywords")
                val keywords = mutableListOf<String>()
                for (j in 0 until keywordsArr.length()) {
                    keywords.add(keywordsArr.getString(j))
                }
                qaList.add(QaItem(keywords, answer))
            }
            Log.d(TAG, "Knowledge loaded: ${qaList.size} items")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to load qa_data.json", e)
        }
    }

    // 2. 사용자 질문과 가장 관련 있는 정보 검색 (간단한 키워드 매칭)
    fun search(query: String): String? {
        if (qaList.isEmpty()) return null

        // 1. 질문에서 키워드 추출 (조사 제거 등 전처리 필요하지만 일단 간단히)
        val queryTokens = query.split(" ", "?", ".", "!", ",", "\n")
            .filter { it.trim().length >= 2 }

        // 🚨 [강력 필터] 질문이 '강아지' 관련이면 '고양이' 키워드 데이터는 아예 배제
        val isDogQuery = query.contains("강아지") || query.contains("개") || query.contains("멍") || query.contains("독")
        val isCatQuery = query.contains("고양이") || query.contains("냥") || query.contains("묘") || query.contains("캣")

        var bestMatchItem: QaItem? = null
        var maxScore = 0

        for (item in qaList) {
            // 강아지 질문인데 아이템 키워드에 '고양이'가 있으면 -> 탈락
            if (isDogQuery && item.keywords.any { it.contains("고양이") || it.contains("냥") }) continue

            // 고양이 질문인데 아이템 키워드에 '강아지'가 있으면 -> 탈락
            if (isCatQuery && item.keywords.any { it.contains("강아지") || it.contains("견") }) continue

            // 점수 계산 (단어 매칭 개수)
            var score = 0
            for (token in queryTokens) {
                for (keyword in item.keywords) {
                    if (token.contains(keyword) || keyword.contains(token)) {
                        score++
                    }
                }
            }

            if (score > maxScore) {
                maxScore = score
                bestMatchItem = item
            }
        }

        // 검색된 내용이 없으면 null 리턴 -> AI가 일반 지식으로 답변하도록 유도
        return if (maxScore > 0) bestMatchItem?.answer else null
    }
}