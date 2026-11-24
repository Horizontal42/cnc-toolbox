package com.cnc.toolbox.feature.tolerances.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cnc.toolbox.core.model.FitResult
import com.cnc.toolbox.core.ui.theme.HoleColor
import com.cnc.toolbox.core.ui.theme.ShaftColor
import com.cnc.toolbox.core.ui.theme.ZeroLineColor
import kotlin.math.abs
import kotlin.math.max

@Composable
fun ToleranceChartCanvas(
    fitResult: FitResult,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Схема сопряжения",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).background(HoleColor, RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Отверстие", fontSize = 12.sp, color = HoleColor)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).background(ShaftColor, RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Вал", fontSize = 12.sp, color = ShaftColor)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            val width = size.width
            val height = size.height
            val centerY = height / 2f

            // Определение масштаба по высоте
            val hole = fitResult.hole
            val shaft = fitResult.shaft
            val maxDev = maxOf(
                abs(hole.upperDeviationUm),
                abs(hole.lowerDeviationUm),
                abs(shaft.upperDeviationUm),
                abs(shaft.lowerDeviationUm),
                20.0
            ) * 1.3

            val scaleY = (height / 2f) / maxDev.toFloat()

            // 1. Нулевая линия
            drawLine(
                color = ZeroLineColor,
                start = Offset(0f, centerY),
                end = Offset(width, centerY),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
            )

            val barWidth = width * 0.28f
            val holeStartX = width * 0.15f
            val shaftStartX = width * 0.57f

            // 2. Блок отверстия (Hole)
            val holeTopY = centerY - (hole.upperDeviationUm.toFloat() * scaleY)
            val holeBottomY = centerY - (hole.lowerDeviationUm.toFloat() * scaleY)
            val holeHeight = max(abs(holeBottomY - holeTopY), 4f)
            val holeMinY = minOf(holeTopY, holeBottomY)

            drawRect(
                color = HoleColor.copy(alpha = 0.85f),
                topLeft = Offset(holeStartX, holeMinY),
                size = Size(barWidth, holeHeight)
            )
            drawRect(
                color = HoleColor,
                topLeft = Offset(holeStartX, holeMinY),
                size = Size(barWidth, holeHeight),
                style = Stroke(width = 2f)
            )

            // 3. Блок вала (Shaft)
            val shaftTopY = centerY - (shaft.upperDeviationUm.toFloat() * scaleY)
            val shaftBottomY = centerY - (shaft.lowerDeviationUm.toFloat() * scaleY)
            val shaftHeight = max(abs(shaftBottomY - shaftTopY), 4f)
            val shaftMinY = minOf(shaftTopY, shaftBottomY)

            drawRect(
                color = ShaftColor.copy(alpha = 0.85f),
                topLeft = Offset(shaftStartX, shaftMinY),
                size = Size(barWidth, shaftHeight)
            )
            drawRect(
                color = ShaftColor,
                topLeft = Offset(shaftStartX, shaftMinY),
                size = Size(barWidth, shaftHeight),
                style = Stroke(width = 2f)
            )
        }
    }
}
