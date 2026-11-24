package com.cnc.toolbox.feature.tolerances.engine

import com.cnc.toolbox.core.model.FitResult
import com.cnc.toolbox.core.model.FitType
import com.cnc.toolbox.core.model.ToleranceResult
import kotlin.math.cbrt
import kotlin.math.roundToInt

object IsoTolerancesEngine {

    // Шаги номинальных диаметров до 500 мм по ГОСТ 25346-89 / ISO 286-1
    val DIAMETER_STEPS_UP_TO_500 = listOf(
        3.0 to 1.732,       // 0..3 (среднее D = sqrt(1*3) = 1.732)
        6.0 to 4.243,       // 3..6 (D = sqrt(3*6) = 4.243)
        10.0 to 7.746,      // 6..10
        18.0 to 13.416,     // 10..18
        30.0 to 23.238,     // 18..30
        50.0 to 38.730,     // 30..50
        80.0 to 63.246,     // 50..80
        120.0 to 97.980,    // 80..120
        180.0 to 146.969,   // 120..180
        250.0 to 212.132,   // 180..250
        315.0 to 280.624,   // 250..315
        400.0 to 354.965,   // 315..400
        500.0 to 447.214    // 400..500
    )

    // Множители i для квалитетов IT5..IT18
    val IT_FACTORS = mapOf(
        5 to 7.0,
        6 to 10.0,
        7 to 16.0,
        8 to 25.0,
        9 to 40.0,
        10 to 64.0,
        11 to 100.0,
        12 to 160.0,
        13 to 250.0,
        14 to 400.0,
        15 to 640.0,
        16 to 1000.0,
        17 to 1600.0,
        18 to 2500.0
    )

    // Табличные значения IT (мкм) для диапазона до 500 мм для 13 интервалов
    val STANDARD_IT_TABLE = mapOf(
        4 to listOf(3.0, 4.0, 4.0, 5.0, 6.0, 7.0, 8.0, 10.0, 12.0, 14.0, 16.0, 18.0, 20.0),
        5 to listOf(4.0, 5.0, 6.0, 8.0, 9.0, 11.0, 13.0, 15.0, 18.0, 20.0, 23.0, 25.0, 27.0),
        6 to listOf(6.0, 8.0, 9.0, 11.0, 13.0, 16.0, 19.0, 22.0, 25.0, 29.0, 32.0, 36.0, 40.0),
        7 to listOf(10.0, 12.0, 15.0, 18.0, 21.0, 25.0, 30.0, 35.0, 40.0, 46.0, 52.0, 57.0, 63.0),
        8 to listOf(14.0, 18.0, 22.0, 27.0, 33.0, 39.0, 46.0, 54.0, 63.0, 72.0, 81.0, 89.0, 97.0),
        9 to listOf(25.0, 30.0, 36.0, 43.0, 52.0, 62.0, 74.0, 87.0, 100.0, 115.0, 130.0, 140.0, 155.0),
        10 to listOf(40.0, 48.0, 58.0, 70.0, 84.0, 100.0, 120.0, 140.0, 160.0, 185.0, 210.0, 230.0, 250.0),
        11 to listOf(60.0, 75.0, 90.0, 110.0, 130.0, 160.0, 190.0, 220.0, 250.0, 290.0, 320.0, 360.0, 400.0),
        12 to listOf(100.0, 120.0, 150.0, 180.0, 210.0, 250.0, 300.0, 350.0, 400.0, 460.0, 520.0, 570.0, 630.0),
        13 to listOf(140.0, 180.0, 220.0, 270.0, 330.0, 390.0, 460.0, 540.0, 630.0, 720.0, 810.0, 890.0, 970.0),
        14 to listOf(250.0, 300.0, 360.0, 430.0, 520.0, 620.0, 740.0, 870.0, 1000.0, 1150.0, 1300.0, 1400.0, 1550.0)
    )

    // Основные отклонения валов (мкм)
    val SHAFT_DEVIATION_TABLE = mapOf(
        "a" to listOf(-270.0, -270.0, -280.0, -290.0, -300.0, -310.0, -320.0, -340.0, -360.0, -380.0, -410.0, -440.0, -480.0),
        "b" to listOf(-140.0, -140.0, -150.0, -150.0, -160.0, -170.0, -180.0, -200.0, -210.0, -230.0, -240.0, -260.0, -280.0),
        "c" to listOf(-60.0, -70.0, -80.0, -95.0, -110.0, -130.0, -150.0, -180.0, -210.0, -230.0, -250.0, -280.0, -310.0),
        "d" to listOf(-20.0, -30.0, -40.0, -50.0, -65.0, -80.0, -100.0, -120.0, -145.0, -170.0, -190.0, -210.0, -230.0),
        "e" to listOf(-14.0, -20.0, -25.0, -32.0, -40.0, -50.0, -60.0, -72.0, -85.0, -100.0, -110.0, -125.0, -135.0),
        "f" to listOf(-6.0, -10.0, -13.0, -16.0, -20.0, -25.0, -30.0, -36.0, -43.0, -50.0, -56.0, -62.0, -68.0),
        "g" to listOf(-2.0, -4.0, -5.0, -6.0, -7.0, -9.0, -10.0, -12.0, -14.0, -15.0, -17.0, -18.0, -20.0),
        "h" to listOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0),
        "j" to listOf(0.0, 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 6.0, 7.0, 7.0, 7.0, 7.0, 7.0),
        "k" to listOf(0.0, 1.0, 1.0, 1.0, 2.0, 2.0, 2.0, 3.0, 3.0, 4.0, 4.0, 4.0, 5.0),
        "m" to listOf(2.0, 4.0, 6.0, 7.0, 8.0, 9.0, 11.0, 13.0, 15.0, 17.0, 20.0, 21.0, 23.0),
        "n" to listOf(4.0, 8.0, 10.0, 12.0, 15.0, 17.0, 20.0, 23.0, 27.0, 31.0, 34.0, 37.0, 40.0),
        "p" to listOf(6.0, 12.0, 15.0, 18.0, 22.0, 26.0, 32.0, 37.0, 43.0, 50.0, 56.0, 62.0, 68.0),
        "r" to listOf(10.0, 15.0, 19.0, 23.0, 28.0, 34.0, 41.0, 48.0, 56.0, 65.0, 73.0, 81.0, 89.0),
        "s" to listOf(14.0, 19.0, 23.0, 28.0, 35.0, 43.0, 53.0, 62.0, 73.0, 85.0, 96.0, 108.0, 119.0),
        "t" to listOf(18.0, 24.0, 28.0, 33.0, 41.0, 51.0, 64.0, 76.0, 90.0, 106.0, 121.0, 136.0, 151.0),
        "u" to listOf(20.0, 28.0, 34.0, 40.0, 50.0, 63.0, 80.0, 96.0, 114.0, 135.0, 155.0, 175.0, 195.0),
        "v" to listOf(24.0, 34.0, 41.0, 48.0, 60.0, 76.0, 98.0, 118.0, 142.0, 168.0, 194.0, 220.0, 246.0),
        "x" to listOf(28.0, 40.0, 48.0, 56.0, 70.0, 90.0, 116.0, 142.0, 172.0, 204.0, 236.0, 268.0, 300.0),
        "z" to listOf(35.0, 50.0, 60.0, 72.0, 90.0, 118.0, 152.0, 186.0, 226.0, 268.0, 310.0, 352.0, 394.0)
    )

    fun getStepIndex(nominal: Double): Int {
        val idx = DIAMETER_STEPS_UP_TO_500.indexOfFirst { nominal <= it.first }
        return if (idx >= 0) idx else DIAMETER_STEPS_UP_TO_500.lastIndex
    }

    fun calculateToleranceUnit(d: Double): Double {
        return 0.45 * cbrt(d) + 0.001 * d
    }

    fun getItValue(nominal: Double, qualite: Int): Double {
        val idx = getStepIndex(nominal)
        STANDARD_IT_TABLE[qualite]?.let { table ->
            if (idx in table.indices) return table[idx]
        }
        val dMean = DIAMETER_STEPS_UP_TO_500[idx].second
        val i = calculateToleranceUnit(dMean)
        val factor = IT_FACTORS[qualite] ?: 16.0
        return (factor * i).roundToInt().toDouble()
    }

    /**
     * Поправка Дельта (Delta) по ГОСТ 25346 / ISO 286 для отверстий K, M, N (квалитеты 3..8)
     * и P..ZC (квалитеты 3..7) при размерах > 3 мм:
     * Delta = IT_n - IT_{n-1}
     */
    private fun getHoleDelta(nominal: Double, qualite: Int, normLetter: String): Double {
        if (nominal <= 3.0) return 0.0
        val isApplicable = when (normLetter) {
            "k", "m", "n" -> qualite in 3..8
            "p", "r", "s", "t", "u", "v", "x", "z" -> qualite in 3..7
            else -> false
        }
        if (!isApplicable) return 0.0
        val itCurrent = getItValue(nominal, qualite)
        val itPrev = getItValue(nominal, qualite - 1)
        return itCurrent - itPrev
    }

    fun calculateTolerance(nominal: Double, letter: String, qualite: Int): ToleranceResult {
        require(nominal > 0) { "Номинальный размер должен быть больше 0" }
        val isHole = letter.first().isUpperCase()
        val normLetter = letter.lowercase()
        val itVal = getItValue(nominal, qualite)
        val stepIdx = getStepIndex(nominal)

        val upperDevUm: Double
        val lowerDevUm: Double

        if (normLetter == "js") {
            val half = itVal / 2.0
            upperDevUm = half
            lowerDevUm = -half
        } else if (normLetter == "h") {
            if (isHole) {
                lowerDevUm = 0.0
                upperDevUm = itVal
            } else {
                upperDevUm = 0.0
                lowerDevUm = -itVal
            }
        } else {
            val baseDev = SHAFT_DEVIATION_TABLE[normLetter]?.getOrNull(stepIdx) ?: 0.0

            if (!isHole) {
                // Вал
                if (baseDev <= 0) {
                    upperDevUm = baseDev
                    lowerDevUm = baseDev - itVal
                } else {
                    lowerDevUm = baseDev
                    upperDevUm = baseDev + itVal
                }
            } else {
                // Отверстие
                if (baseDev <= 0) {
                    // Нижнее отклонение EI = -es
                    lowerDevUm = -baseDev
                    upperDevUm = lowerDevUm + itVal
                } else {
                    // Верхнее отклонение ES = -ei + Delta
                    val delta = getHoleDelta(nominal, qualite, normLetter)
                    upperDevUm = -baseDev + delta
                    lowerDevUm = upperDevUm - itVal
                }
            }
        }

        val maxMm = nominal + (upperDevUm / 1000.0)
        val minMm = nominal + (lowerDevUm / 1000.0)
        val midMm = (maxMm + minMm) / 2.0

        return ToleranceResult(
            nominalSize = nominal,
            designation = "$letter$qualite",
            isHole = isHole,
            upperDeviationUm = upperDevUm,
            lowerDeviationUm = lowerDevUm,
            toleranceUm = itVal,
            maxSizeMm = maxMm,
            minSizeMm = minMm,
            midSizeMm = midMm
        )
    }

    fun calculateFit(nominal: Double, holeLetter: String, holeQualite: Int, shaftLetter: String, shaftQualite: Int): FitResult {
        val holeRes = calculateTolerance(nominal, holeLetter.uppercase(), holeQualite)
        val shaftRes = calculateTolerance(nominal, shaftLetter.lowercase(), shaftQualite)

        val sMax = holeRes.upperDeviationUm - shaftRes.lowerDeviationUm
        val sMin = holeRes.lowerDeviationUm - shaftRes.upperDeviationUm

        val fitType: FitType
        val maxClearance: Double?
        val minClearance: Double?
        val maxInterference: Double?
        val minInterference: Double?

        if (sMin >= 0) {
            fitType = FitType.CLEARANCE
            maxClearance = sMax
            minClearance = sMin
            maxInterference = null
            minInterference = null
        } else if (sMax <= 0) {
            fitType = FitType.INTERFERENCE
            maxClearance = null
            minClearance = null
            maxInterference = -sMin
            minInterference = -sMax
        } else {
            fitType = FitType.TRANSITION
            maxClearance = sMax
            minClearance = null
            maxInterference = -sMin
            minInterference = null
        }

        val totalTolerance = holeRes.toleranceUm + shaftRes.toleranceUm

        return FitResult(
            nominalSize = nominal,
            hole = holeRes,
            shaft = shaftRes,
            fitType = fitType,
            maxClearanceUm = maxClearance,
            minClearanceUm = minClearance,
            maxInterferenceUm = maxInterference,
            minInterferenceUm = minInterference,
            fitToleranceUm = totalTolerance
        )
    }
}
