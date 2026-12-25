package com.eu.agroleaf

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

// TEMPORARY Home screen for commit 1. Tanjil replaces it with the real Home screen in commit 2.
class MainActivity : AppCompatActivity() {

    // Runs when the screen opens: load the layout and set up the history button.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // F11: open the Scan History screen
        findViewById<Button>(R.id.btnHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }
}
