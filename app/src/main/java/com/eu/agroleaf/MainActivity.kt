package com.eu.agroleaf

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider

// Home screen: take photo, upload photo, history (Masum's F11), disease info, about.
class MainActivity : AppCompatActivity() {

    // Camera: the camera app saves a full photo into our file, then says true (saved) or false
    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) openIfPhoto(ImageUtils.cameraPhotoPath(this)) else showNoPhoto()
    }

    // Gallery: gives us the chosen photo's address (Uri), or null if the user went back
    private val pickPhoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val path = if (uri != null) ImageUtils.copyFromUri(this, uri, "gallery.jpg") else null
        if (path != null) openIfPhoto(path) else showNoPhoto()
    }

    // Called when the screen opens: show the layout and connect the buttons
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnTakePhoto).setOnClickListener { startCamera() }
        findViewById<Button>(R.id.btnUploadPhoto).setOnClickListener { pickPhoto.launch("image/*") }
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

    // Open the camera app. FileProvider makes a safe address (Uri) for our photo file.
    private fun startCamera() {
        val file = ImageUtils.cameraFile(this)
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        try {
            takePhoto.launch(uri)
        } catch (e: ActivityNotFoundException) {
            showNoPhoto()   // this phone has no camera app
        }
    }

    // Open the Result screen only if the file really is a readable photo
    private fun openIfPhoto(path: String) {
        if (!ImageUtils.isReadablePhoto(path)) {
            showNoPhoto()
            return
        }
        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra(ResultActivity.EXTRA_IMAGE_PATH, path)
        startActivity(intent)
    }

    // Message when no photo came back (cancelled, no camera, or not a photo)
    private fun showNoPhoto() {
        Toast.makeText(this, getString(R.string.msg_no_photo), Toast.LENGTH_SHORT).show()
    }
}
