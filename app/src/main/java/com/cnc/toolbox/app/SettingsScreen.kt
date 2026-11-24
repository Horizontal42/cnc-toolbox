package com.cnc.toolbox.app

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cnc.toolbox.app.ai.MistralApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AppThemeMode(val titleRu: String) {
    AMOLED_BLACK("AMOLED Черный (100% Black)"),
    DARK_GRAPHITE("Темный графит"),
    LIGHT("Светлая тема"),
    SYSTEM("Как в системе")
}

object AppSettingsState {
    private val _themeMode = MutableStateFlow(AppThemeMode.AMOLED_BLACK)
    val themeMode = _themeMode.asStateFlow()

    private val _useDynamicColors = MutableStateFlow(true)
    val useDynamicColors = _useDynamicColors.asStateFlow()

    // Настройки Mistral AI (в стоке отключено и пусто)
    private val _isAiAssistantEnabled = MutableStateFlow(false)
    val isAiAssistantEnabled = _isAiAssistantEnabled.asStateFlow()

    private val _mistralApiKey = MutableStateFlow("")
    val mistralApiKey = _mistralApiKey.asStateFlow()

    private val _selectedAiModel = MutableStateFlow("codestral-latest")
    val selectedAiModel = _selectedAiModel.asStateFlow()

    // Адрес RAG-сервера и каталога мануалов
    private val _backendUrl = MutableStateFlow("https://cnc.3dvex.ru")
    val backendUrl = _backendUrl.asStateFlow()

    private const val PREFS_NAME = "cnc_toolbox_prefs"

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _mistralApiKey.value = prefs.getString("mistral_api_key", "") ?: ""
        _isAiAssistantEnabled.value = prefs.getBoolean("is_ai_enabled", false)
        FeatureRegistry.setFeatureEnabled("ai_assistant", _isAiAssistantEnabled.value)
        _selectedAiModel.value = prefs.getString("selected_ai_model", "codestral-latest") ?: "codestral-latest"
        _backendUrl.value = prefs.getString("backend_url", "https://cnc.3dvex.ru") ?: "https://cnc.3dvex.ru"
        _useDynamicColors.value = prefs.getBoolean("dynamic_colors", true)

        val savedTheme = prefs.getString("theme_mode", AppThemeMode.AMOLED_BLACK.name)
        _themeMode.value = try {
            AppThemeMode.valueOf(savedTheme ?: AppThemeMode.AMOLED_BLACK.name)
        } catch (e: Exception) {
            AppThemeMode.AMOLED_BLACK
        }
    }

    fun setThemeMode(mode: AppThemeMode, context: Context? = null) {
        _themeMode.value = mode
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)?.edit()?.putString("theme_mode", mode.name)?.apply()
    }

    fun setDynamicColors(enabled: Boolean, context: Context? = null) {
        _useDynamicColors.value = enabled
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)?.edit()?.putBoolean("dynamic_colors", enabled)?.apply()
    }

    fun setAiAssistantEnabled(enabled: Boolean, context: Context? = null) {
        _isAiAssistantEnabled.value = enabled
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)?.edit()?.putBoolean("is_ai_enabled", enabled)?.apply()
        FeatureRegistry.setFeatureEnabled("ai_assistant", enabled, context)
    }

    fun setMistralApiKey(key: String, context: Context? = null) {
        _mistralApiKey.value = key
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)?.edit()?.putString("mistral_api_key", key)?.apply()
    }

    fun setSelectedAiModel(model: String, context: Context? = null) {
        _selectedAiModel.value = model
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)?.edit()?.putString("selected_ai_model", model)?.apply()
    }

    fun setBackendUrl(url: String, context: Context? = null) {
        _backendUrl.value = url
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)?.edit()?.putString("backend_url", url)?.apply()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currentTheme by AppSettingsState.themeMode.collectAsState()
    val dynamicColors by AppSettingsState.useDynamicColors.collectAsState()
    val features by FeatureRegistry.featuresState.collectAsState()

    val isAiEnabled by AppSettingsState.isAiAssistantEnabled.collectAsState()
    val currentApiKey by AppSettingsState.mistralApiKey.collectAsState()
    val currentModel by AppSettingsState.selectedAiModel.collectAsState()
    val currentBackendUrl by AppSettingsState.backendUrl.collectAsState()

    var keyInput by remember(currentApiKey) { mutableStateOf(currentApiKey) }
    var backendUrlInput by remember(currentBackendUrl) { mutableStateOf(currentBackendUrl) }
    var isKeyVisible by remember { mutableStateOf(false) }
    var testStatus by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var isTestingConnection by remember { mutableStateOf(false) }

    val availableModels = listOf(
        "codestral-latest" to "⚡ Codestral 22B (Mistral Сервер — Рекомендуется: код, циклы и макросы)",
        "gemini-3.8-flash" to "⭐ Gemini 3.8 Flash (AGY Сервер — Быстрая и умная модель)",
        "ministral-14b-latest" to "🚀 Ministral 14B (Mistral Сервер — Быстрые консультации и алармы)",
        "mistral-large-latest" to "🧠 Mistral Large (Mistral Сервер — Глубокий инженерный анализ)"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки приложения", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. ИИ ПОМОЩНИК (MISTRAL AI)
            Text(
                "ИИ-Помощник (Mistral AI)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Включить ИИ-помощника", fontWeight = FontWeight.Bold)
                            Text("Облачные консультации по стойкам, ошибкам и макросам", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = isAiEnabled,
                            onCheckedChange = { AppSettingsState.setAiAssistantEnabled(it, context) }
                        )
                    }

                    if (isAiEnabled) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        // Поле ввода ключа
                        Text("Mistral API Key:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        OutlinedTextField(
                            value = keyInput,
                            onValueChange = {
                                keyInput = it
                                AppSettingsState.setMistralApiKey(it.trim(), context)
                                testStatus = null
                            },
                            placeholder = { Text("Вставьте ключ из mistral.ai") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = if (isKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { isKeyVisible = !isKeyVisible }) {
                                    Icon(
                                        imageVector = if (isKeyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Показать/скрыть ключ"
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp)
                        )

                        // Выбор модели
                        Text("Модель нейросети:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            availableModels.forEach { (modelId, desc) ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    RadioButton(
                                        selected = currentModel == modelId,
                                        onClick = { AppSettingsState.setSelectedAiModel(modelId, context) }
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(modelId, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                                    }
                                }
                            }
                        }

                        // Кнопка проверки связи с сервером и моделью
                        Button(
                            onClick = {
                                isTestingConnection = true
                                testStatus = null
                                scope.launch {
                                    val res = com.cnc.toolbox.app.ai.CncRagApiClient.testConnection(currentBackendUrl, currentModel)
                                    isTestingConnection = false
                                    res.onSuccess { msg ->
                                        testStatus = true to msg
                                    }.onFailure { err ->
                                        testStatus = false to (err.message ?: "Ошибка подключения к серверу")
                                    }
                                }
                            },
                            enabled = !isTestingConnection,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isTestingConnection) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Проверка связи с сервером...")
                            } else {
                                Text("Проверить связь с сервером и моделью")
                            }
                        }

                        testStatus?.let { (success, msg) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (success) Icons.Default.CheckCircle else Icons.Default.Error,
                                    contentDescription = null,
                                    tint = if (success) Color(0xFF52B788) else Color(0xFFFF6B6B)
                                )
                                Text(
                                    text = msg,
                                    fontSize = 12.sp,
                                    color = if (success) Color(0xFF52B788) else Color(0xFFFF6B6B)
                                )
                            }
                        }
                    }
                }
            }

            // СЕРВЕР ДОКУМЕНТАЦИИ И RAG БАЗЫ ЗНАНИЙ
            Text("Сервер базы знаний и мануалов", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Адрес сервиса документации и RAG (Qdrant + FastAPI):",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = backendUrlInput,
                        onValueChange = {
                            backendUrlInput = it
                            AppSettingsState.setBackendUrl(it.trim(), context)
                        },
                        placeholder = { Text("https://cnc.3dvex.ru") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "По умолчанию: https://cnc.3dvex.ru",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                        TextButton(
                            onClick = {
                                backendUrlInput = "https://cnc.3dvex.ru"
                                AppSettingsState.setBackendUrl("https://cnc.3dvex.ru", context)
                            }
                        ) {
                            Text("Сброс", fontSize = 12.sp)
                        }
                    }
                }
            }

            // 2. ТЕМА И ОФОРМЛЕНИЕ
            Text("Тема и оформление", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Цветовой режим:", fontWeight = FontWeight.SemiBold)

                    AppThemeMode.entries.forEach { mode ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = currentTheme == mode,
                                onClick = { AppSettingsState.setThemeMode(mode, context) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(mode.titleRu, fontSize = 14.sp)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Цвета обоев телефона (Material You)", fontWeight = FontWeight.SemiBold)
                            Text("Подтягивать акценты из системы Android", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = dynamicColors,
                            onCheckedChange = { AppSettingsState.setDynamicColors(it, context) }
                        )
                    }
                }
            }

            // 3. РАЗДЕЛ ВКЛЮЧЕНИЯ/ОТКЛЮЧЕНИЯ МОДУЛЕЙ
            Text("Включение и отключение модулей", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    features.forEachIndexed { idx, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.feature.title, fontWeight = FontWeight.Bold)
                                Text(item.feature.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = item.isEnabled,
                                onCheckedChange = { FeatureRegistry.toggleFeature(item.feature.id, context) }
                            )
                        }
                        if (idx < features.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }
            }

            // 4. О ПРИЛОЖЕНИИ
            Text("О комбайне", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("CNC Machinist Toolbox v1.1", fontWeight = FontWeight.Black, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    Text("• Стандарты: ГОСТ 25346-89, ГОСТ 25347-82, ISO 286-1/2, ASME B4.1", fontSize = 13.sp)
                    Text("• Стойки: Fanuc, Haas, Siemens Sinumerik, Heidenhain", fontSize = 13.sp)
                    Text("• Движок: Нативный Kotlin + Jetpack Compose", fontSize = 13.sp)
                    Text("• Безопасность: Ключ API хранится только локально в защищенном хранилище вашего устройства", fontSize = 13.sp)
                }
            }
        }
    }
}
