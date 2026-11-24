package com.cnc.toolbox.feature.cuttingspeeds.engine

import kotlin.math.PI
import kotlin.math.roundToInt

data class MillingParams(
    val toolDiameterMm: Double,
    val cuttingSpeedVc: Double,
    val flutesZ: Int,
    val feedPerToothFz: Double,
    val axialDepthAp: Double = 0.0,
    val radialDepthAe: Double = 0.0
)

data class TurningParams(
    val workpieceDiameterMm: Double,
    val cuttingSpeedVc: Double,
    val feedPerRevFn: Double
)

data class MachiningResult(
    val rpm: Int,
    val tableFeedMmMin: Double,
    val materialRemovalRateCm3Min: Double? = null
)

object CuttingSpeedEngine {

    fun calculateMilling(params: MillingParams): MachiningResult {
        require(params.toolDiameterMm > 0) { "Диаметр инструмента должен быть больше 0" }
        require(params.cuttingSpeedVc > 0) { "Скорость резания должна быть больше 0" }

        val rpm = ((1000.0 * params.cuttingSpeedVc) / (PI * params.toolDiameterMm)).roundToInt()
        val feedMmMin = rpm * params.flutesZ * params.feedPerToothFz
        val mrr = if (params.axialDepthAp > 0 && params.radialDepthAe > 0) {
            (params.axialDepthAp * params.radialDepthAe * feedMmMin) / 1000.0
        } else null

        return MachiningResult(
            rpm = rpm,
            tableFeedMmMin = Math.round(feedMmMin * 10.0) / 10.0,
            materialRemovalRateCm3Min = mrr?.let { Math.round(it * 10.0) / 10.0 }
        )
    }

    fun calculateTurning(params: TurningParams): MachiningResult {
        require(params.workpieceDiameterMm > 0) { "Диаметр детали должен быть больше 0" }
        require(params.cuttingSpeedVc > 0) { "Скорость резания должна быть больше 0" }

        val rpm = ((1000.0 * params.cuttingSpeedVc) / (PI * params.workpieceDiameterMm)).roundToInt()
        val feedMmMin = rpm * params.feedPerRevFn

        return MachiningResult(
            rpm = rpm,
            tableFeedMmMin = Math.round(feedMmMin * 10.0) / 10.0
        )
    }
}
