package com.cnc.toolbox.app.ai

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cnc.toolbox.app.AppSettingsState
import com.cnc.toolbox.app.ui.CncMarkdownText
import com.cnc.toolbox.core.model.CncFeature
import kotlinx.coroutines.launch

object AiAssistantFeature : CncFeature {
    override val id = "ai_assistant"
    override val title = "ИИ Ассистент ЧПУ (Mistral + RAG)"
    override val shortTitle = "ИИ Помощник"
    override val description = "Облачный ассистент с поиском по базе знаний ЧПУ (RAG)"
    override val route = "ai_assistant"
    override val defaultEnabled = false
}

data class UiChatMessage(
    val id: Long = System.currentTimeMillis() + (0..1000).random(),
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false,
    val citations: List<CitationItem> = emptyList(),
    val ragSources: List<String> = emptyList()
)

@Composable
fun AiAssistantScreen(
    onNavigateToSettings: () -> Unit,
    onNavigateToDocSection: (docId: String, sectionId: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val apiKey by AppSettingsState.mistralApiKey.collectAsState()
    val isAiEnabled by AppSettingsState.isAiAssistantEnabled.collectAsState()
    val currentModel by AppSettingsState.selectedAiModel.collectAsState()

    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputPrompt by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val messages = remember {
        mutableStateListOf(
            UiChatMessage(
                isUser = false,
                text = "ИИ-ассистент готов к работе. Задайте любой вопрос по стойкам ЧПУ, кодам ошибок или технологии резания."
            )
        )
    }

    if (!isAiEnabled) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SmartToy,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "ИИ-помощник не активирован",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Модуль ИИ-помощника отключен. Вы можете включить его в настройках приложения для консультаций по стойкам ЧПУ, кодам и режимам обработки.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        fontSize = 14.sp
                    )
                    Button(
                        onClick = onNavigateToSettings,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Перейти в настройки")
                    }
                }
            }
        }
        return
    }

    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Верхняя информационная строка
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "$currentModel + RAG",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(
                onClick = {
                    messages.clear()
                    messages.add(
                        UiChatMessage(
                            isUser = false,
                            text = "Диалог очищен."
                        )
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = "Очистить чат",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }

        // Список сообщений чата
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val bg = when {
                    msg.isError -> Color(0xFF3B1212)
                    msg.isUser -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val align = if (msg.isUser) Alignment.End else Alignment.Start

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = align
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (msg.isUser) 0.85f else 0.95f)
                            .background(bg, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            val textColor = when {
                                msg.isError -> Color(0xFFFF8B8B)
                                msg.isUser -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            CncMarkdownText(
                                markdown = msg.text,
                                textColor = textColor,
                                isUser = msg.isUser
                            )

                            // Отображение кликабельных интерактивных источников (RAG или Web)
                            if (msg.citations.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    msg.citations.forEach { cit ->
                                        val isWeb = cit.url != null || cit.docId == "web_search"
                                        val chipBorder = if (isWeb) Color(0xFF2D6A4F) else Color(0xFF0077B6)
                                        val chipBg = if (isWeb) Color(0x2252B788) else Color(0x2200B4D8)
                                        val chipText = if (isWeb) Color(0xFF74C69D) else Color(0xFF90E0EF)

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = chipBg,
                                            border = androidx.compose.foundation.BorderStroke(1.dp, chipBorder.copy(alpha = 0.6f)),
                                            modifier = Modifier.clickable {
                                                if (cit.url != null) {
                                                    try {
                                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cit.url))
                                                        context.startActivity(intent)
                                                    } catch (_: Exception) {
                                                        Toast.makeText(context, "Не удалось открыть веб-ссылку", Toast.LENGTH_SHORT).show()
                                                    }
                                                } else if (cit.docId.isNotBlank() && cit.docId != "web_search") {
                                                    onNavigateToDocSection(cit.docId, cit.sectionId)
                                                }
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isWeb) Icons.Default.Public else Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = chipText,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = cit.title,
                                                    fontSize = 11.sp,
                                                    color = chipText,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1
                                                )
                                                Icon(
                                                    imageVector = if (isWeb) Icons.Default.OpenInNew else Icons.AutoMirrored.Filled.ArrowForwardIos,
                                                    contentDescription = null,
                                                    tint = chipText.copy(alpha = 0.7f),
                                                    modifier = Modifier.size(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            } else if (msg.ragSources.isNotEmpty()) {
                                val isWeb = msg.ragSources.any { it.contains("http") || it.contains("Интернет") || it.contains("Web") }
                                val badgeColor = if (isWeb) Color(0xFF52B788) else Color(0xFF00B4D8)

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isWeb) Icons.Default.Public else Icons.Default.AutoAwesome,
                                        contentDescription = if (isWeb) "Web Search" else "RAG",
                                        tint = badgeColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = (if (isWeb) "Интернет-поиск: " else "RAG: ") + msg.ragSources.joinToString(", "),
                                        fontSize = 10.sp,
                                        color = badgeColor,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text(
                            text = "Поиск в базе знаний и ответ...",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        // Поле ввода и кнопка отправки
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputPrompt,
                onValueChange = { inputPrompt = it },
                placeholder = { Text("Задайте вопрос по ЧПУ...", fontSize = 13.sp) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                maxLines = 3
            )

            IconButton(
                enabled = inputPrompt.isNotBlank() && !isLoading,
                onClick = {
                    val textToSend = inputPrompt.trim()
                    inputPrompt = ""
                    messages.add(UiChatMessage(isUser = true, text = textToSend))

                    isLoading = true
                    scope.launch {
                        try {
                            val previousHistory = messages
                                .filter { !it.isError }
                                .dropLast(1) // Исключаем текущий запрос, отправляемый отдельно
                                .map { ChatMessage(if (it.isUser) "user" else "assistant", it.text) }

                            val result = MistralApiClient.sendMessage(
                                apiKey = apiKey,
                                model = currentModel,
                                history = previousHistory,
                                userMessage = textToSend
                            )

                            result.onSuccess { response ->
                                messages.add(
                                    UiChatMessage(
                                        isUser = false,
                                        text = response.text,
                                        citations = response.citations,
                                        ragSources = response.ragSources
                                    )
                                )
                            }.onFailure { err ->
                                messages.add(
                                    UiChatMessage(
                                        isUser = false,
                                        text = "⚠️ Ошибка: ${err.message}",
                                        isError = true
                                    )
                                )
                            }
                        } catch (e: Exception) {
                            messages.add(
                                UiChatMessage(
                                    isUser = false,
                                    text = "⚠️ Ошибка: ${e.localizedMessage ?: e.message}",
                                    isError = true
                                )
                            )
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .background(
                        if (inputPrompt.isNotBlank() && !isLoading) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Отправить",
                    tint = if (inputPrompt.isNotBlank() && !isLoading) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                )
            }
        }
    }
}
