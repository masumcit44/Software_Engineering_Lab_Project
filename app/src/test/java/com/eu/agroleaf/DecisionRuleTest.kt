package com.eu.agroleaf

import org.junit.Assert.assertEquals
import org.junit.Test

// Unit tests for the decision rule in LeafClassifier.kt (fun decide).
// They run on the laptop, without a phone and without the model:
//   gradlew testDebugUnitTest
// Class order: healthy, blast, brown_spot, leaf_smut, tungro, sheath_blight, not_rice
class DecisionRuleTest {

    // Build the 7 probabilities in class order
    private fun probs(
        healthy: Float = 0f, blast: Float = 0f, brownSpot: Float = 0f, leafSmut: Float = 0f,
        tungro: Float = 0f, sheathBlight: Float = 0f, notRice: Float = 0f
    ) = floatArrayOf(healthy, blast, brownSpot, leafSmut, tungro, sheathBlight, notRice)

    @Test
    fun clearDisease_isShown() {
        val p = decide(probs(blast = 0.97f, brownSpot = 0.02f, notRice = 0.01f))
        assertEquals(ResultType.DISEASE, p.type)
        assertEquals("blast", p.classId)
        assertEquals(0.97f, p.confidence, 0.0001f)
    }

    @Test
    fun healthyLeaf_isShownAsResult() {
        val p = decide(probs(healthy = 0.90f, blast = 0.05f, notRice = 0.05f))
        assertEquals(ResultType.DISEASE, p.type)
        assertEquals("healthy", p.classId)
    }

    @Test
    fun lowConfidence_isNotSure() {
        val p = decide(probs(leafSmut = 0.40f, brownSpot = 0.35f, blast = 0.25f))
        assertEquals(ResultType.NOT_SURE, p.type)
        assertEquals("leaf_smut", p.classId)   // best guess is kept, but not shown as a result
    }

    @Test
    fun exactlyAtNotSureLimit_isShown() {
        // 0.57 is the limit: 0.57 itself is enough to show the disease
        val p = decide(probs(tungro = ModelConfig.NOT_SURE_THRESHOLD, healthy = 0.43f))
        assertEquals(ResultType.DISEASE, p.type)
        assertEquals("tungro", p.classId)
    }

    @Test
    fun justBelowNotSureLimit_isNotSure() {
        val p = decide(probs(tungro = 0.569f, healthy = 0.431f))
        assertEquals(ResultType.NOT_SURE, p.type)
    }

    @Test
    fun veryHighNotRice_isNotRice() {
        val p = decide(probs(notRice = 0.98f, healthy = 0.02f))
        assertEquals(ResultType.NOT_RICE, p.type)
        assertEquals("not_rice", p.classId)
    }

    @Test
    fun exactlyAtNotRiceLimit_isNotRice() {
        val p = decide(probs(notRice = ModelConfig.NOT_RICE_THRESHOLD, blast = 1f - ModelConfig.NOT_RICE_THRESHOLD))
        assertEquals(ResultType.NOT_RICE, p.type)
    }

    @Test
    fun notRiceBelowLimit_fallsToRiceClasses() {
        // not_rice is the biggest (0.90) but below 0.9471, and no rice class reaches 0.57
        val p = decide(probs(notRice = 0.90f, sheathBlight = 0.10f))
        assertEquals(ResultType.NOT_SURE, p.type)
        assertEquals("sheath_blight", p.classId)   // not_rice is never chosen as a disease
    }

    @Test
    fun tie_choosesFirstClass() {
        // Two classes equal: the first one in ModelConfig.CLASSES wins
        val p = decide(probs(blast = 0.5f, brownSpot = 0.5f))
        assertEquals("blast", p.classId)
    }

    @Test
    fun everyRiceClass_canBeShown() {
        val riceClasses = ModelConfig.CLASSES.filterIndexed { i, _ -> i != ModelConfig.NOT_RICE_INDEX }
        for ((i, id) in riceClasses.withIndex()) {
            val p = FloatArray(7)
            p[i] = 0.95f
            p[ModelConfig.NOT_RICE_INDEX] = 0.05f
            val result = decide(p)
            assertEquals(ResultType.DISEASE, result.type)
            assertEquals(id, result.classId)
        }
    }
}
