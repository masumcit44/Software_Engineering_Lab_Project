package com.eu.agroleaf

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.eu.agroleaf.data.ScanRepository
import com.eu.agroleaf.data.ScanResult

// Scan History screen (F11): every saved scan, newest first.
// No scans -> "No scans yet". Tap a row -> HistoryDetailActivity.
class HistoryActivity : AppCompatActivity() {

    // Runs when the screen opens: load the layout and set up the "delete all" button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)
        findViewById<Button>(R.id.btnClearHistory).setOnClickListener { askDeleteAll() }
    }

    // Runs every time the screen is shown, so a scan deleted in the detail screen disappears here
    override fun onResume() {
        super.onResume()
        loadScans()
    }

    // Read the scans and their small photos on a background thread, then show them
    private fun loadScans() {
        Thread {
            val scans = ScanRepository(this).getAll()   // newest first
            val photos = scans.map { PhotoLoader.load(it.imagePath, PhotoLoader.THUMB_SIDE) }
            runOnUiThread {
                if (!isFinishing) showScans(scans, photos)
            }
        }.start()
    }

    // Fill the list, or show the "no scans yet" text
    private fun showScans(scans: List<ScanResult>, photos: List<Bitmap?>) {
        val empty = scans.isEmpty()
        findViewById<TextView>(R.id.tvEmpty).visibility = if (empty) View.VISIBLE else View.GONE
        findViewById<Button>(R.id.btnClearHistory).visibility = if (empty) View.GONE else View.VISIBLE

        val list = findViewById<LinearLayout>(R.id.listHistory)
        list.removeAllViews()   // remove the old rows first, or they would show twice
        for (i in scans.indices) {
            list.addView(makeRow(list, scans[i], photos[i]))
        }
    }

    // Make one row (item_scan.xml) for one saved scan
    private fun makeRow(list: LinearLayout, scan: ScanResult, photo: Bitmap?): View {
        val row = layoutInflater.inflate(R.layout.item_scan, list, false)
        row.findViewById<ImageView>(R.id.imgThumb).setImageBitmap(photo)
        row.findViewById<TextView>(R.id.tvName).text = scan.diseaseNameBn
        row.findViewById<TextView>(R.id.tvConfidence).text =
            getString(R.string.label_confidence) + ": " + ResultText.percent(scan.confidence) + "%"
        row.findViewById<TextView>(R.id.tvDate).text = scan.scanDate + "  " + scan.scanTime
        row.setOnClickListener { openDetail(scan.scanId) }
        return row
    }

    // Open the detail screen of one scan
    private fun openDetail(scanId: Long) {
        val intent = Intent(this, HistoryDetailActivity::class.java)
        intent.putExtra(HistoryDetailActivity.EXTRA_SCAN_ID, scanId)
        startActivity(intent)
    }

    // Ask first, then delete every scan and its photo
    private fun askDeleteAll() {
        AlertDialog.Builder(this)
            .setMessage(R.string.msg_confirm_clear)
            .setPositiveButton(R.string.yes) { _, _ ->
                ScanRepository(this).deleteAll()
                loadScans()
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }
}
