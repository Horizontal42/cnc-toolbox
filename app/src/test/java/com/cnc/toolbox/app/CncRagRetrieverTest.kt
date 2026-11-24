package com.cnc.toolbox.app

import com.cnc.toolbox.app.ai.rag.CncRagRetriever
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CncRagRetrieverTest {

    @Test
    fun testRetrieveFanucAlarm414() {
        val results = CncRagRetriever.retrieve("У меня выскочил аларм 414 на станке Fanuc 0i", topK = 3)
        assertTrue("Должен найтись фрагмент для аларма 414", results.isNotEmpty())
        assertEquals("alarm_fanuc_414", results[0].doc.id)
    }

    @Test
    fun testRetrieveG76ThreadCycle() {
        val results = CncRagRetriever.retrieve("Как нарезать резьбу М16х2 через цикл G76?", topK = 3)
        assertTrue("Должен найтись фрагмент для G76", results.isNotEmpty())
        assertEquals("cycle_fanuc_g76", results[0].doc.id)
        assertTrue(results[0].doc.content.contains("P(m)(r)(a)"))
    }

    @Test
    fun testRetrieveSinumerikCycle95() {
        val results = CncRagRetriever.retrieve("Какой аналог G71 в Siemens Sinumerik? Контур CYCLE95", topK = 3)
        assertTrue("Должен найтись фрагмент для CYCLE95", results.isNotEmpty())
        assertEquals("cycle_sinumerik_cycle95", results[0].doc.id)
    }

    @Test
    fun testRetrieveTappingFormulas() {
        val results = CncRagRetriever.retrieve("Какое сверло нужно под раскатник резьбы М10х1.5?", topK = 3)
        assertTrue("Должен найтись фрагмент для формул сверления", results.isNotEmpty())
        assertEquals("threads_tapping_formulas", results[0].doc.id)
    }

    @Test
    fun testBuildRagContext() {
        val (context, titles) = CncRagRetriever.buildRagContext("Fanuc 414 servo error")
        assertNotNull(context)
        assertTrue(titles.contains("Fanuc 0i/31i: Диагностика Servo Alarm 414 (Axis Detect Err)"))
        assertTrue(context!!.contains("DGNOS"))
    }
}
