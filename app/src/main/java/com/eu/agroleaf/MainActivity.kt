package com.eu.agroleaf

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// Home screen: take photo, upload photo, history (Masum's F11), disease info, about.
// Camera and gallery are connected in the next checkpoint.
class MainActivity : AppCompatActivity() {

    // Called when the screen opens: show the layout and connect the buttons
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnTakePhoto).setOnClickListener { showComingSoon() }
        findViewById<Button>(R.id.btnUploadPhoto).setOnClickListener { showComingSoon() }
        // F11: open the Scan History screen
        findViewById<Button>(R.id.btnHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        findViewById<Button>(R.id.btnDiseaseInfo).setOnClickListener {
            startActivity(Intent(this, DiseaseListActivity::class.java))
        }
        findViewById<Button>(R.id.btnAbout).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }

    // Short message for buttons that are not ready yet
    private fun showComingSoon() {
        Toast.makeText(this, getString(R.string.msg_coming_soon), Toast.LENGTH_SHORT).show()
    }
}
