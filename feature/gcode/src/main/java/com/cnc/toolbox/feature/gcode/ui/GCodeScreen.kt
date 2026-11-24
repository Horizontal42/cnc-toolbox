package com.cnc.toolbox.feature.gcode.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cnc.toolbox.core.model.CncFeature
import com.cnc.toolbox.feature.gcode.data.GCodeDatabase
import com.cnc.toolbox.feature.gcode.data.GCodeEntry

object GCodeFeature : CncFeature {
    override val id = "gcode"
    override val title = "Справочник G/M кодов"
    override val shortTitle = "G-коды"
    override val description = "База кодов и циклов с разделением по стойкам (Fanuc/Haas, Sinumerik, Heidenhain, ISO)"
    override val route = "gcode"
    override val defaultEnabled = true
}

@Composable
fun GCodeScreen(modifier: Modifier = Modifier) {
    var searchQuery by remember { mutableStateOf("") }
    
    // Категории по стойкам ЧПУ
    val systemCategories = listOf(
        "Все стойки",
        "⭐ Избранные",
        "Fanuc / Haas",
        "Siemens Sinumerik",
        "Heidenhain",
        "Общие (ISO)"
    )
    var selectedSystem by remember { mutableStateOf("Все стойки") }

    // Функциональные подкатегории
    val subCategories = listOf(
        "Все типы",
        "Токарные циклы",
        "Фрезерные циклы",
        "Движение",
        "Координаты",
        "Компенсация",
        "Скорость и подача",
        "M-коды",
        "Специальные"
    )
    var selectedSubCategory by remember { mutableStateOf("Все типы") }

    // Избранные коды (сохраняются в памяти сессии)
    var favoriteCodes by remember {
        mutableStateOf(setOf("G71", "G76", "G83", "G84", "G43", "G54-G59", "M08", "M03", "CYCLE95", "CYCLE83", "CYCL DEF 200"))
    }

    val filtered = remember(searchQuery, selectedSystem, selectedSubCategory, favoriteCodes) {
        GCodeDatabase.CODES.filter { entry ->
            // Фильтр по стойке / избранным
            val matchSystem = when (selectedSystem) {
                "Все стойки" -> true
                "⭐ Избранные" -> entry.code in favoriteCodes
                "Fanuc / Haas" -> entry.systems.any { it.contains("Fanuc", ignoreCase = true) }
                "Siemens Sinumerik" -> entry.systems.any { it.contains("Sinumerik", ignoreCase = true) }
                "Heidenhain" -> entry.systems.any { it.contains("Heidenhain", ignoreCase = true) }
                "Общие (ISO)" -> entry.systems.any { it.contains("ISO", ignoreCase = true) }
                else -> true
            }

            // Фильтр по типу операции
            val matchSubCategory = if (selectedSubCategory == "Все типы") true else {
                entry.category == selectedSubCategory
            }

            // Полнотекстовый поиск
            val matchQuery = if (searchQuery.isBlank()) true else {
                entry.code.contains(searchQuery, ignoreCase = true) ||
                entry.title.contains(searchQuery, ignoreCase = true) ||
                entry.description.contains(searchQuery, ignoreCase = true) ||
                (entry.syntax?.contains(searchQuery, ignoreCase = true) == true) ||
                (entry.equivalentNotes?.contains(searchQuery, ignoreCase = true) == true)
            }

            matchSystem && matchSubCategory && matchQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Поле поиска
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Поиск (например: G76, CYCLE95, резьба, Q, Fanuc)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        // 1-й уровень категорий: СТОЙКИ ЧПУ
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "СИСТЕМА ЧПУ (СТОЙКА)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                systemCategories.forEach { sys ->
                    val isFav = sys == "⭐ Избранные"
                    val countBadge = if (isFav) " (${favoriteCodes.size})" else ""
                    FilterChip(
                        selected = selectedSystem == sys,
                        onClick = { selectedSystem = sys },
                        label = {
                            Text(
                                text = "$sys$countBadge",
                                fontWeight = if (selectedSystem == sys) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (isFav) Color(0xFF5C4700) else MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = if (isFav) Color(0xFFFFD166) else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        // 2-й уровень категорий: ТИПЫ ОПЕРАЦИЙ
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "ТИП ОПЕРАЦИИ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                subCategories.forEach { sub ->
                    SuggestionChip(
                        onClick = { selectedSubCategory = sub },
                        label = {
                            Text(
                                text = sub,
                                fontSize = 12.sp,
                                fontWeight = if (selectedSubCategory == sub) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedSubCategory == sub) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        border = if (selectedSubCategory == sub) {
                            SuggestionChipDefaults.suggestionChipBorder(enabled = true, borderColor = MaterialTheme.colorScheme.primary)
                        } else null
                    )
                }
            }
        }

        // Результаты списка
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (selectedSystem == "⭐ Избранные") {
                        "В избранном пока ничего нет.\nНажмите звездочку возле любого кода, чтобы добавить его сюда."
                    } else {
                        "Коды не найдены для выбранных фильтров."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.code + it.systems.joinToString() }) { entry ->
                    val isFav = entry.code in favoriteCodes
                    GCodeCard(
                        entry = entry,
                        isFavorite = isFav,
                        onToggleFavorite = {
                            favoriteCodes = if (isFav) favoriteCodes - entry.code else favoriteCodes + entry.code
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GCodeCard(
    entry: GCodeEntry,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Верхняя плашка: Код, бейджи стоек и кнопка избранного
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = entry.code,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = when {
                            entry.code.startsWith("M") -> Color(0xFFFF9E00)
                            entry.code.startsWith("CYCLE") -> Color(0xFF64DFDF)
                            entry.code.startsWith("CYCL") || entry.code.startsWith("L") -> Color(0xFF72EFDD)
                            else -> Color(0xFF00B4D8)
                        }
                    )

                    // Бейдж категории
                    Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = entry.category,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }

                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "В избранное",
                        tint = if (isFavorite) Color(0xFFFFB703) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
            }

            // Бейджи поддерживаемых стоек
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                entry.systems.forEach { sys ->
                    val (tagColor, tagBg) = when {
                        sys.contains("Fanuc") -> Color(0xFFFFD166) to Color(0xFF332A00)
                        sys.contains("Sinumerik") -> Color(0xFF48CAE4) to Color(0xFF002B36)
                        sys.contains("Heidenhain") -> Color(0xFF80ED99) to Color(0xFF0D3318)
                        else -> Color(0xFFADB5BD) to Color(0xFF212529)
                    }
                    Box(
                        modifier = Modifier
                            .background(tagBg, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = sys, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = tagColor)
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = entry.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
            )

            // Блок синтаксиса / примера кадра
            if (entry.syntax != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF070809), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = entry.syntax,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = Color(0xFF00F5D4)
                    )
                }
            }

            // Блок кросс-системного аналога
            if (entry.equivalentNotes != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3A3D40))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Аналог",
                            tint = Color(0xFFFFB703),
                            modifier = Modifier.size(16.dp).padding(top = 2.dp)
                        )
                        Text(
                            text = entry.equivalentNotes,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
