package com.eu.agroleaf

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.io.File

// Home screen: F1 take a photo, F2 upload a photo, F11 history, F12 disease information.
// After a photo is ready it opens ResultActivity with the photo's file path.
class MainActivity : AppCompatActivity() {

    private var cameraFile: File? = null

    // F1: the phone's camera app writes the photo into cameraFile
    private val takePicture = registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val file = cameraFile
        if (ok && file != null && file.length() > 0) openResult(file.absolutePath)
        else Toast.makeText(this, getString(R.string.msg_no_photo), Toast.LENGTH_SHORT).show()
    }

    // F2: the gallery gives a content:// address; copy it into a file first
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult      // user pressed Back
        val file = ImageStore.copyFromGallery(this, uri)
        if (file != null) openResult(file.absolutePath)
        else Toast.makeText(this, getString(R.string.msg_bad_photo), Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        cameraFile = savedInstanceState?.getString(KEY_CAMERA_FILE)?.let { File(it) }
        if (savedInstanceState == null) ImageStore.clearTemporary(this)

        findViewById<Button>(R.id.btnTakePhoto).setOnClickListener { openCamera() }
        findViewById<Button>(R.id.btnUploadPhoto).setOnClickListener { pickImage.launch("image/*") }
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

    // Keep the camera file name if the phone recreates this screen while the camera is open
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        cameraFile?.let { outState.putString(KEY_CAMERA_FILE, it.absolutePath) }
    }

    private fun openCamera() {
        try {
            val (file, uri) = ImageStore.newCameraFile(this)
            cameraFile = file
            takePicture.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.msg_no_camera), Toast.LENGTH_SHORT).show()
        }
    }

    private fun openResult(path: String) {
        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra(ResultActivity.EXTRA_IMAGE_PATH, path)
        startActivity(intent)
    }

    companion object {
        private const val KEY_CAMERA_FILE = "camera_file"
    }
}
