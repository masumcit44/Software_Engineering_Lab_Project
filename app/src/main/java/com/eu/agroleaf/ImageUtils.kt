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

    // Photos with more pixels than this (about 100 MP) or a longer-than-10:1 shape are refused
    const val MAX_PIXELS = 100_000_000L
    const val MAX_ASPECT_RATIO = 10.0

    // Folder inside the cache where the camera app saves its photo.
    // It must match res/xml/file_paths.xml (only this folder is shared with the camera).
    const val CAMERA_DIR = "camera"
    private const val CAMERA_FILE = "camera.jpg"
    private const val OLD_FILE_MS = 60L * 60 * 1000   // gallery copies older than 1 hour are removed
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
    // Slow for big or cloud photos: call it from a background thread, not the screen thread.
    fun copyFromUri(context: Context, uri: Uri, fileName: String): String? {
        val dir = File(context.cacheDir, GALLERY_DIR).apply { mkdirs() }
        deleteOldFiles(dir, OLD_FILE_MS)
        val target = File(dir, safeName(fileName))
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            if (copyStreamTo(input, target)) target.absolutePath else null
        } catch (e: Exception) {
            null
        }
    }

    // Keep only the file name part, so "../x" can never leave the folder
    fun safeName(fileName: String): String =
        File(fileName).name.ifBlank { "photo.jpg" }

    // Remove files in a folder that are older than maxAgeMs (stops old gallery copies piling up)
    fun deleteOldFiles(dir: File, maxAgeMs: Long, now: Long = System.currentTimeMillis()) {
        dir.listFiles()?.forEach { if (it.isFile && now - it.lastModified() > maxAgeMs) it.delete() }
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
        return isSaneSize(bounds.outWidth, bounds.outHeight)
    }

    // A real photo has a positive size, is not absurdly large (a 100 MP+ panorama or a crafted
    // file would exhaust a cheap phone's memory) and is not an extremely thin strip.
    fun isSaneSize(width: Int, height: Int): Boolean {
        if (width <= 0 || height <= 0) return false
        if (width.toLong() * height > MAX_PIXELS) return false
        val ratio = maxOf(width, height).toDouble() / minOf(width, height)
        return ratio <= MAX_ASPECT_RATIO
    }
}
