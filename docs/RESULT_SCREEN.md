# Result screen — AgroLeaf AI

**Owner:** Md. Masum Akondha
**Files:** `ResultActivity.kt` · `ScanService.kt` · `activity_result.xml` · `PhotoLoader.kt` · uses `LeafClassifier.kt`, `ModelConfig.kt` and Nazim's `strings.xml` / `colors.xml`
**Features:** F3 Detect · F4 Bangla name · F5 Confidence % · F6 Not Sure / Not Rice · F7 Symptoms · F8 Prevention · F9 Bangla text
**Disease text:** from the SQLite database (`DiseaseRepository`, see `docs/DATABASE.md`), which is filled from Nazim's `app/src/main/assets/diseases.json`

---

## 1. How the screen works now (step by step)
1. **Home** (`MainActivity.kt`) saves the photo and opens this screen with the photo path in `EXTRA_IMAGE_PATH`.
2. `onCreate` reads the path. No path → Toast `msg_no_photo` → `finish()`.
3. `progress` turns and `tvStatus` shows "ছবি পরীক্ষা করা হচ্ছে…" (`msg_checking`, set in the layout).
4. `runScan()` starts a **background `Thread`** (the model takes a moment; the screen must not freeze) and calls `ScanService.scan(path, save)` (section 8), then `runOnUiThread { ... }` goes back to the screen thread.
5. `if (!isFinishing && !isDestroyed)`: if the user already pressed Back, do nothing (no crash).
6. `show(outcome)` puts the photo in `imgLeaf`, shows `msg_model_error` or `msg_bad_photo` if something went wrong, and otherwise uses `when (prediction.type)`:

   | Type | What the user sees | Function |
   |---|---|---|
   | `NOT_RICE` | Orange text `msg_not_rice` ("এটি ধানপাতা নয়") | `showMessage()` |
   | `NOT_SURE` | Orange text `msg_not_sure` ("আমি নিশ্চিত নই…"); no wrong answer is shown | `showMessage()` |
   | `DISEASE` | Bangla name + English name, "নিশ্চয়তা: 98%", symptoms and prevention | `showDisease()` |

7. `showDisease()` hides `tvStatus` (`View.GONE`), then:
   - `outcome.disease` was already read by `ScanService` with `DiseaseRepository.getById(classId)`: the disease row with its symptoms, causes and prevention from the SQLite database (`docs/DATABASE.md`).
   - `tvDiseaseName` shows "ব্লাস্ট রোগ\n(Rice Blast)"-style text; `tvConfidence` shows the %: `(prediction.confidence * 100).roundToInt()` turns `0.873` into `87`.
   - `bulletList()` uses a `StringBuilder` to turn each list into lines starting with "• ", fills `tvSymptoms` and `tvPrevention`, and makes `groupDetails` visible.
   - If the id is not in the database, `getById` returns `null`, so the screen still shows the class id and %, and never crashes.
8. **আবার স্ক্যান করুন** (`btnScanAgain`) → `finish()` → back to Home.

## 2. Screen parts (`activity_result.xml`)
| id | What | At start |
|---|---|---|
| `imgLeaf` | the photo (240dp high, `fitCenter`) | visible |
| `tvStatus` | "checking…", later the orange Not Sure / Not Rice message | visible |
| `tvDiseaseName` | disease name | `gone` |
| `tvConfidence` | "নিশ্চয়তা: 98%" | `gone` |
| `groupDetails` (`tvSymptoms`, `tvPrevention`, `tvExpert`) | symptoms, prevention, call-an-expert note | `gone` (shown for a disease) |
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
- The rule itself lives in a separate function `decide(probs)` at the bottom of `LeafClassifier.kt`; `predict(bitmap)` just calls `decide(getProbabilities(bitmap))`. Keeping it apart lets it be unit-tested without a phone (section 6).
- Result: `data class Prediction(type, classId, confidence)` with `enum class ResultType { DISEASE, NOT_SURE, NOT_RICE }`.

## 4. How to change (teacher requests)
| Request | Where | Edit |
|---|---|---|
| Show % with one decimal (87.3%) | `ResultActivity.showDisease` | `"%.1f".format(prediction.confidence * 100)` instead of `ResultText.percent(...)` |
| Hide the photo | `activity_result.xml` | `android:visibility="gone"` on `imgLeaf` |
| Make the photo bigger | `activity_result.xml` | `android:layout_height="320dp"` on `imgLeaf` |
| Change the "Not Sure" limit (57% → 70%) | `ModelConfig.kt` | `NOT_SURE_THRESHOLD = 0.70f` |
| Show "Not Sure" in red | `ResultActivity.showMessage` | use a red colour from Nazim's `colors.xml` |
| Change any text | Nazim's `strings.xml` | e.g. `msg_not_sure` |
| Change a disease's symptoms or prevention | Nazim's `assets/diseases.json` | edit the `bn` line, then raise `DB_VERSION` in `AgroDatabase.kt` (see `docs/DATABASE.md`) |
| Also show the causes | `ResultActivity.showDisease` | `bulletList(disease.causes.map { it.bn })` into a new TextView |
| Show English instead of Bangla | `ResultActivity.showDisease` | `.map { it.en }` instead of `.map { it.bn }` |

## 5. Test by hand
| Photo | Expected now |
|---|---|
| `model_tools/test_images/blast.jpg` (copied to the phone) | Bangla blast name, about 97–98%, symptoms and prevention as bullet lists |
| `leaf_smut.jpg` | orange "আমি নিশ্চিত নই…" |
| A photo of a wall or the sky | orange "আমি নিশ্চিত নই" or "এটি ধানপাতা নয়" |
| Airplane mode on | works the same (the model is on the phone) |
| Press Back while "checking…" | no crash (`isFinishing` check) |
| Laptop check: `python model_tools/check_model.py` | same class and about the same % as the phone |

## 6. Automatic tests of the decision rule (unit tests)
**File:** `app/src/test/java/com/eu/agroleaf/DecisionRuleTest.kt` (JUnit 4.13.2, `testImplementation` in `app/build.gradle.kts`).
They give `decide()` made-up probabilities, so they run on the laptop in under a second, with no phone and no model.

Run: Android Studio → right-click `DecisionRuleTest` → **Run**, or in a terminal `gradlew testDebugUnitTest`.

| Test | Probabilities given | Expected |
|---|---|---|
| `clearDisease_isShown` | blast 0.97 | DISEASE, `blast`, 0.97 |
| `healthyLeaf_isShownAsResult` | healthy 0.90 | DISEASE, `healthy` |
| `lowConfidence_isNotSure` | leaf_smut 0.40, brown_spot 0.35 | NOT_SURE |
| `exactlyAtNotSureLimit_isShown` | tungro 0.57 | DISEASE (0.57 is enough) |
| `justBelowNotSureLimit_isNotSure` | tungro 0.569 | NOT_SURE |
| `veryHighNotRice_isNotRice` | not_rice 0.98 | NOT_RICE |
| `exactlyAtNotRiceLimit_isNotRice` | not_rice 0.9471 | NOT_RICE |
| `notRiceBelowLimit_fallsToRiceClasses` | not_rice 0.90, sheath_blight 0.10 | NOT_SURE (not_rice is never shown as a disease) |
| `tie_choosesFirstClass` | blast 0.5, brown_spot 0.5 | `blast` (first in `CLASSES`) |
| `everyRiceClass_canBeShown` | each rice class 0.95 in turn | DISEASE with that class |

**Result (18 Dec 2026):** 10 tests, 0 failures.

**Why this matters:** if someone changes a limit in `ModelConfig.kt` or edits `decide()`, these tests show at once which behaviour changed. The two "exactly at the limit" tests prove that `>=` / `<` are on the right side.

## 7. Opening the photo: `PhotoLoader.kt`
The robustness test (`docs/AI_MODEL.md` section 9) found that a **sideways leaf changes the answer**, and a full-size camera photo (12 MP ≈ 48 MB in memory) can crash a cheap phone. `PhotoLoader.load(path)` fixes both:

1. **Read only the size** (`inJustDecodeBounds = true`): no pixels yet, almost no memory.
2. **Read the pixels smaller** with `inSampleSize = sampleSize(width, height, 512)`: keep halving while the shorter side stays ≥ 512. A 4000 × 3000 photo is read at 1000 × 750 (16× less memory). The model only needs 224 × 224, and the robustness test showed small photos keep the same answer.
3. **Turn it upright**: `ExifInterface` gives the camera's orientation number (6 = 90°, 3 = 180°, 8 = 270°), `degreesFor()` turns it into degrees, and a `Matrix` with `postRotate` turns the bitmap. No EXIF (e.g. a screenshot) → kept as it is.

Unit tests: `app/src/test/java/com/eu/agroleaf/PhotoLoaderTest.kt`

| Test | Checks |
|---|---|
| `phoneCameraPhoto_isReadAtAQuarter` | 4000 × 3000 → sample 4 |
| `sidewaysPhoto_givesTheSameSize` | 3000 × 4000 → sample 4 |
| `smallPhoto_isNotShrunk` | 640 × 480 and 300 × 300 → sample 1 |
| `exactlyTwiceTheLimit_isHalved` | 1024 × 1024 → sample 2 |
| `shrunkPhoto_neverGoesBelowTheLimit` | 8 sizes from 512 to 6000: shorter side always ≥ 512 |
| `exifOrientation_givesDegrees` | 1→0, 6→90, 3→180, 8→270, unknown→0 |

| Teacher asks | Where | Edit |
|---|---|---|
| Read photos even smaller / bigger | `PhotoLoader.kt` | `MIN_SIDE = 256` / `1024` |
| Show the photo exactly as saved (no turning) | `PhotoLoader.load` | remove step 3 |

**Phone check (Day 5):** take a photo with the phone held sideways → it must appear upright on the Result screen.

## 8. From the photo to the result (whole flow)
**Home (`MainActivity.kt`)**
- "ছবি তুলুন" (F1): `ImageUtils.cameraFile()` gives the file `cache/camera/camera.jpg`, and `FileProvider` gives the camera app permission to write the photo into it.
- "গ্যালারি থেকে ছবি দিন" (F2): the gallery gives a `content://` address; `ImageUtils.copyFromUri()` copies the photo into a normal file on a background thread (at most 40 MB).
- `openIfPhoto(path)` refuses unreadable, very large (over 100 MP) or very thin photos, then opens `ResultActivity` with the file path.

**`ScanService.scan()`** (called on the background thread)
1. Reads the photo. Unreadable or smaller than 100 px (`MIN_ACCEPTED_SIDE`) → "ask for another photo".
2. Runs the model and the decision rule.
3. Reads the disease text from the database.
4. Saves only clear results. If saving fails, the result is still shown.

**Disease information (F12):** `DiseaseListActivity` lists every disease from the database; tapping one opens `DiseaseDetailActivity` with its description, symptoms, causes and prevention.
