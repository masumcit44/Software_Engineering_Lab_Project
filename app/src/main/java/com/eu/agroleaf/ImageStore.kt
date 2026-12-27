package com.eu.agroleaf

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

// Where photos live on the phone (features F1, F2, F10).
//  - cache/photos/ : the new camera photo or the copied gallery photo, before checking
//  - files/scans/  : photos of saved scans (kept until the scan is deleted)
object ImageStore {

    // Same text as android:authorities in AndroidManifest.xml
    fun authority(context: Context) = context.packageName + ".fileprovider"

    // A new empty file for the camera to write into, and its content:// address
    fun newCameraFile(context: Context): Pair<File, Uri> {
        val dir = File(context.cacheDir, "photos").apply { mkdirs() }
        val file = File(dir, "camera_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, authority(context), file)
        return Pair(file, uri)
    }

    // Copy a gallery photo (content:// address) into a normal file we can read by path
    fun copyFromGallery(context: Context, uri: Uri): File? {
        val dir = File(context.cacheDir, "photos").apply { mkdirs() }
        val file = File(dir, "gallery_${System.currentTimeMillis()}.jpg")
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            if (file.length() > 0) file else null
        } catch (e: Exception) {
            file.delete()
            null
        }
    }

    // Copy the checked photo into files/scans/ so the history keeps it
    fun keepForHistory(context: Context, photoPath: String): File {
        val dir = File(context.filesDir, "scans").apply { mkdirs() }
        val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
        File(photoPath).copyTo(file, overwrite = true)
        return file
    }

    // Remove old temporary photos (called when Home opens)
    fun clearTemporary(context: Context) {
        File(context.cacheDir, "photos").listFiles()?.forEach { it.delete() }
    }
}
