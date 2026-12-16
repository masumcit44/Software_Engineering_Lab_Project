# check_model.py
# Runs our rice-leaf model on the laptop and prints the answer for every test photo.
# These answers are the "expected answers": the Android app must give the same numbers.
#
# How to run (from the model_tools folder):
#   pip install onnxruntime pillow numpy
#   python check_model.py

import os
import numpy as np
import onnxruntime as ort
from PIL import Image

# ---- Model settings: all in model_config.py (same values as ModelConfig.kt) ----
from model_config import (MODEL_FILE, INPUT_SIZE, MEAN, STD, CLASSES,
                          NOT_RICE_INDEX, NOT_SURE_THRESHOLD, NOT_RICE_THRESHOLD)
IMAGE_FOLDER = "test_images"

# ---- 1. Load the model once ----
session = ort.InferenceSession(MODEL_FILE)


def prepare_photo(path):
    """Open a photo and turn it into the [1, 3, 224, 224] numbers the model expects."""
    img = Image.open(path).convert("RGB")                  # make sure it has 3 colours
    img = img.resize((INPUT_SIZE, INPUT_SIZE), Image.BILINEAR)
    x = np.asarray(img, dtype=np.float32) / 255.0          # pixel 0..255 -> 0..1
    x = (x - MEAN) / STD                                   # same normalisation as training
    x = x.transpose(2, 0, 1)                               # HWC -> CHW (colour first)
    return x[np.newaxis, :, :, :]                          # add batch size 1


def softmax(scores):
    """Turn raw scores into probabilities that add up to 1."""
    e = np.exp(scores - np.max(scores))
    return e / e.sum()


def decide(probs):
    """Our decision rule: NOT_RICE, NOT_SURE or DISEASE (+ best rice class)."""
    best = int(np.argmax(probs[:NOT_RICE_INDEX]))          # best of the 6 rice classes
    if probs[NOT_RICE_INDEX] >= NOT_RICE_THRESHOLD:
        return "NOT_RICE", best
    if probs[best] < NOT_SURE_THRESHOLD:
        return "NOT_SURE", best
    return "DISEASE", best


# ---- 2. Check every photo in the folder ----
for name in sorted(os.listdir(IMAGE_FOLDER)):
    if not name.lower().endswith(".jpg"):
        continue
    x = prepare_photo(os.path.join(IMAGE_FOLDER, name))
    scores = session.run(["logits"], {"input": x})[0][0]   # 7 numbers
    probs = softmax(scores)
    decision, best = decide(probs)
    print(f"{name:20s} {decision:9s} best={CLASSES[best]:14s} "
          f"prob={probs[best]:.3f}  not_rice={probs[NOT_RICE_INDEX]:.3f}")
