package com.cnc.toolbox.app.ai

import com.cnc.toolbox.app.ai.rag.CncRagRetriever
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

data class AiResponse(
    val text: String,
    val ragSources: List<String> = emptyList()
)

object MistralApiClient {
    private const val API_URL = "https://api.mistral.ai/v1/chat/completions"

    // Лаконичный системный промпт роли (без захардкоженных знаний)
    private const val BASE_SYSTEM_PROMPT = """
Ты — технический ИИ-ассистент оператора и наладчика станков с ЧПУ (Fanuc, Siemens Sinumerik, Haas, Heidenhain).
Отвечай технически строго, лаконично, структурированно и по существу.
Если к вопросу прикреплен контекст из базы знаний ЧПУ (RAG), строго опирайся на приведенные в нем проверенные формулы, циклы и алгоритмы диагностики.
"""

    suspend fun testConnection(apiKey: String, model: String = "ministral-14b-latest"): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Ключ API не может быть пустым"))
        }

        try {
            val url = URL(API_URL)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json")
            }

            val payload = JSONObject().apply {
                put("model", model)
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", "ping")
                    })
                })
                put("max_tokens", 5)
            }

            OutputStreamWriter(connection.outputStream, "UTF-8").use { it.write(payload.toString()) }

            val responseCode = connection.responseCode
            if (responseCode == 200) {
                Result.success("Соединение успешно установлено! Модель $model готова к работе.")
            } else {
                val errorStream = connection.errorStream
                val errorMsg = errorStream?.bufferedReader()?.use { it.readText() } ?: "Код $responseCode"
                val parsedMsg = try {
                    JSONObject(errorMsg).optString("message", errorMsg)
                } catch (e: Exception) {
                    errorMsg
                }
                when (responseCode) {
                    401 -> Result.failure(Exception("Ошибка 401: Неверный API-ключ Mistral."))
                    429 -> Result.failure(Exception("Ошибка 429: Превышен лимит запросов (Rate Limit). Подождите несколько секунд."))
                    else -> Result.failure(Exception("Ошибка $responseCode: $parsedMsg"))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception("Сетевая ошибка: ${e.localizedMessage ?: e.message}"))
        }
    }

    /**
     * Отправка запроса с динамическим RAG-поиском по базе знаний
     */
    suspend fun sendMessage(
        apiKey: String,
        model: String,
        history: List<ChatMessage>,
        userMessage: String
    ): Result<AiResponse> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("API-ключ не задан в Настройках"))
        }

        try {
            // 1. RAG RETRIEVAL: динамический поиск релевантных документов в базе знаний
            val (ragContext, sources) = CncRagRetriever.buildRagContext(userMessage, topK = 3)

            val url = URL(API_URL)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 30000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json")
            }

            // 2. RAG AUGMENTATION: дополнение системного контекста найденными документами
            val fullSystemPrompt = if (ragContext != null) {
                "$BASE_SYSTEM_PROMPT\n\n$ragContext"
            } else {
                BASE_SYSTEM_PROMPT
            }

            val messagesArray = JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", fullSystemPrompt)
                })

                val trimmedHistory = history.takeLast(6)
                for (msg in trimmedHistory) {
                    put(JSONObject().apply {
                        put("role", msg.role)
                        put("content", msg.content)
                    })
                }

                put(JSONObject().apply {
                    put("role", "user")
                    put("content", userMessage)
                })
            }

            val payload = JSONObject().apply {
                put("model", model)
                put("messages", messagesArray)
                put("max_tokens", 850)
                put("temperature", 0.15) // Минимальная температура для строгого следования контексту RAG
            }

            OutputStreamWriter(connection.outputStream, "UTF-8").use { it.write(payload.toString()) }

            val responseCode = connection.responseCode
            if (responseCode == 200) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(responseText)
                val choices = json.getJSONArray("choices")
                if (choices.length() > 0) {
                    val content = choices.getJSONObject(0).getJSONObject("message").getString("content")
                    Result.success(AiResponse(text = content, ragSources = sources))
                } else {
                    Result.failure(Exception("Пустой ответ от сервера Mistral"))
                }
            } else {
                val errorStream = connection.errorStream
                val errorMsg = errorStream?.bufferedReader()?.use { it.readText() } ?: "Код $responseCode"
                val parsedMsg = try {
                    JSONObject(errorMsg).optString("message", errorMsg)
                } catch (e: Exception) {
                    errorMsg
                }
                when (responseCode) {
                    401 -> Result.failure(Exception("Неверный API-ключ. Проверьте настройки."))
                    429 -> Result.failure(Exception("Лимит запросов исчерпан (Rate Limit 429). Повторите через несколько секунд."))
                    else -> Result.failure(Exception("Ошибка API ($responseCode): $parsedMsg"))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception("Не удалось связаться с сервером: ${e.localizedMessage}"))
        }
    }
}
