package com.eu.agroleaf

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.eu.agroleaf.data.ScanRepository
import com.eu.agroleaf.data.ScanResult

// One saved scan (F11): photo, disease name, confidence, date and time.
class HistoryDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_SCAN_ID = "scan_id"   // the history list sends the scan id with this key
    }

    // Runs when the screen opens: find the scan by its id and show it
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history_detail)

        val scan = ScanRepository(this).getById(intent.getLongExtra(EXTRA_SCAN_ID, -1))
        if (scan == null) {
            Toast.makeText(this, getString(R.string.msg_no_info), Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        showScan(scan)
        findViewById<Button>(R.id.btnOpenDisease).setOnClickListener { openDisease(scan.diseaseId) }
        findViewById<Button>(R.id.btnDelete).setOnClickListener { askDelete(scan.scanId) }
    }

    // Put the saved values on the screen
    private fun showScan(scan: ScanResult) {
        findViewById<ImageView>(R.id.imgLeaf).setImageBitmap(PhotoLoader.load(scan.imagePath))
        findViewById<TextView>(R.id.tvDiseaseName).text = "${scan.diseaseNameBn}\n(${scan.diseaseNameEn})"
        findViewById<TextView>(R.id.tvConfidence).text =
            getString(R.string.label_confidence) + ": " + ResultText.percent(scan.confidence) + "%"
        findViewById<TextView>(R.id.tvDateTime).text =
            getString(R.string.label_date) + ": " + scan.scanDate + "  " + scan.scanTime
    }

    // Open the disease information screen for this disease
    private fun openDisease(diseaseId: String) {
        val intent = Intent(this, DiseaseDetailActivity::class.java)
        intent.putExtra(DiseaseDetailActivity.EXTRA_DISEASE_ID, diseaseId)
        startActivity(intent)
    }

    // Ask first, then delete this scan and its photo, and go back to the list
    private fun askDelete(scanId: Long) {
        AlertDialog.Builder(this)
            .setMessage(R.string.msg_confirm_delete)
            .setPositiveButton(R.string.yes) { _, _ ->
                ScanRepository(this).delete(scanId)
                Toast.makeText(this, getString(R.string.msg_deleted), Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }
}
