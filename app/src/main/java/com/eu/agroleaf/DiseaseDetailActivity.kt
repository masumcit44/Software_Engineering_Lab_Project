package com.eu.agroleaf

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// Disease Detail screen (feature F12): shows one disease's name, summary,
// symptoms, prevention and when to call an expert, all in Bangla.
class DiseaseDetailActivity : AppCompatActivity() {

    companion object {
        // Tanjil's Disease List sends the disease id (e.g. "blast") with this key
        const val EXTRA_DISEASE_ID = "disease_id"
    }

    // Called when the screen opens
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_disease_detail)

        // 1. Which disease? Read the id the list sent us
        val id = intent.getStringExtra(EXTRA_DISEASE_ID)

        // 2. Get that disease's text from diseases.json (Tanjil's DiseaseInfo)
        val disease = if (id != null) DiseaseInfo.getById(this, id) else null
        if (disease == null) {
            Toast.makeText(this, getString(R.string.msg_no_info), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 3. Put the text into the TextViews
        findViewById<TextView>(R.id.tvNameBn).text = disease.nameBn
        findViewById<TextView>(R.id.tvNameEn).text = disease.nameEn
        findViewById<TextView>(R.id.tvSummary).text = disease.summaryBn
        findViewById<TextView>(R.id.tvSymptoms).text = bulletList(disease.symptomsBn)
        findViewById<TextView>(R.id.tvPrevention).text = bulletList(disease.preventionBn)
        findViewById<TextView>(R.id.tvExpert).text = disease.expertBn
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
