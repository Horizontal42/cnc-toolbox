package com.cnc.toolbox.feature.tolerances

import com.cnc.toolbox.core.model.FitType
import com.cnc.toolbox.feature.tolerances.engine.IsoTolerancesEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class IsoTolerancesEngineTest {

    @Test
    fun testHole50H7() {
        val result = IsoTolerancesEngine.calculateTolerance(50.0, "H", 7)
        assertEquals(25.0, result.toleranceUm, 0.001)
        assertEquals(25.0, result.upperDeviationUm, 0.001)
        assertEquals(0.0, result.lowerDeviationUm, 0.001)
        assertEquals(50.025, result.maxSizeMm, 0.0001)
        assertEquals(50.000, result.minSizeMm, 0.0001)
        assertEquals(50.0125, result.midSizeMm, 0.0001)
    }

    @Test
    fun testShaft50g6() {
        val result = IsoTolerancesEngine.calculateTolerance(50.0, "g", 6)
        assertEquals(16.0, result.toleranceUm, 0.001)
        assertEquals(-9.0, result.upperDeviationUm, 0.001)
        assertEquals(-25.0, result.lowerDeviationUm, 0.001)
        assertEquals(49.991, result.maxSizeMm, 0.0001)
        assertEquals(49.975, result.minSizeMm, 0.0001)
    }

    @Test
    fun testShaft50js6() {
        val result = IsoTolerancesEngine.calculateTolerance(50.0, "js", 6)
        assertEquals(16.0, result.toleranceUm, 0.001)
        assertEquals(8.0, result.upperDeviationUm, 0.001)
        assertEquals(-8.0, result.lowerDeviationUm, 0.001)
    }

    @Test
    fun testHole50K7DeltaCorrection() {
        // Проверка правила Дельта по ГОСТ 25346: ES = -ei + (IT7 - IT6) = -2 + (25 - 16) = +7 мкм
        val result = IsoTolerancesEngine.calculateTolerance(50.0, "K", 7)
        assertEquals(25.0, result.toleranceUm, 0.001)
        assertEquals(7.0, result.upperDeviationUm, 0.001)
        assertEquals(-18.0, result.lowerDeviationUm, 0.001)
    }

    @Test
    fun testHole50M7DeltaCorrection() {
        // ES = -9 + 9 = 0, EI = -25 мкм
        val result = IsoTolerancesEngine.calculateTolerance(50.0, "M", 7)
        assertEquals(25.0, result.toleranceUm, 0.001)
        assertEquals(0.0, result.upperDeviationUm, 0.001)
        assertEquals(-25.0, result.lowerDeviationUm, 0.001)
    }

    @Test
    fun testHole50P7DeltaCorrection() {
        // ES = -26 + 9 = -17, EI = -42 мкм
        val result = IsoTolerancesEngine.calculateTolerance(50.0, "P", 7)
        assertEquals(25.0, result.toleranceUm, 0.001)
        assertEquals(-17.0, result.upperDeviationUm, 0.001)
        assertEquals(-42.0, result.lowerDeviationUm, 0.001)
    }

    @Test
    fun testFit50H7g6() {
        val fit = IsoTolerancesEngine.calculateFit(50.0, "H", 7, "g", 6)
        assertEquals(FitType.CLEARANCE, fit.fitType)
        assertEquals(50.0, fit.maxClearanceUm!!, 0.001)
        assertEquals(9.0, fit.minClearanceUm!!, 0.001)
        assertEquals(41.0, fit.fitToleranceUm, 0.001)
    }
}
