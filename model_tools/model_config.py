# model_config.py
# ONE place for the model settings used by the laptop scripts (check_model.py, robustness_check.py).
# These must be the SAME values as app/src/main/java/com/eu/agroleaf/ModelConfig.kt in the Android app.
# To swap the model: change ModelConfig.kt and this file, nothing else.

import numpy as np

MODEL_FILE = "../app/src/main/assets/model/agroleaf.onnx"
INPUT_SIZE = 224
MEAN = np.array([0.485, 0.456, 0.406], dtype=np.float32)   # red, green, blue
STD = np.array([0.229, 0.224, 0.225], dtype=np.float32)
CLASSES = ["healthy", "blast", "brown_spot", "leaf_smut",
           "tungro", "sheath_blight", "not_rice"]
NOT_RICE_INDEX = 6            # -1 if the model has no not_rice class
NOT_SURE_THRESHOLD = 0.57     # best rice class below this -> NOT_SURE
NOT_RICE_THRESHOLD = 0.9471   # not_rice at/above this -> NOT_RICE
