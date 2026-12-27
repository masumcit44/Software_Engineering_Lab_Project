package com.eu.agroleaf

import android.content.Context
import android.graphics.Bitmap
import com.eu.agroleaf.data.Disease
import com.eu.agroleaf.data.DiseaseRepository
import com.eu.agroleaf.data.ScanRepository

// The whole detection flow of activity diagram 3.1 in one place, without any screen code:
//   check the photo -> run the model -> decide (disease / not sure / not rice)
//   -> look up the disease -> save it if the answer is clear.
// Call scan() on a background thread (the model takes a moment).
class ScanService(private val context: Context) {

    // Everything a result screen needs
    data class Outcome(
        val bitmap: Bitmap?,            // the photo, upright and smaller (null if unreadable)
        val photoOk: Boolean,           // false -> ask for another photo
        val prediction: Prediction?,    // null if the photo was not OK
        val disease: Disease?,          // filled for ResultType.DISEASE
        val savedScanId: Long?          // filled if the result was saved to history
    )

    fun scan(photoPath: String, save: Boolean = true): Outcome {
        // 1. Is the image valid?
        val bitmap = PhotoLoader.load(photoPath)
        if (bitmap == null || !PhotoLoader.isBigEnough(bitmap.width, bitmap.height)) {
            return Outcome(bitmap, false, null, null, null)
        }

        // 2. Run the model and apply the decision rule
        val classifier = LeafClassifier(context)
        val prediction = try {
            classifier.predict(bitmap)
        } finally {
            classifier.close()
        }

        // 3. Disease text from the database
        val disease = if (prediction.type == ResultType.DISEASE)
            DiseaseRepository(context).getById(prediction.classId) else null

        // 4. Save only clear results
        var scanId: Long? = null
        if (save && disease != null && ResultText.shouldSave(prediction)) {
            try {
                val kept = ImageStore.keepForHistory(context, photoPath)
                scanId = ScanRepository(context).save(prediction.classId, kept.absolutePath, prediction.confidence)
            } catch (e: Exception) {
                // saving failed (e.g. the phone is full): still show the result, just not saved
            }
        }
        return Outcome(bitmap, true, prediction, disease, scanId)
    }
}
