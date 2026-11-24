package com.cnc.toolbox.app.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cnc.toolbox.app.FeatureRegistry
import com.cnc.toolbox.app.SettingsScreen
import com.cnc.toolbox.app.ai.AiAssistantScreen
import com.cnc.toolbox.app.docs.DocsReaderScreen
import com.cnc.toolbox.feature.cuttingspeeds.ui.CuttingSpeedsScreen
import com.cnc.toolbox.feature.gcode.ui.GCodeScreen
import com.cnc.toolbox.feature.geometry.ui.GeometryScreen
import com.cnc.toolbox.feature.threads.ui.ThreadsScreen
import com.cnc.toolbox.feature.tolerances.ui.TolerancesScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val features by FeatureRegistry.featuresState.collectAsState()
    val enabledFeatures = remember(features) { features.filter { it.isEnabled } }

    var selectedRoute by remember { mutableStateOf("tolerances") }
    var inSettings by remember { mutableStateOf(false) }

    // Навигация из чата в ридер документации по клику на источник
    var targetDocId by remember { mutableStateOf<String?>(null) }
    var targetSectionId by remember { mutableStateOf<String?>(null) }

    // Обработка кнопки "Назад":
    // 1. Если открыты настройки - вернуться на предыдущий экран
    BackHandler(enabled = inSettings) {
        inSettings = false
    }

    // 2. Если пользователь на вкладке, отличной от первой - вернуться на первую активную
    val defaultRoute = enabledFeatures.firstOrNull()?.feature?.route ?: "tolerances"
    BackHandler(enabled = !inSettings && selectedRoute != defaultRoute) {
        selectedRoute = defaultRoute
    }

    if (inSettings) {
        SettingsScreen(onBack = { inSettings = false })
        return
    }

    // Проверка, что выбранный маршрут среди активных
    LaunchedEffect(enabledFeatures) {
        if (enabledFeatures.none { it.feature.route == selectedRoute } && enabledFeatures.isNotEmpty()) {
            selectedRoute = enabledFeatures.first().feature.route
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    val current = enabledFeatures.find { it.feature.route == selectedRoute }
                    Text(
                        text = current?.feature?.title ?: "ЧПУ Комбайн",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                actions = {
                    IconButton(onClick = { inSettings = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Настройки")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            if (enabledFeatures.isNotEmpty()) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    enabledFeatures.forEach { item ->
                        val selected = selectedRoute == item.feature.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { selectedRoute = item.feature.route },
                            icon = { Icon(item.icon, contentDescription = item.feature.title) },
                            label = {
                                Text(
                                    text = item.feature.shortTitle,
                                    maxLines = 1,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            alwaysShowLabel = true
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            when (selectedRoute) {
                "tolerances" -> TolerancesScreen()
                "cutting_speeds" -> CuttingSpeedsScreen()
                "threads" -> ThreadsScreen()
                "geometry" -> GeometryScreen()
                "gcode" -> GCodeScreen()
                "docs" -> DocsReaderScreen(
                    onNavigateToSettings = { inSettings = true },
                    initialBookId = targetDocId,
                    initialSectionId = targetSectionId,
                    onClearInitialNavigation = {
                        targetDocId = null
                        targetSectionId = null
                    }
                )
                "ai_assistant" -> AiAssistantScreen(
                    onNavigateToSettings = { inSettings = true },
                    onNavigateToDocSection = { docId, secId ->
                        targetDocId = docId
                        targetSectionId = secId
                        selectedRoute = "docs"
                    }
                )
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Выберите раздел")
                    }
                }
            }
        }
    }
}
