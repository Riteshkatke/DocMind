package com.docmind.data.remote

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Url

data class SummaryRequest(
    val documentTitle: String,
    val content: String,
    val mode: String
)

data class SummaryResponse(
    val description: String? = null,
    val summary: String? = null,
    val mainTopics: List<String> = emptyList(),
    val importantPoints: List<String> = emptyList(),
    val keyTakeaways: List<String> = emptyList(),
    val keywords: List<String> = emptyList()
)

data class QuestionRequest(
    val documentTitle: String,
    val question: String,
    val context: String
)

data class QuestionResponse(val answer: String)

interface AiApi {
    @POST
    suspend fun summarize(@Url url: String, @Body request: SummaryRequest): SummaryResponse

    @POST
    suspend fun ask(@Url url: String, @Body request: QuestionRequest): QuestionResponse
}
