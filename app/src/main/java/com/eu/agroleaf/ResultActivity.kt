package com.eu.agroleaf

import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.eu.agroleaf.data.DiseaseRepository
import com.eu.agroleaf.data.ScanRepository

// Result screen (features F3-F10): shows the photo, runs the model, then shows
// the disease name, confidence %, symptoms and prevention in Bangla,
// or the "Not Sure" / "Not Rice" message. Clear results are saved to the scan history.
class ResultActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_IMAGE_PATH = "image_path"   // Home sends the photo path with this key
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        // 1. Get the photo that Home saved
        val path = intent.getStringExtra(EXTRA_IMAGE_PATH)
        // PhotoLoader reads it smaller (no memory crash) and the right way up (better answers)
        val bitmap = if (path != null) PhotoLoader.load(path) else null
        if (bitmap == null) {
            Toast.makeText(this, getString(R.string.msg_no_photo), Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        findViewById<ImageView>(R.id.imgLeaf).setImageBitmap(bitmap)

        // 2. "Scan again" goes back to Home
        findViewById<Button>(R.id.btnScanAgain).setOnClickListener { finish() }

        // 3. Run the model. Save the result only the first time (not again when the
        //    phone recreates this screen, e.g. after a rotation)
        runModel(bitmap, path!!, save = savedInstanceState == null)
    }

    // Run the model on a background thread, then show the answer on the screen
    private fun runModel(bitmap: Bitmap, photoPath: String, save: Boolean) {
        Thread {
            val classifier = LeafClassifier(this)
            val prediction = classifier.predict(bitmap)
            classifier.close()
            val saved = save && saveResult(prediction, photoPath)
            runOnUiThread {
                if (!isFinishing) showPrediction(prediction, saved)
            }
        }.start()
    }

    // F10: save a clear result (photo + disease + confidence + date/time) to the database.
    // "Not Sure" and "Not Rice" are never saved (ResultText.shouldSave). Runs on the background thread.
    private fun saveResult(prediction: Prediction, photoPath: String): Boolean {
        if (!ResultText.shouldSave(prediction)) return false
        if (DiseaseRepository(this).getById(prediction.classId) == null) return false
        return try {
            val kept = ImageStore.keepForHistory(this, photoPath)
            ScanRepository(this).save(prediction.classId, kept.absolutePath, prediction.confidence)
            true
        } catch (e: Exception) {
            false   // saving failed: still show the result, just not saved
        }
    }

    // Choose what to show for each kind of answer
    private fun showPrediction(prediction: Prediction, saved: Boolean) {
        when (prediction.type) {
            ResultType.NOT_RICE -> showMessage(getString(R.string.msg_not_rice))
            ResultType.NOT_SURE -> showMessage(getString(R.string.msg_not_sure))
            ResultType.DISEASE -> showDisease(prediction, saved)
        }
    }

    // "Not Sure" or "Not Rice": an orange message only, nothing is shown as a result
    private fun showMessage(text: String) {
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        tvStatus.text = text
        tvStatus.setTextColor(ContextCompat.getColor(this, R.color.agro_warning))
    }

    // A disease (or healthy): name, confidence %, symptoms, prevention
    private fun showDisease(prediction: Prediction, saved: Boolean) {
        findViewById<TextView>(R.id.tvStatus).visibility = View.GONE
        val disease = DiseaseRepository(this).getById(prediction.classId)   // from the SQLite database

        // F4 + F9: Bangla name, English name in brackets
        val tvName = findViewById<TextView>(R.id.tvDiseaseName)
        tvName.text = if (disease != null) "${disease.nameBn}\n(${disease.nameEn})" else prediction.classId
        tvName.visibility = View.VISIBLE

        // F5: confidence as a whole percent, e.g. 0.873 -> 87%
        val percent = ResultText.percent(prediction.confidence)
        val tvConfidence = findViewById<TextView>(R.id.tvConfidence)
        tvConfidence.text = getString(R.string.label_confidence) + ": " + percent + "%"
        tvConfidence.visibility = View.VISIBLE

        // F7 + F8: symptoms and prevention as bullet lists
        if (disease != null) {
            findViewById<TextView>(R.id.tvSymptoms).text = ResultText.bulletList(disease.symptoms.map { it.bn })
            findViewById<TextView>(R.id.tvPrevention).text = ResultText.bulletList(disease.prevention.map { it.bn })
            findViewById<View>(R.id.groupDetails).visibility = View.VISIBLE
        }

        // F10: tell the user the result went into the scan history
        if (saved) {
            val tvSaved = findViewById<TextView>(R.id.tvSaved)
            tvSaved.text = getString(R.string.msg_saved)
            tvSaved.visibility = View.VISIBLE
        }
    }
}
