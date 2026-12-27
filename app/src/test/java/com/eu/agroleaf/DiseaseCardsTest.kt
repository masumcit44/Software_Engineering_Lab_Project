package com.eu.agroleaf

import com.eu.agroleaf.data.Disease
import org.junit.Assert.assertEquals
import org.junit.Test

// Unit tests for DiseaseCards (run on the laptop: gradlew testDebugUnitTest)
class DiseaseCardsTest {

    private fun d(id: String, bn: String = "নাম", en: String = "Name") =
        Disease(id, en, bn, "", "", "low", "")

    @Test
    fun normalDiseases_areKeptInOrder() {
        val list = listOf(d("blast"), d("brown_spot"), d("healthy"))
        assertEquals(listOf("blast", "brown_spot", "healthy"), DiseaseCards.visible(list).map { it.id })
    }

    @Test
    fun messageIds_areRemoved() {
        val list = listOf(d("blast"), d("not_rice"), d("not_sure"))
        assertEquals(listOf("blast"), DiseaseCards.visible(list).map { it.id })
    }

    @Test
    fun blankIdOrBlankNames_areRemoved() {
        val list = listOf(d(""), d("tungro", bn = " ", en = ""), d("blast"))
        assertEquals(listOf("blast"), DiseaseCards.visible(list).map { it.id })
    }

    @Test
    fun oneNameIsEnough() {
        assertEquals(1, DiseaseCards.visible(listOf(d("blast", bn = ""))).size)
    }

    @Test
    fun repeatedIds_giveOneCard() {
        assertEquals(1, DiseaseCards.visible(listOf(d("blast"), d("blast"))).size)
    }

    @Test
    fun emptyList_givesEmptyList() {
        assertEquals(0, DiseaseCards.visible(emptyList()).size)
    }
}
