package com.eu.agroleaf

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.eu.agroleaf.data.DiseaseRepository

// One disease (F7, F8, F9, F12): name, short description, symptoms, causes and prevention in Bangla.
class DiseaseDetailActivity : AppCompatActivity() {

    companion object {
        // The Disease List (and the history detail) send the disease id (e.g. "blast") with this key
        const val EXTRA_DISEASE_ID = "disease_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_disease_detail)

        val id = intent.getStringExtra(EXTRA_DISEASE_ID)
        val disease = if (id != null) DiseaseRepository(this).getById(id) else null
        if (disease == null) {
            Toast.makeText(this, getString(R.string.msg_no_info), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // The database keeps severity as an English word; show it in Bangla
        val severityBn = when (disease.severity) {
            "act" -> "বেশি (দ্রুত ব্যবস্থা নিন)"
            "watch" -> "মাঝারি (নজরে রাখুন)"
            "none" -> "নেই (গাছ সুস্থ)"
            else -> disease.severity
        }

        title = disease.nameBn
        findViewById<TextView>(R.id.tvNameBn).text = disease.nameBn
        findViewById<TextView>(R.id.tvNameEn).text = disease.nameEn
        findViewById<TextView>(R.id.tvSeverity).text = getString(R.string.label_severity) + ": " + severityBn
        findViewById<TextView>(R.id.tvAbout).text = disease.aboutBn
        findViewById<TextView>(R.id.tvSymptoms).text = ResultText.bulletList(disease.symptoms.map { it.bn })
        findViewById<TextView>(R.id.tvCauses).text = ResultText.bulletList(disease.causes.map { it.bn })
        findViewById<TextView>(R.id.tvPrevention).text = ResultText.bulletList(disease.prevention.map { it.bn })
        findViewById<TextView>(R.id.tvExpert).text =
            if (disease.callExpertBn.isNotBlank()) disease.callExpertBn else getString(R.string.label_call_expert)
    }
}
