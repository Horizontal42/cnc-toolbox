package com.cnc.toolbox.core.model

enum class FitType(val titleRu: String) {
    CLEARANCE("С зазором"),
    TRANSITION("Переходная"),
    INTERFERENCE("С натягом")
}

data class ToleranceResult(
    val nominalSize: Double,
    val designation: String,
    val isHole: Boolean,
    val upperDeviationUm: Double,
    val lowerDeviationUm: Double,
    val toleranceUm: Double,
    val maxSizeMm: Double,
    val minSizeMm: Double,
    val midSizeMm: Double
) {
    val upperDevString: String
        get() = formatDeviation(upperDeviationUm)

    val lowerDevString: String
        get() = formatDeviation(lowerDeviationUm)

    companion object {
        fun formatDeviation(devUm: Double): String {
            val rounded = Math.round(devUm * 10.0) / 10.0
            return if (rounded > 0) "+$rounded мкм"
            else if (rounded < 0) "$rounded мкм"
            else "0 мкм"
        }
    }
}

data class FitResult(
    val nominalSize: Double,
    val hole: ToleranceResult,
    val shaft: ToleranceResult,
    val fitType: FitType,
    val maxClearanceUm: Double?,
    val minClearanceUm: Double?,
    val maxInterferenceUm: Double?,
    val minInterferenceUm: Double?,
    val fitToleranceUm: Double
)

interface CncFeature {
    val id: String
    val title: String
    val shortTitle: String
    val description: String
    val route: String
    val defaultEnabled: Boolean
}
