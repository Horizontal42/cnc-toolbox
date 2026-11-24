package com.cnc.toolbox.feature.tolerances.ui

import androidx.compose.foundation.horizontalScroll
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
import com.cnc.toolbox.core.model.FitType
import com.cnc.toolbox.core.ui.components.CncNumberInput
import com.cnc.toolbox.core.ui.components.CncResultCard
import com.cnc.toolbox.feature.tolerances.engine.IsoTolerancesEngine

object TolerancesFeature : CncFeature {
    override val id = "tolerances"
    override val title = "Допуски и посадки"
    override val shortTitle = "Допуски"
    override val description = "ГОСТ 25346, ISO 286, расчет зазоров/натягов и корректора ЧПУ"
    override val route = "tolerances"
    override val defaultEnabled = true
}

@Composable
fun TolerancesScreen(modifier: Modifier = Modifier) {
    var mode by remember { mutableIntStateOf(0) } // 0: Одиночный, 1: Посадка
    var nominalInput by remember { mutableStateOf("") }

    // Для одиночного допуска
    var singleLetter by remember { mutableStateOf("H") }
    var singleQualite by remember { mutableIntStateOf(7) }

    // Для посадки
    var holeLetter by remember { mutableStateOf("H") }
    var holeQualite by remember { mutableIntStateOf(7) }
    var shaftLetter by remember { mutableStateOf("g") }
    var shaftQualite by remember { mutableIntStateOf(6) }

    val nominal = nominalInput.toDoubleOrNull()

    // Полный список стандартных букв отклонений по ISO 286 / ГОСТ 25346
    val holeLetters = listOf("A", "B", "C", "CD", "D", "E", "EF", "F", "FG", "G", "H", "JS", "J", "K", "M", "N", "P", "R", "S", "T", "U", "V", "X", "Z")
    val shaftLetters = listOf("a", "b", "c", "cd", "d", "e", "ef", "f", "fg", "g", "h", "js", "j", "k", "m", "n", "p", "r", "s", "t", "u", "v", "x", "z")
    val allQualites = listOf(4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Переключатель режима
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = mode == 0,
                onClick = { mode = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
            ) {
                Text("Одиночный допуск", maxLines = 1)
            }
            SegmentedButton(
                selected = mode == 1,
                onClick = { mode = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
            ) {
                Text("Посадка", maxLines = 1)
            }
        }

        // Ввод номинального размера
        CncNumberInput(
            value = nominalInput,
            onValueChange = { nominalInput = it },
            label = "Номинальный размер D",
            unit = "мм",
            onStep = { step ->
                val current = nominalInput.toDoubleOrNull() ?: 0.0
                val next = (current + step).coerceAtLeast(1.0)
                nominalInput = if (next % 1.0 == 0.0) next.toInt().toString() else next.toString()
            }
        )

        if (mode == 0) {
            // Одиночный допуск
            Text("Буква отклонения", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Популярные валы и отверстия
                val quickLetters = listOf("H", "h", "g", "f", "e", "d", "js", "k", "m", "n", "p", "r", "s", "A", "D", "F")
                quickLetters.forEach { letter ->
                    FilterChip(
                        selected = singleLetter == letter,
                        onClick = { singleLetter = letter },
                        label = { Text(letter, fontWeight = FontWeight.Bold, maxLines = 1) }
                    )
                }
            }

            Text("Квалитет точности (цифра)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allQualites.forEach { q ->
                    FilterChip(
                        selected = singleQualite == q,
                        onClick = { singleQualite = q },
                        label = { Text("$q", fontWeight = FontWeight.Bold, maxLines = 1) }
                    )
                }
            }

            val result = remember(nominal, singleLetter, singleQualite) {
                if (nominal != null && nominal > 0.0) {
                    try {
                        IsoTolerancesEngine.calculateTolerance(nominal, singleLetter, singleQualite)
                    } catch (e: Exception) {
                        null
                    }
                } else null
            }

            if (result != null) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ПОЛЕ: ⌀$nominal ${result.designation}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Верхнее: ${result.upperDevString}  |  Нижнее: ${result.lowerDevString}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CncResultCard(
                        title = "Максимальный (D max)",
                        value = "%.3f".format(result.maxSizeMm),
                        subtitle = "мм",
                        modifier = Modifier.weight(1f)
                    )
                    CncResultCard(
                        title = "Минимальный (D min)",
                        value = "%.3f".format(result.minSizeMm),
                        subtitle = "мм",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Корректор ЧПУ
                CncResultCard(
                    title = "ДЛЯ КОРРЕКТОРА ЧПУ (СЕРЕДИНА ПОЛЯ)",
                    value = "⌀ %.4f мм".format(result.midSizeMm),
                    subtitle = "Допуск IT = ${result.toleranceUm.toInt()} мкм",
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
                        Text("Введите номинальный размер D", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("Укажите размер выше для расчета предельных отклонений и корректора ЧПУ", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            // Режим Посадки
            Text("Популярные посадки (быстрый выбор)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("H7/h6", "H", 7 to ("h" to 6)),
                    Triple("H7/g6", "H", 7 to ("g" to 6)),
                    Triple("H7/f7", "H", 7 to ("f" to 7)),
                    Triple("H7/js6", "H", 7 to ("js" to 6)),
                    Triple("H7/k6", "H", 7 to ("k" to 6)),
                    Triple("H7/p6", "H", 7 to ("p" to 6)),
                    Triple("H8/h8", "H", 8 to ("h" to 8)),
                    Triple("H8/f8", "H", 8 to ("f" to 8))
                ).forEach { (presetName, hL, pair) ->
                    val (hQ, sPair) = pair
                    val (sL, sQ) = sPair
                    val isSelected = holeLetter == hL && holeQualite == hQ && shaftLetter == sL && shaftQualite == sQ
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            holeLetter = hL
                            holeQualite = hQ
                            shaftLetter = sL
                            shaftQualite = sQ
                        },
                        label = { Text(presetName, fontWeight = FontWeight.Bold, maxLines = 1) }
                    )
                }
            }

            // Настройка Отверстия
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Отверстие:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("$holeLetter$holeQualite", fontWeight = FontWeight.Black, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    }

                    // Буква отверстия
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("H", "F", "G", "JS", "K", "M", "N", "P", "D", "E").forEach { letter ->
                            FilterChip(
                                selected = holeLetter == letter,
                                onClick = { holeLetter = letter },
                                label = { Text(letter, fontWeight = FontWeight.Bold, maxLines = 1) }
                            )
                        }
                    }

                    // Квалитет отверстия (без IT, просто цифры в 1 строку)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(6, 7, 8, 9, 10, 11).forEach { q ->
                            FilterChip(
                                selected = holeQualite == q,
                                onClick = { holeQualite = q },
                                label = { Text("$q", fontWeight = FontWeight.Bold, maxLines = 1) }
                            )
                        }
                    }
                }
            }

            // Настройка Вала
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Вал:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        Text("$shaftLetter$shaftQualite", fontWeight = FontWeight.Black, fontSize = 18.sp, color = MaterialTheme.colorScheme.secondary)
                    }

                    // Буква вала
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("h", "g", "f", "e", "d", "js", "k", "m", "n", "p", "r", "s").forEach { letter ->
                            FilterChip(
                                selected = shaftLetter == letter,
                                onClick = { shaftLetter = letter },
                                label = { Text(letter, fontWeight = FontWeight.Bold, maxLines = 1) }
                            )
                        }
                    }

                    // Квалитет вала (без IT, просто цифры в 1 строку)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(5, 6, 7, 8, 9, 10, 11).forEach { q ->
                            FilterChip(
                                selected = shaftQualite == q,
                                onClick = { shaftQualite = q },
                                label = { Text("$q", fontWeight = FontWeight.Bold, maxLines = 1) }
                            )
                        }
                    }
                }
            }

            val fitResult = remember(nominal, holeLetter, holeQualite, shaftLetter, shaftQualite) {
                if (nominal != null && nominal > 0.0) {
                    try {
                        IsoTolerancesEngine.calculateFit(nominal, holeLetter, holeQualite, shaftLetter, shaftQualite)
                    } catch (e: Exception) {
                        null
                    }
                } else null
            }

            if (fitResult != null) {
                val badgeColor = when (fitResult.fitType) {
                    FitType.CLEARANCE -> Color(0xFF2EC4B6)
                    FitType.TRANSITION -> Color(0xFFFFBF69)
                    FitType.INTERFERENCE -> Color(0xFFE71D36)
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = badgeColor.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ПОСАДКА ⌀$nominal ${fitResult.hole.designation}/${fitResult.shaft.designation}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Тип: ${fitResult.fitType.titleRu}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = badgeColor
                            )
                        }
                    }
                }

                // График
                ToleranceChartCanvas(fitResult = fitResult)

                // Детали зазоров / натягов
                val maxC = fitResult.maxClearanceUm
                val minC = fitResult.minClearanceUm
                val maxI = fitResult.maxInterferenceUm

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    if (maxC != null) {
                        CncResultCard(
                            title = "Макс. зазор S max",
                            value = "${maxC.toInt()} мкм",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (minC != null) {
                        CncResultCard(
                            title = "Мин. зазор S min",
                            value = "${minC.toInt()} мкм",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (maxI != null) {
                        CncResultCard(
                            title = "Макс. натяг N max",
                            value = "${maxI.toInt()} мкм",
                            modifier = Modifier.weight(1f)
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
                        Text("Введите номинальный размер D", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("Укажите размер выше для расчета предельных зазоров, натягов и построения графика посадки", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
