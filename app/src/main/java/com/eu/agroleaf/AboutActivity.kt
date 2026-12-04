package com.eu.agroleaf

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

// About screen: only shows text from strings.xml (no buttons; the phone's Back key returns Home)
class AboutActivity : AppCompatActivity() {

    // Called when the screen opens: show the layout activity_about.xml
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)
    }
}
