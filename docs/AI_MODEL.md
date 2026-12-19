# AI Model — AgroLeaf AI

**Owner:** Md. Masum Akondha (AI/ML developer)
**Files:** `app/src/main/assets/model/agroleaf.onnx` · `ModelConfig.kt` · `LeafClassifier.kt` (Day 2) · `model_tools/check_model.py`

---

## 1. What the model is
- One ONNX file, `agroleaf.onnx` (16.6 MB), made by our team in the **CoU AI Hackathon**.
- **Trained from scratch** (no pretrained weights) on about 8,900 rice-leaf photos from Bangladeshi datasets (RiceLeafDiseaseBD v3, BanglaRiceLeaf, RiceLeafBD).
- Inside it are **two disease networks blended together** (MobileNetV3-Large and RegNetY-400MF) plus a **small "not rice" gate** network that says when a photo is not a rice leaf.
- Score on the hackathon's internal test set (1,901 photos): **macro-F1 ≈ 0.89**.
- It runs **on the phone with ONNX Runtime**, so it needs **no internet**.

> বাংলা নোট: ONNX হলো model সেভ করার একটা সাধারণ format। PyTorch-এ train করা model ONNX-এ export করলে Android, web বা Python যেকোনো জায়গায় চালানো যায়।

## 2. Input: what we give the model
| Item | Value |
|---|---|
| Input name | `input` |
| Shape | `[1, 3, 224, 224]`: 1 photo, 3 colours, 224 × 224 pixels |
| Order | **NCHW**: first all red values, then all green, then all blue |
| Type | float32 |

**Preparing a photo (same steps in Python and in Kotlin):**
1. Resize the photo to **224 × 224**.
2. Divide each pixel by **255**, so values go from 0..255 to 0..1.
3. Normalise: `(value − mean) / std` with mean `[0.485, 0.456, 0.406]` and std `[0.229, 0.224, 0.225]` (red, green, blue). These are the values used during training.
4. Put the numbers in NCHW order.

> The hackathon app resized to 256 and cropped the centre to 224. We use a plain 224 × 224 resize because it is simpler, and it gives almost the same answers (checked on our test photos).

## 3. Output: what the model gives back
- Output name `logits`: **7 numbers**, one per class.
- We apply **softmax** to turn them into probabilities that add up to 1 (100%).
- Class order (never change it unless the model changes):

| Index | Class id | বাংলা |
|---|---|---|
| 0 | healthy | সুস্থ ধানগাছ |
| 1 | blast | ব্লাস্ট রোগ |
| 2 | brown_spot | বাদামি দাগ রোগ |
| 3 | leaf_smut | পাতার স্মাট |
| 4 | tungro | টুংরো রোগ |
| 5 | sheath_blight | খোলপোড়া রোগ |
| 6 | not_rice | ধানপাতা নয় |

The class ids are the same as the `id` values in `assets/diseases.json`.

## 4. Decision rule: what the app shows
```
p = softmax(logits)
if p[not_rice] >= 0.9471            -> "এটি ধানপাতা নয়"            (NOT_RICE)
else best = highest of the 6 rice classes
     if p[best] < 0.57              -> "আমি নিশ্চিত নই, আরও পরিষ্কার ছবি দিন"   (NOT_SURE)
     else                           -> show disease best with p[best] as %   (DISEASE)
```
**Why 0.57 and not 80%?** The proposal said "for example 80%". In the hackathon we chose the limit on **validation data**: 0.57 is the largest limit where the photos we reject are mostly wrong answers anyway, while rejecting at most about 5% of photos. A higher limit would reject many correct answers. **Why 0.9471 for not_rice?** It was also chosen on validation data, so that almost no real rice photo (0.05%) is wrongly called "not rice".

## 5. Expected answers (from `model_tools/check_model.py`)
Run: `cd model_tools` → `python check_model.py`

| Photo | Decision | Best class | Probability | not_rice |
|---|---|---|---|---|
| blast.jpg | DISEASE | blast | 0.980 | 0.000 |
| brown_spot.jpg | DISEASE | **tungro** ✗ | 0.967 | 0.000 |
| healthy.jpg | DISEASE | healthy | 0.981 | 0.000 |
| leaf_smut.jpg | NOT_SURE | tungro | 0.531 | 0.000 |
| not_rice_noise.jpg | NOT_SURE | blast | 0.122 | 0.753 |
| sheath_blight.jpg | DISEASE | sheath_blight | 0.974 | 0.000 |
| tungro.jpg | DISEASE | tungro | 0.978 | 0.000 |

- **The Android app must give the same decision and best class** for the same photos, with probabilities within a few %. That is how we know the Kotlin code is correct.
  (Android resizes photos a little differently from Python, so small differences are normal. `LeafClassifier` halves big photos step by step before the final resize, which keeps the numbers close. Simulated on the test photos, brown_spot.jpg gave 0.952 against 0.967 in Python.)
- `brown_spot.jpg` is predicted as tungro. **No model is perfect.** In the hackathon test, Brown Spot was the class most often confused with Blast and Tungro.
- `leaf_smut.jpg` gives "Not Sure". This shows the safety rule working: a low-confidence answer is not shown as a result.

## 6. How to replace the model (e.g. Masum's own from-scratch model)
1. Train the new model. **Export it to ONNX** with:
   - input name `input`, shape `[1, 3, 224, 224]` (or another size; see step 3)
   - output name `logits`. Raw scores or log-probabilities both work, because we apply softmax.
   PyTorch example: `torch.onnx.export(model, torch.randn(1,3,224,224), "my_model.onnx", input_names=["input"], output_names=["logits"])`
2. Copy the file to `app/src/main/assets/model/`.
3. Edit **only `ModelConfig.kt`**:
   - `MODEL_FILE` → the new file name
   - `CLASSES` → the new model's class order (ids must exist in `diseases.json`)
   - `MEAN` / `STD` / `INPUT_SIZE` → what the new model was trained with
   - `NOT_RICE_INDEX` → `-1` if the new model has no not_rice class
   - `NOT_SURE_THRESHOLD` → choose it on validation data
4. Change the same values in `model_tools/model_config.py` (the laptop scripts read their settings only from there).
   Run `python config_match.py`: it must print **All settings match**. Then run `python check_model.py` and write down the new expected answers.
5. Run the app on the phone with the same photos and compare. Same numbers → done.

## 7. How to change (quick examples for the teacher)
| Change | Where | Edit |
|---|---|---|
| Not-Sure limit 57% → 70% | `ModelConfig.kt` | `NOT_SURE_THRESHOLD = 0.70f` |
| Turn off the "not rice" check | `ModelConfig.kt` | `NOT_RICE_INDEX = -1` |
| Use another model file | `ModelConfig.kt` | `MODEL_FILE = "model/new.onnx"` |
| Model trained on 256 × 256 photos | `ModelConfig.kt` | `INPUT_SIZE = 256` |

Always run `check_model.py` with the same change and compare it with the phone.

## 8. Limits (honest)
- Weaker on **detached leaves photographed on white paper** (the external BD5 test set scored about 0.37 macro-F1), because the training photos were field photos.
- Weaker on **photos of a screen** (macro-F1 about 0.65).
- **Leaf Smut** is the weakest class (recall ≈ 0.78), and is often confused with Brown Spot.
- About 1 in 4 photos of **other crops' leaves** still passes the "not rice" gate.
The "Not Sure" rule is our safety net for these cases.

## 9. Robustness test: what happens with "bad" phone photos
Run: `cd model_tools` → `python robustness_check.py`
The script changes each test photo the way real phone photos are often "bad" and runs the model again. The file name is the true class (`not_rice_noise.jpg` is not a leaf).

**Results on the 6 rice photos** (✓ right disease · ✗ wrong disease shown · ? "Not Sure"):

| Change | What it imitates | ✓ | ✗ | ? |
|---|---|---|---|---|
| original | — | 4 | 1 | 1 |
| rotated 90° | phone held sideways | 4 | 1 | 1 |
| dark (50% light) | evening / shade | 3 | **1** | 2 |
| bright (160% light) | strong sunlight | 4 | 1 | 1 |
| blurry | shaky hand | 4 | 1 | 1 |
| small (1/8 size, scaled up) | tiny photo | 4 | 2 | 0 |
| low-quality JPEG (q=15) | sent over a chat app | 4 | 1 | 1 |
| zoom in (middle 60%) | close-up of the leaf | **5** | 1 | 0 |

The noise photo (not a leaf) was **never** shown as a disease: "Not Sure" 7 times, and "Not Rice" once (dark).

**What we learn:**
- **Blur, small size and JPEG compression barely change the answer.** Chat-app photos and slightly shaky photos are fine.
- **Light matters most.** A dark `blast.jpg` was called *brown spot* with 89% confidence: a wrong answer with high confidence. A dark `sheath_blight.jpg` became "Not Sure". → Ask users to take photos **in daylight**.
- **Rotation changes answers** (`healthy.jpg` turned 90° → "Not Sure"; `leaf_smut.jpg` → brown spot 81%). The model learned mostly upright leaves. → The app must turn sideways phone photos the right way up before the model sees them. **Fixed on 19 Dec 2026:** `PhotoLoader.kt` reads the EXIF orientation and turns the photo upright (see `docs/RESULT_SCREEN.md`).
- **Zooming in on the leaf helps** (`brown_spot.jpg` became correct, 71%). → Ask users to **fill the frame with the leaf**.
- 7 photos is a very small test. These are signs, not proof; the phone test with 20+ real photos (Day 5) checks them.

**How to change:** add a new change to the `CHANGES` list in `robustness_check.py` (for example `ImageEnhance.Contrast(img).enhance(0.5)` for a washed-out photo) and run the script again.

## 10. Model-swap rehearsal (done on the laptop)
Goal: prove that changing the model or its settings is safe and quick, before we swap in Masum's own from-scratch model.

**What we set up**
- `model_tools/model_config.py`: the laptop scripts' **only** settings file (model file, size, mean/std, classes, thresholds). `check_model.py` and `robustness_check.py` import from it.
- `model_tools/config_match.py`: reads `ModelConfig.kt` and `model_config.py` and compares every setting. One wrong value = phone and laptop disagree, so it prints `DIFF` for that line.

So a swap touches exactly **two settings files** (`ModelConfig.kt` + `model_config.py`) plus the `.onnx` file, and `config_match.py` proves they agree.

**Rehearsal: change the "Not Sure" limit 0.57 → 0.70** (a likely teacher request)
1. Changed only `model_config.py` → `config_match.py` printed `DIFF NOT_SURE_THRESHOLD app=[0.57] laptop=[0.7]`. ✔ The check catches a half-done change.
2. `check_model.py`: no decision changed on the 7 photos (their best scores are either ≥ 0.967 or already below 0.57).
3. `robustness_check.py` (56 changed photos): 3 answers became "Not Sure":

   | Photo | At 0.57 | At 0.70 | Good or bad? |
   |---|---|---|---|
   | brown_spot, dark | brown spot 61% ✓ | Not Sure | lost a correct answer |
   | tungro, rotated | tungro 64% ✓ | Not Sure | lost a correct answer |
   | leaf_smut, small | tungro 60% ✗ | Not Sure | avoided a wrong answer |

   The confident wrong answers (dark blast → brown spot 89%, rotated leaf smut → brown spot 81%) stay wrong at 0.70. A higher limit does not fix them; good light and upright photos do (section 9).
4. Set it back to 0.57 → `config_match.py`: **All settings match**.

**Decision:** keep `NOT_SURE_THRESHOLD = 0.57` (chosen on validation data). Raising it to 0.70 removed 2 correct answers for every 1 wrong answer it stopped.

**Swap checklist (for the real swap)**
1. Copy the new `.onnx` into `app/src/main/assets/model/`.
2. Edit `ModelConfig.kt` and `model_tools/model_config.py` with the same values (section 6).
3. `python config_match.py` → All settings match.
4. `python check_model.py` → write the new expected answers into section 5.
5. `python robustness_check.py` → compare with section 9.
6. Phone: same photos → same decisions as the laptop.
