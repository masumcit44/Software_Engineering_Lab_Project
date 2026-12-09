# Result screen — AgroLeaf AI

**Owner:** Md. Masum Akondha
**Files:** `ResultActivity.kt` · `activity_result.xml` · uses `LeafClassifier.kt`, `ModelConfig.kt` and Nazim's `strings.xml` / `colors.xml`
**Features now:** F3 Detect · F5 Confidence % · F6 Not Sure / Not Rice
**Coming next (needs Tanjil's `DiseaseInfo`):** F4 Bangla name · F7 Symptoms · F8 Prevention · F9 Bangla text

---

## 1. How the screen works now (step by step)
1. **Home** (Tanjil) saves the photo and opens this screen with the photo path in `EXTRA_IMAGE_PATH`.
2. `onCreate` reads the photo with `BitmapFactory.decodeFile(path)`. No photo → Toast `msg_no_photo` → `finish()`.
   *(Later this becomes Tanjil's `ImageUtils.loadBitmap(path)`, which also shrinks huge photos and turns sideways photos the right way up.)*
3. The photo is shown in `imgLeaf`; `tvStatus` shows "ছবি পরীক্ষা করা হচ্ছে…" (`msg_checking`, set in the layout).
4. `runModel()` starts a **background `Thread`** (the model takes a moment; the screen must not freeze), creates `LeafClassifier`, calls `predict(bitmap)`, closes the classifier, then `runOnUiThread { ... }` goes back to the screen thread.
5. `if (!isFinishing)`: if the user already pressed Back, do nothing (no crash).
6. `showPrediction()` uses `when (prediction.type)`:

   | Type | What the user sees | Function |
   |---|---|---|
   | `NOT_RICE` | Orange text `msg_not_rice` ("এটি ধানপাতা নয়") | `showMessage()` |
   | `NOT_SURE` | Orange text `msg_not_sure` ("আমি নিশ্চিত নই…"); no wrong answer is shown | `showMessage()` |
   | `DISEASE` | Class id (e.g. `blast`) and "নিশ্চয়তা: 98%" | `showDisease()` |

7. `showDisease()` hides `tvStatus` (`View.GONE`) and shows `tvDiseaseName` and `tvConfidence` (`View.VISIBLE`).
   `(prediction.confidence * 100).roundToInt()` turns `0.873` into `87`.
8. **আবার স্ক্যান করুন** (`btnScanAgain`) → `finish()` → back to Home.

## 2. Screen parts (`activity_result.xml`)
| id | What | At start |
|---|---|---|
| `imgLeaf` | the photo (240dp high, `fitCenter`) | visible |
| `tvStatus` | "checking…", later the orange Not Sure / Not Rice message | visible |
| `tvDiseaseName` | disease name | `gone` |
| `tvConfidence` | "নিশ্চয়তা: 98%" | `gone` |
| `groupDetails` (`tvSymptoms`, `tvPrevention`, `tvExpert`) | symptoms, prevention, call-an-expert note | `gone` (filled in the next step) |
| `btnScanAgain` | back to Home | visible |

## 3. Inside `LeafClassifier`
`predict(bitmap)` = `getProbabilities(bitmap)` + the decision rule.
- `resizeSmoothly()`: halve the photo step by step, then make it exactly 224 × 224 (one big jump loses detail and changes the answer).
- `bitmapToInput()`: each pixel → red/green/blue (`shr 16 and 0xFF` …) → /255 → (x − mean) / std → one float array in NCHW order (all red, then all green, then all blue).
- `session.run()`: ONNX Runtime runs `agroleaf.onnx` → 7 scores.
- `softmax()`: scores → probabilities that add up to 1 (subtract the max first so `exp` never overflows).
- **Decision rule** (numbers in `ModelConfig.kt`):
  1. `not_rice` ≥ **0.9471** → `NOT_RICE`
  2. otherwise the best of the 6 rice classes < **0.57** → `NOT_SURE`
  3. otherwise → `DISEASE` (that class, with its probability)
- Result: `data class Prediction(type, classId, confidence)` with `enum class ResultType { DISEASE, NOT_SURE, NOT_RICE }`.

## 4. How to change (teacher requests)
| Request | Where | Edit |
|---|---|---|
| Show % with one decimal (87.3%) | `ResultActivity.showDisease` | `val percent = "%.1f".format(prediction.confidence * 100)` |
| Hide the photo | `activity_result.xml` | `android:visibility="gone"` on `imgLeaf` |
| Make the photo bigger | `activity_result.xml` | `android:layout_height="320dp"` on `imgLeaf` |
| Change the "Not Sure" limit (57% → 70%) | `ModelConfig.kt` | `NOT_SURE_THRESHOLD = 0.70f` |
| Show "Not Sure" in red | `ResultActivity.showMessage` | use a red colour from Nazim's `colors.xml` |
| Change any text | Nazim's `strings.xml` | e.g. `msg_not_sure` |

## 5. Test by hand
| Photo | Expected now |
|---|---|
| `model_tools/test_images/blast.jpg` (copied to the phone) | `blast`, about 97–98% |
| `leaf_smut.jpg` | orange "আমি নিশ্চিত নই…" |
| A photo of a wall or the sky | orange "আমি নিশ্চিত নই" or "এটি ধানপাতা নয়" |
| Airplane mode on | works the same (the model is on the phone) |
| Press Back while "checking…" | no crash (`isFinishing` check) |
| Laptop check: `python model_tools/check_model.py` | same class and about the same % as the phone |

> The photo buttons on Home come from Tanjil's camera/gallery work. Until that is pushed, the screen can be opened for testing by temporarily starting `ResultActivity` with a photo path (do not commit that change).
