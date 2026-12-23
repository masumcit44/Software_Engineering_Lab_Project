package com.eu.agroleaf

import android.content.Context
import java.io.File

// Keeps photos of saved scans (feature F10).
// The database stores only the file path (proposal 4.3); the photo itself lives in the
// app's private folder files/scans/, so it stays even if the original photo is deleted.
object ImageStore {

    // Copy the checked photo into files/scans/ and return the new file
    fun keepForHistory(context: Context, photoPath: String): File {
        val dir = File(context.filesDir, "scans").apply { mkdirs() }
        val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
        File(photoPath).copyTo(file, overwrite = true)
        return file
    }
}
