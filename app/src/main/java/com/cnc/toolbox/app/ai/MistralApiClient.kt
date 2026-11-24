package com.cnc.toolbox.app.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class ChatMessage(
    val role: String, // "system", "user", "assistant"
    val content: String
)

object MistralApiClient {
    private const val API_URL = "https://api.mistral.ai/v1/chat/completions"

    private const val SYSTEM_PROMPT = """
Ты — профессиональный ИИ-ассистент оператора и наладчика станков с ЧПУ (Fanuc, Siemens Sinumerik, Haas, Heidenhain).
Твоя главная задача: оперативная помощь наладчику на стойке, расшифровка ошибок станка (Alarm codes), пояснение синтаксиса кадров и циклов, безопасные рекомендации по резанию.

ПРАВИЛА БЕЗОПАСНОСТИ И ТОЧНОСТИ:
1. Безопасность станка и оператора всегда на первом месте. При любых примерах программ напоминай о первом прогоне на холостом ходу (Single Block / Dry Run / Z-offset).
2. Для токарных циклов Fanuc G76 используй ТОЛЬКО стандартный 2-строчный формат Fanuc 0i:
   Строка 1: G76 P(m)(r)(a) Q(мин_съем_мкм) R(припуск_мм)
   Строка 2: G76 X(внутр_диаметр) Z(длина) P(высота_профиля_мкм) Q(первый_съем_мкм) F(шаг_мм)
3. Для Siemens Sinumerik указывай правильные циклы (CYCLE95, CYCLE97, CYCLE83, CYCLE84, TRANS, AROT).
4. Для Heidenhain отвечай в диалоговом формате Klartext (L, CC, C, CYCL DEF).
5. Отвечай структурированно, кратко и по существу, используй списки и выделение кода.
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

    suspend fun sendMessage(
        apiKey: String,
        model: String,
        history: List<ChatMessage>,
        userMessage: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("API-ключ не задан в Настройках"))
        }

        try {
            val url = URL(API_URL)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 30000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json")
            }

            val messagesArray = JSONArray().apply {
                // Системный промпт
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", SYSTEM_PROMPT)
                })

                // Предыдущая история диалога (до 6 последних сообщений для экономии токенов и лимитов)
                val trimmedHistory = history.takeLast(6)
                for (msg in trimmedHistory) {
                    put(JSONObject().apply {
                        put("role", msg.role)
                        put("content", msg.content)
                    })
                }

                // Текущее сообщение
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", userMessage)
                })
            }

            val payload = JSONObject().apply {
                put("model", model)
                put("messages", messagesArray)
                put("max_tokens", 800)
                put("temperature", 0.2) // Низкая температура для уменьшения фантазий
            }

            OutputStreamWriter(connection.outputStream, "UTF-8").use { it.write(payload.toString()) }

            val responseCode = connection.responseCode
            if (responseCode == 200) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(responseText)
                val choices = json.getJSONArray("choices")
                if (choices.length() > 0) {
                    val content = choices.getJSONObject(0).getJSONObject("message").getString("content")
                    Result.success(content)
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
                    429 -> Result.failure(Exception("Лимит запросов исчерпан (Rate Limit 429). Повторите через 5-10 секунд."))
                    else -> Result.failure(Exception("Ошибка API ($responseCode): $parsedMsg"))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception("Не удалось связаться с сервером: ${e.localizedMessage}"))
        }
    }
}
