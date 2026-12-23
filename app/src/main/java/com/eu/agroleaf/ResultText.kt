package com.eu.agroleaf

import kotlin.math.roundToInt

// Small rules for showing and saving results. No Android code here, so they are unit-tested
// (app/src/test/.../ResultTextTest.kt).
object ResultText {

    // 0.873 -> 87
    fun percent(confidence: Float): Int = (confidence * 100).roundToInt()

    // ["a", "b"] -> "• a\n• b"
    fun bulletList(items: List<String>): String {
        val text = StringBuilder()
        for (item in items) {
            if (item.isBlank()) continue
            text.append("• ").append(item.trim()).append("\n")
        }
        return text.toString().trim()
    }

    // Feature F10 + proposal 4.3: only results with enough confidence are saved
    // ("Not Sure" and "Not Rice" are never saved, so every saved scan has a disease)
    fun shouldSave(prediction: Prediction): Boolean = prediction.type == ResultType.DISEASE
}
