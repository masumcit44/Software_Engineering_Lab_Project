package com.eu.agroleaf

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

// DAY 3 VERSION: shows the photo, runs the model, and shows
// the class + confidence, or the "Not Sure" / "Not Rice" message.
class ResultActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_IMAGE_PATH = "image_path"   // Home sends the photo path with this key
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        // 1. Get the photo that Home saved
        val path = intent.getStringExtra(EXTRA_IMAGE_PATH)
        // Day 3: read the photo file directly. (Day 4 switches to Tanjil's ImageUtils.loadBitmap,
        // which also shrinks huge photos and turns sideways photos the right way up.)
        val bitmap = if (path != null) BitmapFactory.decodeFile(path) else null
        if (bitmap == null) {
            Toast.makeText(this, getString(R.string.msg_no_photo), Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        findViewById<ImageView>(R.id.imgLeaf).setImageBitmap(bitmap)

        // 2. "Scan again" goes back to Home
        findViewById<Button>(R.id.btnScanAgain).setOnClickListener { finish() }

        // 3. Run the model
        runModel(bitmap)
    }

    // Run the model on a background thread, then show the answer on the screen
    private fun runModel(bitmap: Bitmap) {
        Thread {
            val classifier = LeafClassifier(this)
            val prediction = classifier.predict(bitmap)
            classifier.close()
            runOnUiThread {
                if (!isFinishing) showPrediction(prediction)
            }
        }.start()
    }

    // Choose what to show for each kind of answer
    private fun showPrediction(prediction: Prediction) {
        when (prediction.type) {
            ResultType.NOT_RICE -> showMessage(getString(R.string.msg_not_rice))
            ResultType.NOT_SURE -> showMessage(getString(R.string.msg_not_sure))
            ResultType.DISEASE -> showDisease(prediction)
        }
    }

    // "Not Sure" or "Not Rice": an orange message only, nothing is shown as a result
    private fun showMessage(text: String) {
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        tvStatus.text = text
        tvStatus.setTextColor(ContextCompat.getColor(this, R.color.agro_warning))
    }

    // A disease (or healthy): show its id and the confidence %
    private fun showDisease(prediction: Prediction) {
        findViewById<TextView>(R.id.tvStatus).visibility = View.GONE

        val tvName = findViewById<TextView>(R.id.tvDiseaseName)
        tvName.text = prediction.classId          // Day 4: Bangla name from DiseaseInfo
        tvName.visibility = View.VISIBLE

        val percent = (prediction.confidence * 100).roundToInt()   // 0.873 -> 87
        val tvConfidence = findViewById<TextView>(R.id.tvConfidence)
        tvConfidence.text = getString(R.string.label_confidence) + ": " + percent + "%"
        tvConfidence.visibility = View.VISIBLE
    }
}
