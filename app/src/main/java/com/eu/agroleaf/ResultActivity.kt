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
import org.json.JSONArray
import kotlin.math.roundToInt

// Result screen (features F3-F9): shows the photo, runs the model, then shows
// the disease name, confidence %, symptoms and prevention in Bangla,
// or the "Not Sure" / "Not Rice" message.
class ResultActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_IMAGE_PATH = "image_path"   // Home sends the photo path with this key
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        // 1. Get the photo that Home saved
        val path = intent.getStringExtra(EXTRA_IMAGE_PATH)
        // Read the photo file directly (can switch to ImageUtils.loadBitmap later,
        // which also shrinks huge photos and turns sideways photos the right way up).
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

    // A disease (or healthy): name, confidence %, symptoms, prevention
    private fun showDisease(prediction: Prediction) {
        findViewById<TextView>(R.id.tvStatus).visibility = View.GONE
        val disease = loadDisease(prediction.classId)   // text from diseases.json

        // F4 + F9: Bangla name, English name in brackets
        val tvName = findViewById<TextView>(R.id.tvDiseaseName)
        tvName.text = if (disease != null) "${disease.nameBn}\n(${disease.nameEn})" else prediction.classId
        tvName.visibility = View.VISIBLE

        // F5: confidence as a whole percent, e.g. 0.873 -> 87%
        val percent = (prediction.confidence * 100).roundToInt()
        val tvConfidence = findViewById<TextView>(R.id.tvConfidence)
        tvConfidence.text = getString(R.string.label_confidence) + ": " + percent + "%"
        tvConfidence.visibility = View.VISIBLE

        // F7 + F8: symptoms and prevention as bullet lists
        if (disease != null) {
            findViewById<TextView>(R.id.tvSymptoms).text = bulletList(disease.symptomsBn)
            findViewById<TextView>(R.id.tvPrevention).text = bulletList(disease.preventionBn)
            findViewById<View>(R.id.groupDetails).visibility = View.VISIBLE
        }
    }

    // The text the result screen needs for one disease
    private class DiseaseText(
        val nameBn: String,
        val nameEn: String,
        val symptomsBn: List<String>,
        val preventionBn: List<String>
    )

    // Find one disease in assets/diseases.json by its id (e.g. "blast").
    // Returns null if the file or the id is missing, so the screen still shows the id.
    private fun loadDisease(id: String): DiseaseText? {
        return try {
            val json = assets.open("diseases.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val all = JSONArray(json)
            for (i in 0 until all.length()) {
                val item = all.getJSONObject(i)
                if (item.getString("id") != id) continue
                val name = item.getJSONObject("name")
                return DiseaseText(
                    nameBn = name.getString("bn"),
                    nameEn = name.getString("en"),
                    symptomsBn = banglaList(item.optJSONArray("symptoms")),
                    preventionBn = banglaList(item.optJSONArray("prevention"))
                )
            }
            null
        } catch (e: Exception) {
            null
        }
    }

    // [{"bn": "...", "en": "..."}, ...] -> only the Bangla lines
    private fun banglaList(array: JSONArray?): List<String> {
        val lines = mutableListOf<String>()
        if (array == null) return lines
        for (i in 0 until array.length()) {
            lines.add(array.getJSONObject(i).getString("bn"))
        }
        return lines
    }

    // Turn a list into lines that start with "• "
    private fun bulletList(items: List<String>): String {
        val text = StringBuilder()
        for (item in items) {
            text.append("• ").append(item).append("\n")
        }
        return text.toString().trim()
    }
}
