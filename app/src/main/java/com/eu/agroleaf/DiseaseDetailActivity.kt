package com.eu.agroleaf

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

// Disease Detail screen (DAY 3 VERSION: shows the layout only; Day 4 fills in the text)
class DiseaseDetailActivity : AppCompatActivity() {

    companion object {
        // Tanjil's Disease List sends the disease id (e.g. "blast") with this key
        const val EXTRA_DISEASE_ID = "disease_id"
    }

    // Called when the screen opens: show the layout activity_disease_detail.xml
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_disease_detail)
    }
}
