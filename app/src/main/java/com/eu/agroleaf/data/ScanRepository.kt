package com.eu.agroleaf.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Saves and reads scan results (features F10 Save Previous Results, F11 View Scan History).
class ScanRepository(context: Context) {

    private val db = AgroDatabase.get(context)

    // Save one result; returns the new scan_id. The photo must already be in its final place.
    fun save(diseaseId: String, imagePath: String, confidence: Float, now: Date = Date()): Long {
        return db.writableDatabase.insertOrThrow("scan_result", null, ContentValues().apply {
            put("disease_id", diseaseId)
            put("image_path", imagePath)
            put("confidence_score", confidence.toDouble())
            put("scan_date", formatDate(now))
            put("scan_time", formatTime(now))
        })
    }

    // All saved scans, newest first
    fun getAll(): List<ScanResult> {
        val list = mutableListOf<ScanResult>()
        db.readableDatabase.rawQuery("$SELECT ORDER BY s.scan_id DESC", null).use { c ->
            while (c.moveToNext()) list.add(read(c))
        }
        return list
    }

    fun getById(scanId: Long): ScanResult? {
        return db.readableDatabase.rawQuery("$SELECT WHERE s.scan_id = ?", arrayOf(scanId.toString())).use { c ->
            if (c.moveToFirst()) read(c) else null
        }
    }

    fun count(): Int {
        return db.readableDatabase.rawQuery("SELECT COUNT(*) FROM scan_result", null).use { c ->
            c.moveToFirst(); c.getInt(0)
        }
    }

    // Delete one scan and its saved photo
    fun delete(scanId: Long): Boolean {
        val scan = getById(scanId) ?: return false
        File(scan.imagePath).delete()
        return db.writableDatabase.delete("scan_result", "scan_id = ?", arrayOf(scanId.toString())) > 0
    }

    // Delete every scan and every saved photo
    fun deleteAll() {
        for (scan in getAll()) File(scan.imagePath).delete()
        db.writableDatabase.delete("scan_result", null, null)
    }

    private fun read(c: Cursor) = ScanResult(
        scanId = c.getLong(0),
        diseaseId = c.getString(1),
        imagePath = c.getString(2),
        confidence = c.getFloat(3),
        scanDate = c.getString(4),
        scanTime = c.getString(5),
        diseaseNameBn = c.getString(6),
        diseaseNameEn = c.getString(7)
    )

    companion object {
        private const val SELECT = """
            SELECT s.scan_id, s.disease_id, s.image_path, s.confidence_score, s.scan_date, s.scan_time,
                   d.name_bn, d.name_en
            FROM scan_result s JOIN disease d ON d.disease_id = s.disease_id
        """

        fun formatDate(date: Date): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
        fun formatTime(date: Date): String = SimpleDateFormat("HH:mm", Locale.US).format(date)
    }
}
