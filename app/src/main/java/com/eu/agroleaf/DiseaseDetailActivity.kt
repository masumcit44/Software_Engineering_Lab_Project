package com.eu.agroleaf

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

// PLACEHOLDER screen (created by Tanjil on Day 1). Owner: Nazim, who replaces this file later.
class DiseaseDetailActivity : AppCompatActivity() {

    companion object {
        // The Disease List sends the disease id (e.g. "blast") with this key (Nazim keeps the same name)
        const val EXTRA_DISEASE_ID = "disease_id"
    }

    // Called when the screen opens: show its layout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_disease_detail)
    }
}
