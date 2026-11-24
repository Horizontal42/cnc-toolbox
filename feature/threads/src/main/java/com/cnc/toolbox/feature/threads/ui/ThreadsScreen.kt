package com.cnc.toolbox.feature.threads.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cnc.toolbox.core.model.CncFeature
import com.cnc.toolbox.core.ui.components.CncResultCard
import com.cnc.toolbox.feature.threads.data.ThreadDatabase
import com.cnc.toolbox.feature.threads.data.ThreadInfo

object ThreadsFeature : CncFeature {
    override val id = "threads"
    override val title = "Справочник резьб"
    override val shortTitle = "Резьбы"
    override val description = "Диаметры отверстий под нарезание метчиком и раскатником"
    override val route = "threads"
    override val defaultEnabled = true
}

@Composable
fun ThreadsScreen(modifier: Modifier = Modifier) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedThread by remember { mutableStateOf<ThreadInfo?>(null) }

    val filtered = remember(searchQuery) {
        if (searchQuery.isBlank()) ThreadDatabase.THREADS
        else ThreadDatabase.THREADS.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.type.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Поиск резьбы (например, M10, G 1/2)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        if (selectedThread != null) {
            val thread = selectedThread!!
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = thread.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${thread.type} | Шаг P = ${thread.pitchMm} мм",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CncResultCard(
                            title = "ПОД МЕТЧИК (СТРУЖЕЧНЫЙ)",
                            value = "⌀ ${thread.cutDrillMm} мм",
                            subtitle = "Формула: D - P",
                            accentColor = Color(0xFF00B4D8),
                            modifier = Modifier.weight(1f)
                        )
                        CncResultCard(
                            title = "ПОД РАСКАТНИК (БЕССТРУЖЕЧНЫЙ)",
                            value = "⌀ ${thread.formDrillMm} мм",
                            subtitle = "Формула: D - 0.5P",
                            accentColor = Color(0xFFFF9E00),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Выберите резьбу для просмотра", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("Нажмите на нужную резьбу из списка ниже для получения диаметров сверления", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Text("Каталог стандартных резьб", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered) { thread ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedThread = thread },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedThread == thread)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(thread.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(thread.type, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Сверло: ⌀${thread.cutDrillMm} мм", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Раскатка: ⌀${thread.formDrillMm} мм", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}
