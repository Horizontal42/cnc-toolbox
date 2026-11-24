package com.cnc.toolbox.feature.threads.data

data class ThreadInfo(
    val name: String,
    val nominalDiameterMm: Double,
    val pitchMm: Double,
    val type: String, // "Метрическая крупная", "Метрическая мелкая", "Трубная G"
    val cutDrillMm: Double,
    val formDrillMm: Double
)

object ThreadDatabase {
    val THREADS = listOf(
        ThreadInfo("M3 x 0.5", 3.0, 0.5, "Метрическая", 2.5, 2.75),
        ThreadInfo("M4 x 0.7", 4.0, 0.7, "Метрическая", 3.3, 3.65),
        ThreadInfo("M5 x 0.8", 5.0, 0.8, "Метрическая", 4.2, 4.6),
        ThreadInfo("M6 x 1.0", 6.0, 1.0, "Метрическая", 5.0, 5.5),
        ThreadInfo("M8 x 1.25", 8.0, 1.25, "Метрическая", 6.8, 7.4),
        ThreadInfo("M8 x 1.0", 8.0, 1.0, "Метрическая мелкая", 7.0, 7.5),
        ThreadInfo("M10 x 1.5", 10.0, 1.5, "Метрическая", 8.5, 9.25),
        ThreadInfo("M10 x 1.25", 10.0, 1.25, "Метрическая мелкая", 8.8, 9.4),
        ThreadInfo("M10 x 1.0", 10.0, 1.0, "Метрическая мелкая", 9.0, 9.5),
        ThreadInfo("M12 x 1.75", 12.0, 1.75, "Метрическая", 10.2, 11.1),
        ThreadInfo("M12 x 1.5", 12.0, 1.5, "Метрическая мелкая", 10.5, 11.25),
        ThreadInfo("M12 x 1.25", 12.0, 1.25, "Метрическая мелкая", 10.8, 11.4),
        ThreadInfo("M14 x 2.0", 14.0, 2.0, "Метрическая", 12.0, 13.0),
        ThreadInfo("M16 x 2.0", 16.0, 2.0, "Метрическая", 14.0, 15.0),
        ThreadInfo("M16 x 1.5", 16.0, 1.5, "Метрическая мелкая", 14.5, 15.25),
        ThreadInfo("M20 x 2.5", 20.0, 2.5, "Метрическая", 17.5, 18.75),
        ThreadInfo("M20 x 1.5", 20.0, 1.5, "Метрическая мелкая", 18.5, 19.25),
        ThreadInfo("M24 x 3.0", 24.0, 3.0, "Метрическая", 21.0, 22.5),
        ThreadInfo("G 1/8\"", 9.73, 0.907, "Трубная G (BSP)", 8.8, 9.25),
        ThreadInfo("G 1/4\"", 13.16, 1.337, "Трубная G (BSP)", 11.8, 12.4),
        ThreadInfo("G 3/8\"", 16.66, 1.337, "Трубная G (BSP)", 15.25, 15.9),
        ThreadInfo("G 1/2\"", 20.95, 1.814, "Трубная G (BSP)", 19.0, 20.0),
        ThreadInfo("G 3/4\"", 26.44, 1.814, "Трубная G (BSP)", 24.5, 25.5),
        ThreadInfo("G 1\"", 33.25, 2.309, "Трубная G (BSP)", 30.75, 32.0)
    )

    fun calculateCustom(nominal: Double, pitch: Double): Pair<Double, Double> {
        val cut = nominal - pitch
        val form = nominal - (0.5 * pitch)
        return Pair(
            Math.round(cut * 100.0) / 100.0,
            Math.round(form * 100.0) / 100.0
        )
    }
}
