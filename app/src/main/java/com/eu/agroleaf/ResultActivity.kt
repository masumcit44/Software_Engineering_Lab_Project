package com.eu.agroleaf

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

// Result screen (features F3-F10): runs ScanService on the photo, then shows
// the disease name, confidence %, symptoms and prevention in Bangla, or the
// "Not Sure" / "Not Rice" / bad-photo message. Clear results are saved to history.
class ResultActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_IMAGE_PATH = "image_path"   // Home sends the photo path with this key
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        findViewById<Button>(R.id.btnScanAgain).setOnClickListener { finish() }

        val path = intent.getStringExtra(EXTRA_IMAGE_PATH)
        if (path == null) {
            Toast.makeText(this, getString(R.string.msg_no_photo), Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        // Save only the first time (not again when the screen is rotated / recreated)
        runScan(path, save = savedInstanceState == null)
    }

    // The model takes a moment: run it on a background thread, then show the answer
    private fun runScan(path: String, save: Boolean) {
        Thread {
            val outcome = try {
                ScanService(this).scan(path, save)
            } catch (e: Exception) {
                null
            }
            runOnUiThread {
                if (!isFinishing && !isDestroyed) show(outcome)
            }
        }.start()
    }

    private fun show(outcome: ScanService.Outcome?) {
        findViewById<View>(R.id.progress).visibility = View.GONE
        outcome?.bitmap?.let { findViewById<ImageView>(R.id.imgLeaf).setImageBitmap(it) }

        when {
            outcome == null -> showMessage(getString(R.string.msg_model_error))
            !outcome.photoOk -> showMessage(getString(R.string.msg_bad_photo))
            else -> when (outcome.prediction!!.type) {
                ResultType.NOT_RICE -> showMessage(getString(R.string.msg_not_rice))
                ResultType.NOT_SURE -> showMessage(getString(R.string.msg_not_sure))
                ResultType.DISEASE -> showDisease(outcome)
            }
        }
    }

    // F6: "Not Sure" / "Not Rice": a warning message only, nothing is saved
    private fun showMessage(text: String) {
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        tvStatus.text = text
        tvStatus.setTextColor(ContextCompat.getColor(this, R.color.agro_warning))
        val tvSaved = findViewById<TextView>(R.id.tvSaved)
        tvSaved.text = getString(R.string.msg_not_saved)
        tvSaved.visibility = View.VISIBLE
    }

    // F4, F5, F7, F8, F9, F10
    private fun showDisease(outcome: ScanService.Outcome) {
        val prediction = outcome.prediction!!
        val disease = outcome.disease
        findViewById<TextView>(R.id.tvStatus).visibility = View.GONE

        val tvName = findViewById<TextView>(R.id.tvDiseaseName)
        tvName.text = if (disease != null) "${disease.nameBn}\n(${disease.nameEn})" else prediction.classId
        tvName.visibility = View.VISIBLE

        val tvConfidence = findViewById<TextView>(R.id.tvConfidence)
        tvConfidence.text = getString(R.string.label_confidence) + ": " + ResultText.percent(prediction.confidence) + "%"
        tvConfidence.visibility = View.VISIBLE

        if (disease != null) {
            val tvAbout = findViewById<TextView>(R.id.tvAbout)
            tvAbout.text = disease.aboutBn
            tvAbout.visibility = View.VISIBLE
            findViewById<TextView>(R.id.tvSymptoms).text = ResultText.bulletList(disease.symptoms.map { it.bn })
            findViewById<TextView>(R.id.tvPrevention).text = ResultText.bulletList(disease.prevention.map { it.bn })
            findViewById<TextView>(R.id.tvExpert).text =
                if (disease.callExpertBn.isNotBlank()) disease.callExpertBn else getString(R.string.label_call_expert)
            findViewById<View>(R.id.groupDetails).visibility = View.VISIBLE
        }

        if (outcome.savedScanId != null) {
            val tvSaved = findViewById<TextView>(R.id.tvSaved)
            tvSaved.text = getString(R.string.msg_saved)
            tvSaved.visibility = View.VISIBLE
        }
    }
}
