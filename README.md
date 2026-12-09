# AgroLeaf AI — Rice Leaf Disease Detection (Android)

AgroLeaf AI is an Android app for rice farmers in Bangladesh. Take or upload a photo of a rice leaf; an AI model **on the phone** finds the possible disease and shows the confidence, symptoms and basic prevention in **simple Bangla**. If the model is not sure, it says **"আমি নিশ্চিত নই"** instead of guessing. It works **without internet**.

*Software Engineering Laboratory (06133230), Eastern University.*

## Team
| Member | ID | Role |
|---|---|---|
| Md. Masum Akondha | 241400049 | AI/ML developer + Android developer (model, classifier, result screen) |
| Tanjil Alam Shaiket | 24140038 | Android developer (project setup, home, camera/gallery, disease list, theme) |
| Md. Nazim Uddin | 241400056 | Android developer, UI (about and disease detail screens, app text and colours, disease content, testing) |

## Features
| # | Feature | Status |
|---|---|---|
| F1 | Take a leaf photo | ✅ |
| F2 | Upload a leaf photo | ✅ |
| F3 | Detect rice leaf disease (on-device AI) | ✅ |
| F4 | Show disease name (Bangla + English) | ✅ |
| F5 | Show confidence score | ✅ |
| F6 | "Not Sure" result (and "not a rice leaf") | ✅ |
| F7 | Show symptoms | ✅ |
| F8 | Show basic solution (no chemical doses) | ✅ |
| F9 | Bangla-friendly information | ✅ |
| F10 | Save previous results | ⏳ postponed (needs a database) |
| F11 | View scan history | ⏳ postponed (needs a database) |
| F12 | Disease information page | ✅ |

## Screenshots
| Home | Result | Not Sure | Disease info |
|---|---|---|---|
| ![](docs/ui/screenshot_home.png) | ![](docs/ui/screenshot_result.png) | ![](docs/ui/screenshot_not_sure.png) | ![](docs/ui/screenshot_disease_detail.png) |

## The AI model
- Our own model, **trained from scratch** in the CoU AI Hackathon: a blend of MobileNetV3-Large and RegNetY-400MF plus a small "not rice" network, in one ONNX file (16.6 MB).
- Runs on the phone with **ONNX Runtime**. Classes: healthy, blast, brown spot, leaf smut, tungro, sheath blight (+ not rice).
- Internal test macro-F1 ≈ 0.89. "Not Sure" below 57% confidence (chosen on validation data).
- Details: [docs/AI_MODEL.md](docs/AI_MODEL.md)

## How to build and run
1. Install **Android Studio** and clone this repo:
   `git clone https://github.com/masumcit44/Software_Engineering_Lab_Project.git`
2. Android Studio → **File → Open** → the folder → wait for Gradle sync.
3. Connect an Android phone (USB debugging on) → **Run ▶**.
4. Laptop check of the model (optional): `cd model_tools` → `pip install onnxruntime pillow numpy` → `python check_model.py`

## Project structure
| Part | Files |
|---|---|
| Model and classifier | `ModelConfig.kt`, `LeafClassifier.kt`, `assets/model/agroleaf.onnx`, `model_tools/` |
| Screens | `MainActivity` (Home), `ResultActivity`, `DiseaseListActivity`, `DiseaseDetailActivity`, `AboutActivity` |
| Text, colours, content | `res/values/strings.xml`, `res/values/colors.xml`, `assets/diseases.json` |
| Documents | `docs/` (model, screens, test cases, test reports) |

## Credits
- **Disease information:** BRRI (Bangladesh Rice Research Institute), DAE (Department of Agricultural Extension), IRRI Rice Knowledge Bank. Krishi Call Centre **16123**.
- **Training data:** RiceLeafDiseaseBD v3 (CC BY 4.0), BanglaRiceLeaf (CC0 1.0), RiceLeafBD (CC BY 4.0).
- **Libraries:** ONNX Runtime (MIT), AndroidX.

> ⚠ AgroLeaf AI is a helper tool. For a final decision, please consult an agriculture officer.
