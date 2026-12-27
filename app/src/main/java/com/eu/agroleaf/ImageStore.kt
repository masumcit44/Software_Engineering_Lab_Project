package com.eu.agroleaf

import android.content.Context
import java.io.File

// Keeps the photos of saved scans in files/scans/ until the scan is deleted (feature F10).
// New camera and gallery photos are handled by ImageUtils.
object ImageStore {

    // Copy the checked photo into files/scans/ so the history keeps it
    fun keepForHistory(context: Context, photoPath: String): File {
        val dir = File(context.filesDir, "scans").apply { mkdirs() }
        val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
        File(photoPath).copyTo(file, overwrite = true)
        return file
    }
}
