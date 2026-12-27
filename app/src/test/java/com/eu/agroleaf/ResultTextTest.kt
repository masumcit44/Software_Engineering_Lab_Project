package com.eu.agroleaf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Unit tests for ResultText (what is shown and what is saved) and the photo size check.
class ResultTextTest {

    @Test
    fun percent_isRounded() {
        assertEquals(87, ResultText.percent(0.873f))
        assertEquals(88, ResultText.percent(0.875f))
        assertEquals(100, ResultText.percent(1f))
        assertEquals(0, ResultText.percent(0f))
    }

    @Test
    fun bulletList_putsOneTipPerLine() {
        assertEquals("• a\n• b", ResultText.bulletList(listOf("a", "b")))
    }

    @Test
    fun bulletList_skipsEmptyLinesAndSpaces() {
        assertEquals("• a\n• b", ResultText.bulletList(listOf(" a ", "", "  ", "b")))
        assertEquals("", ResultText.bulletList(emptyList()))
    }

    @Test
    fun onlyClearDiseaseResults_areSaved() {
        assertTrue(ResultText.shouldSave(Prediction(ResultType.DISEASE, "blast", 0.97f)))
        assertTrue(ResultText.shouldSave(Prediction(ResultType.DISEASE, "healthy", 0.90f)))
        assertFalse(ResultText.shouldSave(Prediction(ResultType.NOT_SURE, "blast", 0.40f)))
        assertFalse(ResultText.shouldSave(Prediction(ResultType.NOT_RICE, "not_rice", 0.99f)))
    }

    @Test
    fun decisionThenSave_endToEnd() {
        // The same probabilities go through decide() and then the save rule
        val clear = decide(floatArrayOf(0f, 0.95f, 0.03f, 0f, 0f, 0f, 0.02f))
        val unclear = decide(floatArrayOf(0.3f, 0.3f, 0.2f, 0.1f, 0f, 0f, 0.1f))
        assertTrue(ResultText.shouldSave(clear))
        assertFalse(ResultText.shouldSave(unclear))
    }

    @Test
    fun tinyPhotos_areRejected() {
        assertFalse(PhotoLoader.isBigEnough(50, 400))
        assertFalse(PhotoLoader.isBigEnough(99, 99))
        assertTrue(PhotoLoader.isBigEnough(100, 100))
        assertTrue(PhotoLoader.isBigEnough(4000, 3000))
    }
}
