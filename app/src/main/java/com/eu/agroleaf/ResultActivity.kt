package com.eu.agroleaf

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

// DAY 2 VERSION: a self-test screen for the model.
// It shows the photo and the model's best class, and prints all 7 probabilities in Logcat (tag AGRO).
class ResultActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_IMAGE_PATH = "image_path"   // Tanjil's Home screen sends the photo path with this key
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val bitmap = loadPhoto()
        findViewById<ImageView>(R.id.imgLeaf).setImageBitmap(bitmap)
        runModel(bitmap)
    }

    // Use the photo from Home if there is one; otherwise use the test photo in assets
    private fun loadPhoto(): Bitmap {
        val path = intent.getStringExtra(EXTRA_IMAGE_PATH)
        if (path != null) {
            val photo = BitmapFactory.decodeFile(path)
            if (photo != null) return photo
        }
        return assets.open("model/test_leaf.jpg").use { BitmapFactory.decodeStream(it) }
    }

    // Run the model on a background thread so the screen does not freeze
    private fun runModel(bitmap: Bitmap) {
        Thread {
            val classifier = LeafClassifier(this)
            val probs = classifier.getProbabilities(bitmap)
            classifier.close()
            runOnUiThread { showResult(probs) }
        }.start()
    }

    // Show the best class and log every probability (compare with check_model.py)
    private fun showResult(probs: FloatArray) {
        var best = 0
        for (i in probs.indices) {
            Log.d("AGRO", "${ModelConfig.CLASSES[i]} = ${"%.3f".format(probs[i])}")
            if (probs[i] > probs[best]) best = i
        }
        val text = "${ModelConfig.CLASSES[best]}  ${"%.1f".format(probs[best] * 100)}%"
        findViewById<TextView>(R.id.tvStatus).text = text
    }
}
