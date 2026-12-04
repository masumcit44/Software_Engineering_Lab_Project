package com.eu.agroleaf

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

// TEMPORARY Home screen for commit 1. Tanjil replaces it with the real Home screen in commit 2.
class MainActivity : AppCompatActivity() {

    // Runs when the screen opens: just load the layout.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }
}
