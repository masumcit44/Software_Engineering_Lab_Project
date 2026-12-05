package com.eu.agroleaf

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.graphics.Bitmap
import java.nio.FloatBuffer
import kotlin.math.exp

// Runs our AI model (an ONNX file) on the phone.
// All settings (file name, size, mean/std, classes) come from ModelConfig.kt.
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

    // Free the model's memory when the screen is finished with it
    fun close() {
        session.close()
    }
}
