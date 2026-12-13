# robustness_check.py
# Real phone photos are often rotated, dark, blurry, small or badly compressed.
# This script changes every test photo in those ways and shows how the model's answer changes.
#
# How to run (from the model_tools folder):
#   pip install onnxruntime pillow numpy
#   python robustness_check.py

import io
import os
import numpy as np
import onnxruntime as ort
from PIL import Image, ImageEnhance, ImageFilter

# ---- Model settings (the same values as ModelConfig.kt and check_model.py) ----
MODEL_FILE = "../app/src/main/assets/model/agroleaf.onnx"
IMAGE_FOLDER = "test_images"
INPUT_SIZE = 224
MEAN = np.array([0.485, 0.456, 0.406], dtype=np.float32)
STD = np.array([0.229, 0.224, 0.225], dtype=np.float32)
CLASSES = ["healthy", "blast", "brown_spot", "leaf_smut",
           "tungro", "sheath_blight", "not_rice"]
NOT_RICE_INDEX = 6
NOT_SURE_THRESHOLD = 0.57
NOT_RICE_THRESHOLD = 0.9471

session = ort.InferenceSession(MODEL_FILE)


# ---- The changes we try (each one takes a photo and returns a changed photo) ----
def original(img):
    return img

def rotated_90(img):            # phone held sideways
    return img.rotate(90, expand=True)

def dark(img):                  # evening / shade
    return ImageEnhance.Brightness(img).enhance(0.5)

def bright(img):                # strong sunlight
    return ImageEnhance.Brightness(img).enhance(1.6)

def blurry(img):                # shaky hand / out of focus
    return img.filter(ImageFilter.GaussianBlur(3))

def small(img):                 # tiny photo (e.g. a thumbnail) made big again
    w, h = img.size
    return img.resize((w // 8, h // 8)).resize((w, h))

def low_quality_jpeg(img):      # heavy compression (e.g. sent over a chat app)
    buffer = io.BytesIO()
    img.save(buffer, "JPEG", quality=15)
    return Image.open(io.BytesIO(buffer.getvalue())).convert("RGB")

def zoom_in(img):               # only the middle 60% of the photo
    w, h = img.size
    return img.crop((int(w * 0.2), int(h * 0.2), int(w * 0.8), int(h * 0.8)))

CHANGES = [original, rotated_90, dark, bright, blurry, small, low_quality_jpeg, zoom_in]


def model_answer(img):
    """Return (decision, best rice class, its probability) for one photo."""
    x = img.resize((INPUT_SIZE, INPUT_SIZE), Image.BILINEAR)
    x = (np.asarray(x, dtype=np.float32) / 255.0 - MEAN) / STD
    x = x.transpose(2, 0, 1)[np.newaxis]
    scores = session.run(["logits"], {"input": x})[0][0]
    probs = np.exp(scores - scores.max())
    probs = probs / probs.sum()
    best = int(np.argmax(probs[:NOT_RICE_INDEX]))
    if probs[NOT_RICE_INDEX] >= NOT_RICE_THRESHOLD:
        return "NOT_RICE", CLASSES[best], probs[best]
    if probs[best] < NOT_SURE_THRESHOLD:
        return "NOT_SURE", CLASSES[best], probs[best]
    return "DISEASE", CLASSES[best], probs[best]


# ---- Try every change on every photo ----
for name in sorted(os.listdir(IMAGE_FOLDER)):
    if not name.lower().endswith(".jpg"):
        continue
    photo = Image.open(os.path.join(IMAGE_FOLDER, name)).convert("RGB")
    print(name)
    for change in CHANGES:
        decision, best, prob = model_answer(change(photo))
        print(f"   {change.__name__:17s} {decision:9s} {best:14s} {prob:.3f}")
