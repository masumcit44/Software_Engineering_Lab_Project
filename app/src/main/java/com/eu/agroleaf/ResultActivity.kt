package com.eu.agroleaf

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

// PLACEHOLDER screen (created by Tanjil on Day 1). Owner: Masum, who replaces this file later.
class ResultActivity : AppCompatActivity() {

    companion object {
        // Home sends the photo file path with this key (Masum keeps the same name)
        const val EXTRA_IMAGE_PATH = "image_path"
    }

    // Called when the screen opens: show its layout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)
    }
}
