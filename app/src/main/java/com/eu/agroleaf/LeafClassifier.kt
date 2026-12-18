package com.eu.agroleaf

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.graphics.Bitmap
import java.nio.FloatBuffer
import kotlin.math.exp

// The three kinds of answer the app can show
enum class ResultType { DISEASE, NOT_SURE, NOT_RICE }

// The final answer: what kind, which class id (e.g. "blast") and how sure (0.0 - 1.0)
data class Prediction(val type: ResultType, val classId: String, val confidence: Float)

// Runs our AI model (an ONNX file) on the phone.
// All settings (file name, size, mean/std, classes, thresholds) come from ModelConfig.kt.
class LeafClassifier(context: Context) {

    private val env = OrtEnvironment.getEnvironment()   // ONNX Runtime engine
    private val session: OrtSession                    // our loaded model

    // Load the model file from the assets folder once, when the classifier is created
    init {
        val modelBytes = context.assets.open(ModelConfig.MODEL_FILE).use { it.readBytes() }
        session = env.createSession(modelBytes)
    }

    // Turn a photo into the numbers the model expects: [1, 3, 224, 224] (NCHW)
    private fun bitmapToInput(bitmap: Bitmap): FloatArray {
        val size = ModelConfig.INPUT_SIZE
        val area = size * size
        val resized = resizeSmoothly(bitmap, size)
        val pixels = IntArray(area)
        resized.getPixels(pixels, 0, size, 0, 0, size, size)

        val input = FloatArray(3 * area)
        for (i in 0 until area) {
            val p = pixels[i]
            val r = ((p shr 16) and 0xFF) / 255f   // red   = bits 16-23
            val g = ((p shr 8) and 0xFF) / 255f    // green = bits 8-15
            val b = (p and 0xFF) / 255f            // blue  = bits 0-7
            // NCHW: all red values first, then all green, then all blue
            input[i] = (r - ModelConfig.MEAN[0]) / ModelConfig.STD[0]
            input[area + i] = (g - ModelConfig.MEAN[1]) / ModelConfig.STD[1]
            input[2 * area + i] = (b - ModelConfig.MEAN[2]) / ModelConfig.STD[2]
        }
        return input
    }

    // Shrink a big photo to size x size. We first halve it step by step,
    // because one big jump loses detail and gives the model slightly different numbers.
    private fun resizeSmoothly(bitmap: Bitmap, size: Int): Bitmap {
        var small = bitmap
        while (small.width >= size * 2 && small.height >= size * 2) {
            small = Bitmap.createScaledBitmap(small, small.width / 2, small.height / 2, true)
        }
        return Bitmap.createScaledBitmap(small, size, size, true)
    }

    // Run the model and return one probability per class (same order as ModelConfig.CLASSES)
    @Suppress("UNCHECKED_CAST")
    fun getProbabilities(bitmap: Bitmap): FloatArray {
        val size = ModelConfig.INPUT_SIZE.toLong()
        val input = bitmapToInput(bitmap)
        val tensor = OnnxTensor.createTensor(env, FloatBuffer.wrap(input), longArrayOf(1, 3, size, size))
        val result = session.run(mapOf(ModelConfig.INPUT_NAME to tensor))
        val output = result.get(0).value as Array<FloatArray>   // first output = "logits", shape [1, 7]
        val scores = output[0]
        result.close()
        tensor.close()
        return softmax(scores)
    }

    // Softmax: turns scores into probabilities that add up to 1
    private fun softmax(scores: FloatArray): FloatArray {
        val max = scores.maxOrNull() ?: 0f
        val exps = FloatArray(scores.size)
        var sum = 0f
        for (i in scores.indices) {
            exps[i] = exp(scores[i] - max)   // subtract max so exp() never overflows
            sum += exps[i]
        }
        for (i in exps.indices) exps[i] = exps[i] / sum
        return exps
    }

    // Our decision rule: NOT_RICE, NOT_SURE or DISEASE (see docs/AI_MODEL.md, section 4)
    fun predict(bitmap: Bitmap): Prediction {
        return decide(getProbabilities(bitmap))
    }

    // Free the model's memory when the screen is finished with it
    fun close() {
        session.close()
    }
}

// The decision rule on its own (no photo, no model), so it can be checked with
// unit tests on the laptop (app/src/test/.../DecisionRuleTest.kt).
// probs = one probability per class, in the same order as ModelConfig.CLASSES.
fun decide(probs: FloatArray): Prediction {
    val notRice = ModelConfig.NOT_RICE_INDEX

    // Rule 1: very likely not a rice leaf
    if (notRice >= 0 && probs[notRice] >= ModelConfig.NOT_RICE_THRESHOLD) {
        return Prediction(ResultType.NOT_RICE, "not_rice", probs[notRice])
    }

    // Find the best rice class (skip not_rice)
    var best = -1
    for (i in probs.indices) {
        if (i == notRice) continue
        if (best == -1 || probs[i] > probs[best]) best = i
    }
    val classId = ModelConfig.CLASSES[best]

    // Rule 2: the model is not sure enough
    if (probs[best] < ModelConfig.NOT_SURE_THRESHOLD) {
        return Prediction(ResultType.NOT_SURE, classId, probs[best])
    }
    // Rule 3: show the disease (or "healthy")
    return Prediction(ResultType.DISEASE, classId, probs[best])
}
