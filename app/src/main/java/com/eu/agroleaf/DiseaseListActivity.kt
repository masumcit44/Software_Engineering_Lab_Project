package com.eu.agroleaf

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.eu.agroleaf.data.Disease
import com.eu.agroleaf.data.DiseaseRepository

// Disease List screen (feature F12): one card per rice-leaf disease. Tap a card -> Disease Detail.
// The diseases come from Masum's DiseaseRepository (SQLite, filled from diseases.json), which
// already leaves out the "not_rice" and "not_sure" result messages.
class DiseaseListActivity : AppCompatActivity() {

    // Called when the screen opens: make one card for each disease
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_disease_list)

        val all = try {
            DiseaseCards.visible(DiseaseRepository(this).getAll())
        } catch (e: Exception) {
            emptyList()   // the database could not be read: show a message, do not crash
        }
        if (all.isEmpty()) {
            findViewById<TextView>(R.id.tvEmpty).visibility = View.VISIBLE
            Toast.makeText(this, getString(R.string.msg_no_info), Toast.LENGTH_LONG).show()
        }

        val container = findViewById<LinearLayout>(R.id.listContainer)
        for (disease in all) addCard(container, disease)
    }

    // Build one card from Nazim's item_disease.xml, fill both names, and open the detail on tap
    private fun addCard(container: LinearLayout, disease: Disease) {
        val card = layoutInflater.inflate(R.layout.item_disease, container, false)
        card.findViewById<TextView>(R.id.tvNameBn).text = disease.nameBn
        card.findViewById<TextView>(R.id.tvNameEn).text = disease.nameEn

        card.setOnClickListener {
            val intent = Intent(this, DiseaseDetailActivity::class.java)
            intent.putExtra(DiseaseDetailActivity.EXTRA_DISEASE_ID, disease.id)
            startActivity(intent)
        }
        container.addView(card)
    }
}
