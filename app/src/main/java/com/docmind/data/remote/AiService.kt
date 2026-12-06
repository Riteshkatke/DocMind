package com.docmind.data.remote

import com.docmind.data.settings.SettingsRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AiConfigurationException : IllegalStateException("Configure a secure backend URL in Settings before using AI features.")

interface AiService {
    suspend fun summarize(title: String, content: String, mode: String): SummaryResponse
    suspend fun ask(title: String, question: String, context: String): QuestionResponse
}

class BackendAiService @Inject constructor(
    private val api: AiApi,
    private val settings: SettingsRepository
) : AiService {
    override suspend fun summarize(title: String, content: String, mode: String): SummaryResponse {
        val baseUrl = settings.backendUrl.first().trim().trimEnd('/')
        if (baseUrl.isBlank()) throw AiConfigurationException()
        return api.summarize("$baseUrl/v1/documents/summarize", SummaryRequest(title, content, mode))
    }

    override suspend fun ask(title: String, question: String, context: String): QuestionResponse {
        val baseUrl = settings.backendUrl.first().trim().trimEnd('/')
        if (baseUrl.isBlank()) throw AiConfigurationException()
        return api.ask("$baseUrl/v1/documents/ask", QuestionRequest(title, question, context))
    }
}
