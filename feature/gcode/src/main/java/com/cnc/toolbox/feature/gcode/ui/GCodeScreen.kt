package com.cnc.toolbox.feature.gcode.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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

object GCodeFeature : CncFeature {
    override val id = "gcode"
    override val title = "Справочник G/M кодов"
    override val shortTitle = "G-коды"
    override val description = "Шпаргалка стандартных кодов ISO/Fanuc/Haas для токарных и фрезерных ЧПУ"
    override val route = "gcode"
    override val defaultEnabled = true
}

@Composable
fun GCodeScreen(modifier: Modifier = Modifier) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Все") }

    // Избранные коды
    var favoriteCodes by remember { mutableStateOf(setOf("G71", "G76", "G83", "G84", "G43", "G54-G59", "M08", "M03")) }

    val categories = listOf("Все", "⭐ Избранные", "Токарные циклы", "Фрезерные циклы", "Движение", "Координаты", "Компенсация", "Скорость и подача", "M-коды")

    val filtered = remember(searchQuery, selectedCategory, favoriteCodes) {
        GCodeDatabase.CODES.filter { entry ->
            val matchCat = when (selectedCategory) {
                "Все" -> true
                "⭐ Избранные" -> entry.code in favoriteCodes
                else -> entry.category == selectedCategory
            }
            val matchQuery = if (searchQuery.isBlank()) true else {
                entry.code.contains(searchQuery, ignoreCase = true) ||
                entry.title.contains(searchQuery, ignoreCase = true) ||
                entry.description.contains(searchQuery, ignoreCase = true) ||
                (entry.syntax?.contains(searchQuery, ignoreCase = true) == true)
            }
            matchCat && matchQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Поиск (например: G76, резьба, Q, СОЖ)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val countBadge = if (cat == "⭐ Избранные") " (${favoriteCodes.size})" else ""
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text("$cat$countBadge", fontWeight = FontWeight.Bold, maxLines = 1) }
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (selectedCategory == "⭐ Избранные") "Нет добавленных в избранное кодов.\nНажмите на звёздочку возле любого кода, чтобы добавить его сюда." else "Коды не найдены",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.code }) { entry ->
                    val isFav = entry.code in favoriteCodes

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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = entry.code,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (entry.code.startsWith("M")) Color(0xFFFF9E00) else Color(0xFF00B4D8)
                                    )
                                    Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                        Text(entry.category, color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 11.sp, maxLines = 1)
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        favoriteCodes = if (isFav) favoriteCodes - entry.code else favoriteCodes + entry.code
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                        contentDescription = "В избранное",
                                        tint = if (isFav) Color(0xFFFFB703) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    )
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
                        }
                    }
                }
            }
        }
    }
}
