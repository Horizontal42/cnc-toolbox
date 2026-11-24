package com.cnc.toolbox.app.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cnc.toolbox.app.AppSettingsState
import com.cnc.toolbox.core.model.CncFeature
import kotlinx.coroutines.launch

object AiAssistantFeature : CncFeature {
    override val id = "ai_assistant"
    override val title = "ИИ Ассистент ЧПУ (Mistral)"
    override val shortTitle = "ИИ Помощник"
    override val description = "Облачный ИИ-консультант по алармам, циклам, макросам и режимам резания"
    override val route = "ai_assistant"
    override val defaultEnabled = false
}

data class UiChatMessage(
    val id: Long = System.currentTimeMillis() + (0..1000).random(),
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false
)

@Composable
fun AiAssistantScreen(
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                text = "Приветствую! Я ИИ-ассистент по металлообработке и стойкам ЧПУ. Чем могу помочь? Вы можете спросить про расшифровку ошибок (Alarm), синтаксис циклов Fanuc/Siemens/Heidenhain или пример макроса."
            )
        )
    }

    if (!isAiEnabled || apiKey.isBlank()) {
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
                        text = if (!isAiEnabled) {
                            "Модуль ИИ-помощника выключен в настройках приложения. Включите его и укажите ключ Mistral API."
                        } else {
                            "Для работы ассистента требуется ввести ваш ключ Mistral API в настройках приложения."
                        },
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Верхняя плашка с моделью и очисткой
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
                    text = "Модель: $currentModel",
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
                            text = "Диалог очищен. Задайте вопрос по наладке, кодам или режимам резания."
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

        // Предупреждение безопасности
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF261E05),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF664D00)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFFFFD166),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Первый прогон любых сгенерированных кадров строго по воздуху (Dry Run)!",
                    fontSize = 11.sp,
                    color = Color(0xFFFFD166),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Быстрые подсказки
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val suggestions = listOf(
                "Ошибка 414 Fanuc: причины?",
                "Как устроен G76 на Fanuc?",
                "Сравни G71 и CYCLE95",
                "Пример Fanuc Macro B для кармана"
            )
            suggestions.forEach { suggestion ->
                SuggestionChip(
                    onClick = {
                        inputPrompt = suggestion
                    },
                    label = { Text(suggestion, fontSize = 11.sp) }
                )
            }
        }

        // Список сообщений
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
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = when {
                                msg.isError -> Color(0xFFFF8B8B)
                                msg.isUser -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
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
                            text = "Ассистент думает...",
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
                        listState.animateScrollToItem(messages.size - 1)

                        // Собираем историю диалога для контекста
                        val history = messages
                            .filter { !it.isError }
                            .map { ChatMessage(if (it.isUser) "user" else "assistant", it.text) }

                        val result = MistralApiClient.sendMessage(
                            apiKey = apiKey,
                            model = currentModel,
                            history = history,
                            userMessage = textToSend
                        )

                        isLoading = false
                        result.onSuccess { reply ->
                            messages.add(UiChatMessage(isUser = false, text = reply))
                        }.onFailure { err ->
                            messages.add(UiChatMessage(isUser = false, text = "⚠️ Ошибка: ${err.message}", isError = true))
                        }

                        listState.animateScrollToItem(messages.size - 1)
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
