package com.cnc.toolbox.feature.cuttingspeeds.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cnc.toolbox.core.model.CncFeature
import com.cnc.toolbox.core.ui.components.CncNumberInput
import com.cnc.toolbox.core.ui.components.CncResultCard
import com.cnc.toolbox.feature.cuttingspeeds.engine.CuttingSpeedEngine
import com.cnc.toolbox.feature.cuttingspeeds.engine.MillingParams
import com.cnc.toolbox.feature.cuttingspeeds.engine.TurningParams

object CuttingSpeedsFeature : CncFeature {
    override val id = "cutting_speeds"
    override val title = "Режимы резания"
    override val shortTitle = "Режимы"
    override val description = "Обороты n, подача F, скорость резания Vc для точения и фрезерования"
    override val route = "cutting_speeds"
    override val defaultEnabled = true
}

@Composable
fun CuttingSpeedsScreen(modifier: Modifier = Modifier) {
    var mode by remember { mutableIntStateOf(0) } // 0: Фрезерование, 1: Точение

    // Общие поля
    var diameterInput by remember { mutableStateOf("") }
    var vcInput by remember { mutableStateOf("") }

    // Фрезерование
    var flutesInput by remember { mutableStateOf("") }
    var fzInput by remember { mutableStateOf("") }
    var apInput by remember { mutableStateOf("") }
    var aeInput by remember { mutableStateOf("") }

    // Точение
    var fnInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = mode == 0,
                onClick = { mode = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
            ) {
                Text("Фрезерование")
            }
            SegmentedButton(
                selected = mode == 1,
                onClick = { mode = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
            ) {
                Text("Точение")
            }
        }

        CncNumberInput(
            value = diameterInput,
            onValueChange = { diameterInput = it },
            label = if (mode == 0) "Диаметр фрезы D" else "Диаметр обработки D",
            unit = "мм",
            onStep = { step ->
                val curr = diameterInput.toDoubleOrNull() ?: 0.0
                diameterInput = (curr + step).coerceAtLeast(1.0).toInt().toString()
            }
        )

        CncNumberInput(
            value = vcInput,
            onValueChange = { vcInput = it },
            label = "Скорость резания Vc",
            unit = "м/мин",
            onStep = { step ->
                val curr = vcInput.toDoubleOrNull() ?: 0.0
                vcInput = (curr + step * 10.0).coerceAtLeast(10.0).toInt().toString()
            }
        )

        if (mode == 0) {
            // Фрезерование
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CncNumberInput(
                    value = flutesInput,
                    onValueChange = { flutesInput = it },
                    label = "Число зубьев Z",
                    unit = "шт",
                    modifier = Modifier.weight(1f),
                    onStep = { step ->
                        val curr = flutesInput.toIntOrNull() ?: 0
                        flutesInput = (curr + step.toInt()).coerceIn(1, 24).toString()
                    }
                )
                CncNumberInput(
                    value = fzInput,
                    onValueChange = { fzInput = it },
                    label = "Подача на зуб fz",
                    unit = "мм/зуб",
                    modifier = Modifier.weight(1f)
                )
            }

            val d = diameterInput.toDoubleOrNull()
            val vc = vcInput.toDoubleOrNull()
            val z = flutesInput.toIntOrNull()
            val fz = fzInput.toDoubleOrNull()
            val ap = apInput.toDoubleOrNull() ?: 0.0
            val ae = aeInput.toDoubleOrNull() ?: 0.0

            val result = remember(d, vc, z, fz, ap, ae) {
                if (d != null && d > 0 && vc != null && vc > 0 && z != null && z > 0 && fz != null && fz > 0) {
                    try {
                        CuttingSpeedEngine.calculateMilling(
                            MillingParams(d, vc, z, fz, ap, ae)
                        )
                    } catch (e: Exception) {
                        null
                    }
                } else null
            }

            if (result != null) {
                Text("Результаты расчёта", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    CncResultCard(
                        title = "ОБОРОТЫ ШПИНДЕЛЯ (n)",
                        value = "${result.rpm}",
                        subtitle = "об/мин (RPM)",
                        accentColor = Color(0xFF00F5D4),
                        modifier = Modifier.weight(1f)
                    )
                    CncResultCard(
                        title = "МИНУТНАЯ ПОДАЧА (F)",
                        value = "${result.tableFeedMmMin.toInt()}",
                        subtitle = "мм/мин",
                        accentColor = Color(0xFFFFB703),
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Введите параметры фрезерования", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("Укажите диаметр D, скорость Vc, число зубьев Z и подачу fz для расчета оборотов n и подачи F", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            // Точение
            CncNumberInput(
                value = fnInput,
                onValueChange = { fnInput = it },
                label = "Подача на оборот fn",
                unit = "мм/об"
            )

            val d = diameterInput.toDoubleOrNull()
            val vc = vcInput.toDoubleOrNull()
            val fn = fnInput.toDoubleOrNull()

            val result = remember(d, vc, fn) {
                if (d != null && d > 0 && vc != null && vc > 0 && fn != null && fn > 0) {
                    try {
                        CuttingSpeedEngine.calculateTurning(TurningParams(d, vc, fn))
                    } catch (e: Exception) {
                        null
                    }
                } else null
            }

            if (result != null) {
                Text("Результаты расчёта", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    CncResultCard(
                        title = "ОБОРОТЫ ШПИНДЕЛЯ (n)",
                        value = "${result.rpm}",
                        subtitle = "об/мин (RPM)",
                        accentColor = Color(0xFF00F5D4),
                        modifier = Modifier.weight(1f)
                    )
                    CncResultCard(
                        title = "МИНУТНАЯ ПОДАЧА (F)",
                        value = "${result.tableFeedMmMin.toInt()}",
                        subtitle = "мм/мин",
                        accentColor = Color(0xFFFFB703),
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Введите параметры точения", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("Укажите диаметр заготовки D, скорость Vc и подачу fn для расчета оборотов n и минутной подачи F", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
