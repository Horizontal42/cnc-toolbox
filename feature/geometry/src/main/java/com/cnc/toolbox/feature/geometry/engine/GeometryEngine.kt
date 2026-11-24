package com.cnc.toolbox.feature.geometry.engine

import kotlin.math.*

data class HoleCoordinate(
    val index: Int,
    val angleDeg: Double,
    val x: Double,
    val y: Double
)

object GeometryEngine {

    fun calculateBoltCircle(
        pcdDiameterMm: Double,
        holesCount: Int,
        startAngleDeg: Double = 0.0,
        centerX: Double = 0.0,
        centerY: Double = 0.0
    ): List<HoleCoordinate> {
        require(holesCount > 0) { "Количество отверстий должно быть > 0" }
        require(pcdDiameterMm > 0) { "Диаметр делительной окружности должен быть > 0" }

        val radius = pcdDiameterMm / 2.0
        val stepAngle = 360.0 / holesCount

        return (0 until holesCount).map { i ->
            val angle = (startAngleDeg + i * stepAngle) % 360.0
            val rad = Math.toRadians(angle)
            val x = centerX + radius * cos(rad)
            val y = centerY + radius * sin(rad)
            HoleCoordinate(
                index = i + 1,
                angleDeg = Math.round(angle * 100.0) / 100.0,
                x = Math.round(x * 1000.0) / 1000.0,
                y = Math.round(y * 1000.0) / 1000.0
            )
        }
    }

    /**
     * Расчет длины конической части сверла h (добавка к глубине отверстия)
     * @param drillDiameterMm Диаметр сверла
     * @param pointAngleDeg Угол при вершине (обычно 118° для HSS или 140° для твердосплава)
     */
    fun calculateDrillTipDepth(drillDiameterMm: Double, pointAngleDeg: Double = 118.0): Double {
        val halfAngleRad = Math.toRadians(pointAngleDeg / 2.0)
        val h = (drillDiameterMm / 2.0) / tan(halfAngleRad)
        return Math.round(h * 1000.0) / 1000.0
    }
}
