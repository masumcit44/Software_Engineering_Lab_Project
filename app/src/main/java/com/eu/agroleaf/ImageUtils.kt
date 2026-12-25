package com.eu.agroleaf

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.InputStream

// Helpers for getting a photo from the camera or the gallery into a file.
// Reading the photo for the screen and the model (smaller, upright) is PhotoLoader's job.
object ImageUtils {

    // A gallery photo bigger than this is refused (protects a cheap phone's storage)
    const val MAX_PHOTO_BYTES = 40L * 1024 * 1024

    // Folder inside the cache where the camera app saves its photo.
    // It must match res/xml/file_paths.xml (only this folder is shared with the camera).
    const val CAMERA_DIR = "camera"
    private const val CAMERA_FILE = "camera.jpg"
    private const val GALLERY_DIR = "gallery"

    // The file the camera app saves into. An old photo is removed first.
    fun cameraFile(context: Context): File = cameraFileIn(context.cacheDir)

    fun cameraFileIn(cacheDir: File): File {
        val dir = File(cacheDir, CAMERA_DIR).apply { mkdirs() }
        return File(dir, CAMERA_FILE).also { if (it.exists()) it.delete() }
    }

    // Where the camera photo is (no deleting). Used after the camera closes, so it still works
    // if Android restarted our app while the camera was open.
    fun cameraPhotoPath(context: Context): String =
        File(File(context.cacheDir, CAMERA_DIR), CAMERA_FILE).absolutePath

    // Copy the photo the user picked in the gallery into our cache. Returns the path,
    // or null if it cannot be read (missing, too big, permission lost ...).
    fun copyFromUri(context: Context, uri: Uri, fileName: String): String? {
        val target = File(File(context.cacheDir, GALLERY_DIR).apply { mkdirs() }, fileName)
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            if (copyStreamTo(input, target)) target.absolutePath else null
        } catch (e: Exception) {
            null
        }
    }

    // Copy a stream into a file. On any problem the half-written file is deleted and false returned.
    fun copyStreamTo(input: InputStream, target: File, maxBytes: Long = MAX_PHOTO_BYTES): Boolean {
        return try {
            input.use { source ->
                target.outputStream().use { out ->
                    val buffer = ByteArray(8 * 1024)
                    var total = 0L
                    while (true) {
                        val n = source.read(buffer)
                        if (n < 0) break
                        total += n
                        if (total > maxBytes) throw java.io.IOException("photo too big")
                        out.write(buffer, 0, n)
                    }
                }
            }
            true
        } catch (e: Exception) {
            target.delete()
            false
        }
    }

    // True only if the file is a picture Android can open (reads just the size, no pixels)
    fun isReadablePhoto(path: String): Boolean {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        return bounds.outWidth > 0 && bounds.outHeight > 0
    }
}
