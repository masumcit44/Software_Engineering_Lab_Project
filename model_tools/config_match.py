# config_match.py
# Checks that the laptop settings (model_config.py) and the app settings (ModelConfig.kt) are the SAME.
# Run it after every model swap or threshold change. If something differs, the phone and the laptop
# would give different answers for the same photo.
#
# How to run (from the model_tools folder):
#   python config_match.py

import os
import re
import model_config as py

KOTLIN_FILE = "../app/src/main/java/com/eu/agroleaf/ModelConfig.kt"
kt = open(KOTLIN_FILE, encoding="utf-8").read()
kt = re.sub(r"//[^\n]*", "", kt)          # remove // comments first


def kotlin_value(name):
    """Return the text after 'NAME =' in ModelConfig.kt: a listOf(...) / floatArrayOf(...) or one line."""
    match = re.search(r"\b" + name + r"\s*=\s*(\w+Of\([^)]*\)|[^\n]+)", kt)
    return match.group(1).strip() if match else ""


def numbers(text):
    """All numbers in a piece of Kotlin text, e.g. 'floatArrayOf(0.485f, 0.456f)' -> [0.485, 0.456]."""
    return [float(n) for n in re.findall(r"-?\d+\.?\d*", text)]


checks = [
    ("MODEL_FILE", kotlin_value("MODEL_FILE").strip('"'), os.path.relpath(py.MODEL_FILE, "../app/src/main/assets").replace("\\", "/")),
    ("INPUT_SIZE", numbers(kotlin_value("INPUT_SIZE")), [py.INPUT_SIZE]),
    ("MEAN", numbers(kotlin_value("MEAN")), [round(float(v), 4) for v in py.MEAN]),
    ("STD", numbers(kotlin_value("STD")), [round(float(v), 4) for v in py.STD]),
    ("CLASSES", re.findall(r'"([^"]+)"', kotlin_value("CLASSES")), py.CLASSES),
    ("NOT_RICE_INDEX", numbers(kotlin_value("NOT_RICE_INDEX")), [py.NOT_RICE_INDEX]),
    ("NOT_SURE_THRESHOLD", numbers(kotlin_value("NOT_SURE_THRESHOLD")), [py.NOT_SURE_THRESHOLD]),
    ("NOT_RICE_THRESHOLD", numbers(kotlin_value("NOT_RICE_THRESHOLD")), [py.NOT_RICE_THRESHOLD]),
]

all_same = True
for name, app_value, laptop_value in checks:
    same = app_value == laptop_value
    all_same = all_same and same
    print(f"{'OK  ' if same else 'DIFF'}  {name:20s} app={app_value}  laptop={laptop_value}")

print("\nAll settings match." if all_same else "\nSettings DIFFER: fix ModelConfig.kt or model_config.py.")
