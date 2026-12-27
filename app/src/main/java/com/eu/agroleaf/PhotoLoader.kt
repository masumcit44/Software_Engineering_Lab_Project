package com.eu.agroleaf

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface

// Opens a phone photo for the model, fixing two problems found in the robustness test
// (docs/AI_MODEL.md section 9):
//  1. Sideways photos: the camera often saves the photo lying down and only writes
//     "turn me 90 degrees" in the EXIF data. A rotated leaf changes the model's answer,
//     so the photo is turned the right way up before the model sees it.
//  2. Huge photos: a 12-megapixel photo is about 48 MB in memory and can crash a cheap phone.
//     The model only needs 224 x 224, so the photo is read at a smaller size.
object PhotoLoader {

    // Keep the shorter side at least this big (plenty for the 224 x 224 model and the screen)
    const val MIN_SIDE = 512

    // Small photos for the scan history list
    const val THUMB_SIDE = 128

    // Returns the photo ready for the screen and the model, or null if it cannot be read
    fun load(path: String, minSide: Int = MIN_SIDE): Bitmap? {
        // Step 1: read only the width and height (no pixels yet)
        val bounds = BitmapFactory.Options()
        bounds.inJustDecodeBounds = true
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        // Step 2: read the pixels at a smaller size
        val options = BitmapFactory.Options()
        options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, minSide)
        val bitmap = BitmapFactory.decodeFile(path, options) ?: return null

        // Step 3: turn it the right way up
        val degrees = try {
            degreesFor(ExifInterface(path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL))
        } catch (e: Exception) {
            0   // no EXIF data (e.g. a screenshot): keep it as it is
        }
        if (degrees == 0) return bitmap
        val matrix = Matrix()
        matrix.postRotate(degrees.toFloat())
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    // Smallest photo we accept: below this a leaf cannot be seen (activity diagram 3.1, "image valid?")
    const val MIN_ACCEPTED_SIDE = 100

    // Is the photo big enough to check?
    fun isBigEnough(width: Int, height: Int): Boolean = minOf(width, height) >= MIN_ACCEPTED_SIDE

    // How much to shrink while reading: 1 = full size, 2 = half, 4 = a quarter ...
    // Android only shrinks well by powers of 2, so keep doubling while the
    // shorter side would still be at least minSide.
    fun sampleSize(width: Int, height: Int, minSide: Int): Int {
        val shorter = minOf(width, height)
        var size = 1
        while (shorter / (size * 2) >= minSide) {
            size *= 2
        }
        return size
    }

    // EXIF orientation number -> how many degrees to turn the photo clockwise
    fun degreesFor(orientation: Int): Int {
        return when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }
    }
}
