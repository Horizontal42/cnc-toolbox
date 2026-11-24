package com.cnc.toolbox.app.ai

import com.cnc.toolbox.app.AppSettingsState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class ChatMessage(
    val role: String, // "system", "user", "assistant"
    val content: String
)

data class CitationItem(
    val title: String,
    val docId: String = "",
    val sectionId: String = "",
    val sectionTitle: String = "",
    val breadcrumbs: String = "",
    val url: String? = null
)

data class AiResponse(
    val text: String,
    val provider: String = "gemini",
    val model: String = "gemini-3.8-flash",
    val citations: List<CitationItem> = emptyList(),
    val ragSources: List<String> = emptyList()
)

object CncRagApiClient {

    /**
     * Проверка подключения к онлайн RAG серверу и выбранной модели
     */
    suspend fun testConnection(baseUrl: String, model: String = "gemini-3.8-flash"): Result<String> = withContext(Dispatchers.IO) {
        val trimmedUrl = baseUrl.trimEnd('/')
        try {
            // 1. Проверка доступности сервера
            val healthUrl = URL("$trimmedUrl/api/v1/health")
            val healthConn = (healthUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("Accept", "application/json")
            }

            if (healthConn.responseCode != 200) {
                return@withContext Result.failure(Exception("Сервер недоступен (HTTP ${healthConn.responseCode})"))
            }

            // 2. Тестовый пинг модели через RAG API
            val chatUrl = URL("$trimmedUrl/api/v1/chat")
            val chatConn = (chatUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 12000
                readTimeout = 20000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
            }

            val payload = JSONObject().apply {
                put("query", "Пинг связи")
                put("model", model)
            }

            OutputStreamWriter(chatConn.outputStream, "UTF-8").use { it.write(payload.toString()) }

            val responseCode = chatConn.responseCode
            if (responseCode == 200) {
                val respText = chatConn.inputStream.bufferedReader().use { it.readText() }
                val respJson = JSONObject(respText)
                val prov = respJson.optString("provider", "online")
                val mod = respJson.optString("model", model)
                Result.success("Связь с сервером установлена! Модель: $mod ($prov)")
            } else {
                val err = chatConn.errorStream?.bufferedReader()?.use { it.readText() } ?: "HTTP $responseCode"
                Result.failure(Exception("Ошибка сервера ($responseCode): $err"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка соединения с $baseUrl: ${e.localizedMessage ?: e.message}"))
        }
    }

    /**
     * Отправка запроса на онлайн сервер CNC RAG Service
     */
    suspend fun sendMessage(
        baseUrl: String = AppSettingsState.backendUrl.value,
        model: String = AppSettingsState.selectedAiModel.value,
        history: List<ChatMessage>,
        userMessage: String
    ): Result<AiResponse> = withContext(Dispatchers.IO) {
        val trimmedUrl = baseUrl.trimEnd('/')
        try {
            val url = URL("$trimmedUrl/api/v1/chat")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 45000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
            }

            val historyArray = JSONArray()
            history.takeLast(10).forEach { msg ->
                historyArray.put(JSONObject().apply {
                    put("role", msg.role)
                    put("content", msg.content)
                })
            }

            val payload = JSONObject().apply {
                put("query", userMessage)
                put("model", model)
                if (historyArray.length() > 0) {
                    put("history", historyArray)
                }
            }

            OutputStreamWriter(connection.outputStream, "UTF-8").use { it.write(payload.toString()) }

            val responseCode = connection.responseCode
            if (responseCode == 200) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(responseText)
                val answer = json.optString("answer", "")
                val provider = json.optString("provider", "server")
                val responseModel = json.optString("model", model)

                val citationsArray = json.optJSONArray("citations") ?: JSONArray()
                val citationsList = mutableListOf<String>()
                val detailedCitations = mutableListOf<CitationItem>()
                for (i in 0 until citationsArray.length()) {
                    val c = citationsArray.getJSONObject(i)
                    val title = c.optString("doc_title", "")
                    val docId = c.optString("doc_id", "")
                    val secId = c.optString("section_id", "")
                    val secTitle = c.optString("section_title", "")
                    val bc = c.optString("breadcrumbs", "")
                    val isWeb = docId == "web_search" || bc.startsWith("http://") || bc.startsWith("https://")
                    val url = if (isWeb && (bc.startsWith("http://") || bc.startsWith("https://"))) bc else null

                    val displayTitle = if (url != null) {
                        if (title.isNotBlank()) title else url
                    } else if (secTitle.isNotBlank()) {
                        val shortDoc = if (title.contains(":")) title.split(":").first().trim() else title
                        "$secTitle ($shortDoc)"
                    } else {
                        val cleanBc = if (bc.isNotBlank()) bc.split(">").last().trim() else ""
                        if (cleanBc.isNotBlank() && cleanBc != title) "$title › $cleanBc" else title
                    }

                    if (displayTitle.isNotBlank()) {
                        citationsList.add(displayTitle)
                        detailedCitations.add(
                            CitationItem(
                                title = displayTitle,
                                docId = docId,
                                sectionId = secId,
                                sectionTitle = secTitle,
                                breadcrumbs = bc,
                                url = url
                            )
                        )
                    }
                }

                Result.success(
                    AiResponse(
                        text = answer,
                        provider = provider,
                        model = responseModel,
                        citations = detailedCitations,
                        ragSources = citationsList.distinct()
                    )
                )
            } else {
                val errorStream = connection.errorStream
                val errorMsg = errorStream?.bufferedReader()?.use { it.readText() } ?: "Код $responseCode"
                val parsedMsg = try {
                    JSONObject(errorMsg).optString("detail", errorMsg)
                } catch (_: Exception) {
                    errorMsg
                }
                Result.failure(Exception("Ошибка сервера ($responseCode): $parsedMsg"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Сетевая ошибка: ${e.localizedMessage ?: e.message}"))
        }
    }
}

// Псевдоним для совместимости со старыми вызовами
object MistralApiClient {
    suspend fun testConnection(apiKey: String, model: String = "gemini-3.8-flash"): Result<String> {
        return CncRagApiClient.testConnection(AppSettingsState.backendUrl.value, model)
    }

    suspend fun sendMessage(
        apiKey: String,
        model: String,
        history: List<ChatMessage>,
        userMessage: String
    ): Result<AiResponse> {
        return CncRagApiClient.sendMessage(
            baseUrl = AppSettingsState.backendUrl.value,
            model = model,
            history = history,
            userMessage = userMessage
        )
    }
}
