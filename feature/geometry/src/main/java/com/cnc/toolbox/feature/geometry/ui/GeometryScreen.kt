package com.cnc.toolbox.feature.geometry.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.cnc.toolbox.core.ui.components.CncNumberInput
import com.cnc.toolbox.core.ui.components.CncResultCard
import com.cnc.toolbox.feature.geometry.engine.GeometryEngine
import com.cnc.toolbox.feature.geometry.engine.WorkshopMathEngine

object GeometryFeature : CncFeature {
    override val id = "geometry"
    override val title = "Цеховая геометрия и расчёты"
    override val shortTitle = "Геометрия"
    override val description = "PCD отверстия, конус сверла, шероховатость Ra/Rz и твёрдость"
    override val route = "geometry"
    override val defaultEnabled = true
}

@Composable
fun GeometryScreen(modifier: Modifier = Modifier) {
    var mode by remember { mutableIntStateOf(0) } // 0: PCD, 1: Конус, 2: Шероховатость, 3: Твердость

    // PCD поля
    var pcdInput by remember { mutableStateOf("") }
    var holesInput by remember { mutableStateOf("") }
    var startAngleInput by remember { mutableStateOf("") }

    // Конус сверла
    var drillDInput by remember { mutableStateOf("") }
    var angleInput by remember { mutableStateOf("118") }

    // Шероховатость
    var feedInput by remember { mutableStateOf("") }
    var radiusInput by remember { mutableStateOf("") }

    // Твердость
    var hrcInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Горизонтальный скролл чипов для выбора раздела
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("PCD (Круг)", "Конус сверла", "Шероховатость Ra", "Твёрдость").forEachIndexed { idx, name ->
                FilterChip(
                    selected = mode == idx,
                    onClick = { mode = idx },
                    label = { Text(name, fontWeight = FontWeight.Bold) }
                )
            }
        }

        when (mode) {
            0 -> {
                // PCD (Делительный круг)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CncNumberInput(
                        value = pcdInput,
                        onValueChange = { pcdInput = it },
                        label = "Диаметр PCD",
                        unit = "мм",
                        modifier = Modifier.weight(1.2f)
                    )
                    CncNumberInput(
                        value = holesInput,
                        onValueChange = { holesInput = it },
                        label = "Отверстий (N)",
                        unit = "шт",
                        modifier = Modifier.weight(0.8f),
                        onStep = { step ->
                            val curr = holesInput.toIntOrNull() ?: 6
                            holesInput = (curr + step.toInt()).coerceIn(2, 72).toString()
                        }
                    )
                }

                CncNumberInput(
                    value = startAngleInput,
                    onValueChange = { startAngleInput = it },
                    label = "Начальный угол",
                    unit = "град"
                )

                val pcd = pcdInput.toDoubleOrNull()
                val count = holesInput.toIntOrNull()
                val angle0 = startAngleInput.toDoubleOrNull() ?: 0.0

                val coords = remember(pcd, count, angle0) {
                    if (pcd != null && pcd > 0 && count != null && count >= 2) {
                        try {
                            GeometryEngine.calculateBoltCircle(pcd, count, angle0)
                        } catch (e: Exception) {
                            emptyList()
                        }
                    } else emptyList()
                }

                if (coords.isNotEmpty()) {
                    Text("Координаты отверстий (X, Y)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(coords) { hole ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${hole.index} (${hole.angleDeg}°)",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        Text(
                                            text = "X = %+.3f".format(hole.x),
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color(0xFF00B4D8)
                                        )
                                        Text(
                                            text = "Y = %+.3f".format(hole.y),
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color(0xFFFF9E00)
                                        )
                                    }
                                }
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
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Расчет делительной окружности (PCD)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text("Введите диаметр PCD и количество отверстий N (≥2) для генерации таблицы координат X и Y", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            1 -> {
                // Конус сверла
                CncNumberInput(
                    value = drillDInput,
                    onValueChange = { drillDInput = it },
                    label = "Диаметр сверла D",
                    unit = "мм"
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(118.0 to "HSS (118°)", 140.0 to "Твердосплав (140°)").forEach { (deg, name) ->
                        FilterChip(
                            selected = angleInput == deg.toInt().toString(),
                            onClick = { angleInput = deg.toInt().toString() },
                            label = { Text(name) }
                        )
                    }
                }

                val d = drillDInput.toDoubleOrNull()
                val ang = angleInput.toDoubleOrNull() ?: 118.0

                if (d != null && d > 0) {
                    val tipDepth = remember(d, ang) {
                        GeometryEngine.calculateDrillTipDepth(d, ang)
                    }

                    CncResultCard(
                        title = "ДОБАВКА НА КОНУС ВЕРШИНЫ СВЕРЛА (h)",
                        value = "%.3f мм".format(tipDepth),
                        subtitle = "Угол заточки: $ang°, радиус: ${d / 2.0} мм",
                        accentColor = Color(0xFF00F5D4)
                    )

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("💡 Как использовать:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Чтобы получить полную цилиндрическую глубину отверстия Z, запрограммируйте глубину сверления:\nZ_программы = Z_чертежа + h (%.3f мм)".format(tipDepth),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Расчет конуса вершины сверла", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text("Введите диаметр сверла D выше для вычисления величины недохода конуса h", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            2 -> {
                // Шероховатость Ra / Rz
                CncNumberInput(
                    value = feedInput,
                    onValueChange = { feedInput = it },
                    label = "Подача на оборот f",
                    unit = "мм/об"
                )

                Text("Радиус при вершине пластины rε", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("0.2", "0.4", "0.8", "1.2").forEach { r ->
                        FilterChip(
                            selected = radiusInput == r,
                            onClick = { radiusInput = r },
                            label = { Text("R$r мм", fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                val f = feedInput.toDoubleOrNull()
                val r = radiusInput.toDoubleOrNull()

                val roughness = remember(f, r) {
                    if (f != null && f > 0 && r != null && r > 0) {
                        try {
                            WorkshopMathEngine.calculateRoughness(f, r)
                        } catch (e: Exception) {
                            null
                        }
                    } else null
                }

                if (roughness != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        CncResultCard(
                            title = "ТЕОРЕТИЧЕСКИЙ Ra",
                            value = "${roughness.raUm} мкм",
                            subtitle = "Среднее отклонение профиля",
                            accentColor = Color(0xFF00F5D4),
                            modifier = Modifier.weight(1f)
                        )
                        CncResultCard(
                            title = "ТЕОРЕТИЧЕСКИЙ Rz",
                            value = "${roughness.rzUm} мкм",
                            subtitle = "Высота неровностей профиля",
                            accentColor = Color(0xFFFFB703),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Рекомендуемая подача для достижения чертежа:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("• Для чистоты Ra 1.6: f ≤ ${roughness.recommendedFeedForRa16} мм/об")
                            Text("• Для чистоты Ra 3.2: f ≤ ${roughness.recommendedFeedForRa32} мм/об")
                        }
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Расчет шероховатости поверхности Ra / Rz", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text("Укажите оборотную подачу f и выберите радиус при вершине пластины rε выше", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            3 -> {
                // Твердость металлов
                CncNumberInput(
                    value = hrcInput,
                    onValueChange = { hrcInput = it },
                    label = "Твердость по Роквеллу (HRC)",
                    unit = "HRC",
                    onStep = { step ->
                        val curr = hrcInput.toDoubleOrNull() ?: 20.0
                        hrcInput = (curr + step).coerceIn(20.0, 65.0).toInt().toString()
                    }
                )

                val hrc = hrcInput.toDoubleOrNull()
                val conv = remember(hrc) {
                    if (hrc != null && hrc in 20.0..68.0) {
                        WorkshopMathEngine.convertHrc(hrc)
                    } else null
                }

                if (conv != null) {
                    Text("Эквивалентные значения твердости и прочности:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        CncResultCard(
                            title = "БРИНЕЛЛЬ (HB)",
                            value = "${conv.hb} HB",
                            accentColor = Color(0xFF00B4D8),
                            modifier = Modifier.weight(1f)
                        )
                        CncResultCard(
                            title = "ВИККЕРС (HV)",
                            value = "${conv.hv} HV",
                            accentColor = Color(0xFFFF9E00),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    CncResultCard(
                        title = "ПРЕДЕЛ ПРОЧНОСТИ СТАЛИ (σB)",
                        value = "~ ${conv.strengthMpa} МПа",
                        subtitle = "(~ ${(conv.strengthMpa / 9.81).toInt()} кгс/мм²)",
                        accentColor = Color(0xFF00F5D4)
                    )
                } else {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Перевод твердости металлов", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text("Введите твердость детали в единицах HRC (от 20 до 68) выше", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
