package com.cnc.toolbox.feature.geometry.engine

import kotlin.math.roundToInt
import kotlin.math.sqrt

data class RoughnessResult(
    val raUm: Double,
    val rzUm: Double,
    val recommendedFeedForRa16: Double,
    val recommendedFeedForRa32: Double
)

data class HardnessPoint(
    val hrc: Double,
    val hb: Int,
    val hv: Int,
    val strengthMpa: Int
)

object WorkshopMathEngine {

    /**
     * Расчет теоретической шероховатости поверхности при точении/строгании
     * @param feedMmRev Подача на оборот (мм/об)
     * @param noseRadiusMm Радиус при вершине пластины (мм), например 0.4, 0.8
     */
    fun calculateRoughness(feedMmRev: Double, noseRadiusMm: Double): RoughnessResult {
        require(feedMmRev > 0) { "Подача должна быть > 0" }
        require(noseRadiusMm > 0) { "Радиус пластины должен быть > 0" }

        // Rz = (f^2 * 1000) / (8 * r)  [мкм]
        val rz = (feedMmRev * feedMmRev * 1000.0) / (8.0 * noseRadiusMm)
        // Ra ~ Rz / 4
        val ra = rz / 4.0

        // Обратный расчет: f = sqrt(32 * r * Ra / 1000)
        val feedRa16 = sqrt((32.0 * noseRadiusMm * 1.6) / 1000.0)
        val feedRa32 = sqrt((32.0 * noseRadiusMm * 3.2) / 1000.0)

        return RoughnessResult(
            raUm = Math.round(ra * 100.0) / 100.0,
            rzUm = Math.round(rz * 100.0) / 100.0,
            recommendedFeedForRa16 = Math.round(feedRa16 * 1000.0) / 1000.0,
            recommendedFeedForRa32 = Math.round(feedRa32 * 1000.0) / 1000.0
        )
    }

    // Таблица соответствия твердости для конструкционных и легированных сталей (ГОСТ 22761 / ISO 18265)
    val HARDNESS_TABLE = listOf(
        HardnessPoint(20.0, 226, 238, 760),
        HardnessPoint(22.0, 237, 248, 800),
        HardnessPoint(25.0, 253, 266, 850),
        HardnessPoint(28.0, 271, 286, 915),
        HardnessPoint(30.0, 286, 302, 965),
        HardnessPoint(32.0, 301, 318, 1020),
        HardnessPoint(35.0, 327, 345, 1100),
        HardnessPoint(38.0, 353, 372, 1190),
        HardnessPoint(40.0, 371, 392, 1250),
        HardnessPoint(42.0, 390, 412, 1320),
        HardnessPoint(45.0, 421, 446, 1420),
        HardnessPoint(48.0, 451, 482, 1530),
        HardnessPoint(50.0, 475, 513, 1620),
        HardnessPoint(52.0, 500, 544, 1720),
        HardnessPoint(55.0, 545, 595, 1900),
        HardnessPoint(58.0, 601, 653, 2070),
        HardnessPoint(60.0, 654, 697, 2180),
        HardnessPoint(62.0, 688, 746, 2280),
        HardnessPoint(65.0, 739, 800, 2420)
    )

    fun convertHrc(hrc: Double): HardnessPoint {
        val clamped = hrc.coerceIn(20.0, 65.0)
        // Линейная интерполяция
        val idx = HARDNESS_TABLE.indexOfFirst { it.hrc >= clamped }
        if (idx <= 0) return HARDNESS_TABLE.first()
        if (idx >= HARDNESS_TABLE.size) return HARDNESS_TABLE.last()

        val p1 = HARDNESS_TABLE[idx - 1]
        val p2 = HARDNESS_TABLE[idx]
        val t = (clamped - p1.hrc) / (p2.hrc - p1.hrc)

        val hb = (p1.hb + t * (p2.hb - p1.hb)).roundToInt()
        val hv = (p1.hv + t * (p2.hv - p1.hv)).roundToInt()
        val sigma = (p1.strengthMpa + t * (p2.strengthMpa - p1.strengthMpa)).roundToInt()

        return HardnessPoint(clamped, hb, hv, sigma)
    }
}
