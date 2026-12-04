package com.eu.agroleaf

// ALL settings of the AI model live in this one file.
// To use a different model, change ONLY this file (see docs/AI_MODEL.md, section 6).
object ModelConfig {

    // Model file inside app/src/main/assets/
    const val MODEL_FILE = "model/agroleaf.onnx"

    // Name of the model's input (from the ONNX file)
    const val INPUT_NAME = "input"

    // Every photo is resized to INPUT_SIZE x INPUT_SIZE pixels
    const val INPUT_SIZE = 224

    // Pixel normalisation used during training: (value / 255 - MEAN) / STD
    // Order: red, green, blue
    val MEAN = floatArrayOf(0.485f, 0.456f, 0.406f)
    val STD = floatArrayOf(0.229f, 0.224f, 0.225f)

    // Output order of the model. Ids must match "id" in assets/diseases.json
    val CLASSES = listOf(
        "healthy", "blast", "brown_spot", "leaf_smut",
        "tungro", "sheath_blight", "not_rice"
    )

    // Position of "not_rice" in CLASSES. Use -1 if a model has no not_rice class.
    const val NOT_RICE_INDEX = 6

    // Best rice class below this -> "আমি নিশ্চিত নই" (chosen on validation data)
    const val NOT_SURE_THRESHOLD = 0.57f

    // not_rice probability at/above this -> "এটি ধানপাতা নয়"
    const val NOT_RICE_THRESHOLD = 0.9471f
}
