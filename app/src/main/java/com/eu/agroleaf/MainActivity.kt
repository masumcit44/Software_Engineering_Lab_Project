package com.eu.agroleaf

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle

// Home screen: take photo, upload photo, history (Masum's F11), disease info, about.
class MainActivity : AppCompatActivity() {

    // A gallery photo that finished copying while Home was in the background
    private var pendingPhoto: String? = null

    // Camera: the camera app saves a full photo into our file, then says true (saved) or false
    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) openIfPhoto(ImageUtils.cameraPhotoPath(this)) else showNoPhoto()
    }

    // Gallery: gives us the chosen photo's address (Uri), or null if the user went back
    private val pickPhoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) {
            showNoPhoto()
        } else {
            // Copying a big or cloud photo can be slow: do it off the screen thread
            Thread {
                val path = ImageUtils.copyFromUri(
                    applicationContext, uri, "gallery_${System.currentTimeMillis()}.jpg")
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    when {
                        path == null -> showNoPhoto(R.string.msg_bad_photo)
                        // Home is in the background (user pressed Home): open it when they come back
                        !lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) -> pendingPhoto = path
                        else -> openIfPhoto(path)
                    }
                }
            }.start()
        }
    }

    // Called when the screen opens: show the layout and connect the buttons
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnTakePhoto).setOnClickListener { startCamera() }
        findViewById<Button>(R.id.btnUploadPhoto).setOnClickListener { startGallery() }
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
        pendingPhoto = null   // a newer choice replaces an older, unfinished one
        val file = ImageUtils.cameraFile(this)
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        try {
            takePhoto.launch(uri)
        } catch (e: ActivityNotFoundException) {
            showNoPhoto(R.string.msg_no_camera)   // this phone has no camera app
        }
    }

    override fun onResume() {
        super.onResume()
        val path = pendingPhoto ?: return
        pendingPhoto = null
        openIfPhoto(path)
    }

    // Open the gallery picker (some phones have none: show a message instead of crashing)
    private fun startGallery() {
        pendingPhoto = null
        try {
            pickPhoto.launch("image/*")
        } catch (e: ActivityNotFoundException) {
            showNoPhoto()
        }
    }

    // Open the Result screen only if the file really is a readable photo
    private fun openIfPhoto(path: String) {
        if (!ImageUtils.isReadablePhoto(path)) {
            showNoPhoto(R.string.msg_bad_photo)
            return
        }
        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra(ResultActivity.EXTRA_IMAGE_PATH, path)
        startActivity(intent)
    }

    // Message when no photo came back (cancelled, no camera, or not a photo)
    private fun showNoPhoto(message: Int = R.string.msg_no_photo) {
        Toast.makeText(this, getString(message), Toast.LENGTH_SHORT).show()
    }
}
