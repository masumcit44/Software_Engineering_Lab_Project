# Local database — AgroLeaf AI

**Owner:** Md. Masum Akondha (proposal section 7: database developer)
**Files:** `app/src/main/java/com/eu/agroleaf/data/` → `AgroDatabase.kt` · `DiseaseRepository.kt` · `ScanRepository.kt` · `Models.kt` · plus `ImageStore.kt`, `ResultText.kt`
**Laptop check:** `python model_tools/db_check.py`

The proposal (section 4) asks for a small SQLite database on the phone. It stores disease information and, later, the saved scan results. No internet and no extra library are needed: Android has SQLite built in (`SQLiteOpenHelper`).

---

## 1. Tables (same as the E-R diagram)

| Table | Columns | Filled by |
|---|---|---|
| `disease` | `disease_id` (PK, e.g. `blast`), `name_en`, `name_bn`, `about_en`, `about_bn`, `severity`, `call_expert_bn` | `diseases.json`, once |
| `symptom` | `symptom_id` (PK), `disease_id` (FK), `symptom_en`, `symptom_bn` | `diseases.json`, once |
| `solution` | `solution_id` (PK), `disease_id` (FK), `solution_type` (`cause` / `prevention`), `solution_en`, `solution_bn` | `diseases.json`, once |
| `scan_result` | `scan_id` (PK), `disease_id` (FK), `image_path`, `confidence_score`, `scan_date`, `scan_time` | the app, after a clear result (section 5) |

Relationships: one disease → many symptoms, many solutions, many saved scans (all one-to-many).

`disease_id` is the **same id the AI model uses** (`ModelConfig.CLASSES`), so a prediction finds its disease row directly. `severity` and `call_expert_bn` were added beyond the E-R diagram because Nazim's `diseases.json` has them and the screens can show them.

## 2. How it works
1. The first time any screen asks for the database, `AgroDatabase.get(context)` creates `agroleaf.db` and calls `onCreate`.
2. `onCreate` runs the 4 `CREATE TABLE` statements, then `seedDiseases()` reads `assets/diseases.json` and inserts every disease with its symptoms, causes and prevention tips. `not_rice` and `not_sure` in the JSON are messages, not diseases, so they are skipped.
3. `onConfigure` turns on foreign keys, so the database refuses a scan whose `disease_id` is not in `disease`.
4. `AgroDatabase` is a **singleton** (`@Volatile` + `synchronized`): the whole app shares one database object.
5. `DiseaseRepository` is the only class screens use:
   - `getAll()`: every disease for the Disease Information list (healthy last).
   - `getById("blast")`: one disease with its symptoms, causes and prevention, or `null`.
6. The Result screen now calls `DiseaseRepository(this).getById(prediction.classId)` instead of reading the JSON file itself.

## 3. Laptop check (`model_tools/db_check.py`)
It takes the `CREATE TABLE` text straight out of `AgroDatabase.kt`, fills it from `diseases.json` the same way, and checks that every model class has a disease row and that the foreign key works.

Result (20 Dec 2026):

| disease | symptoms | causes | prevention |
|---|---|---|---|
| blast | 2 | 1 | 3 |
| brown_spot | 2 | 1 | 3 |
| healthy | 2 | 1 | 2 |
| leaf_smut | 2 | 1 | 2 |
| sheath_blight | 2 | 1 | 3 |
| tungro | 2 | 1 | 3 |

Foreign key OK: a scan with an unknown disease is refused. **Database check passed.**

## 4. How to change (teacher requests)
| Request | Where | Edit |
|---|---|---|
| Change a symptom or tip | `assets/diseases.json` | edit the text, then raise `DB_VERSION` to 2 in `AgroDatabase.kt` (the tables are rebuilt) or uninstall the app once |
| Add a column (e.g. `name_scientific`) | `AgroDatabase.onCreate` + `seedDiseases` + `Disease` in `Models.kt` | add it in all three, raise `DB_VERSION` |
| Show diseases in A–Z order | `DiseaseRepository.getAll` | `ORDER BY name_en` |
| See the real database on the phone | Android Studio → **View → Tool Windows → App Inspection → Database Inspector** | open `agroleaf.db` while the app runs |

## 5. Saving scan results (F10)
After the model answers, `ResultActivity.saveResult()` runs on the same background thread:

1. `ResultText.shouldSave(prediction)`: only `DISEASE` results are saved (this includes "healthy"). **"Not Sure" and "Not Rice" are never saved**, so every saved scan has a disease (proposal 4.3).
2. The disease must exist in the `disease` table (otherwise the foreign key would refuse it anyway).
3. `ImageStore.keepForHistory()` copies the photo into the app's private folder `files/scans/scan_<time>.jpg`. Only this **path** goes into the database, not the picture itself.
4. `ScanRepository.save(diseaseId, imagePath, confidence)` inserts a `scan_result` row with today's `scan_date` (`2026-12-23`) and `scan_time` (`14:05`).
5. The Result screen shows "✔ ফলাফল আগের স্ক্যানে সংরক্ষিত হয়েছে" (`tvSaved`).
6. It saves only the first time the screen opens (`savedInstanceState == null`), so turning the phone does not save the same scan twice. If saving fails, the result is still shown.

`ScanRepository` also has what the Scan History screen (F11) needs:

| Function | Does |
|---|---|
| `getAll()` | every saved scan with its disease name, **newest first** (`ORDER BY scan_id DESC`) |
| `getById(id)` | one scan, or `null` |
| `count()` | how many scans |
| `delete(id)` | deletes the row **and** its photo file |
| `deleteAll()` | deletes every scan and photo |

Unit tests: `app/src/test/java/com/eu/agroleaf/ResultTextTest.kt` (5 tests: % rounding, bullet list, only clear results saved, decide() → save rule end to end).

Check on the phone: scan `blast.jpg` → "saved" note appears; then App Inspection → Database Inspector → `scan_result` has one new row. Scan a wall photo → no "saved" note, no new row.

## 6. Scan History screens (F11)
**Files:** `HistoryActivity.kt` + `activity_history.xml` (list) · `item_scan.xml` (one row) · `HistoryDetailActivity.kt` + `activity_history_detail.xml` (one scan) · `drawable/rounded_button.xml`, `drawable/history_divider.xml`

**List (`HistoryActivity`)**
1. `onResume()` calls `loadScans()` every time the screen is shown, so a scan deleted in the detail screen disappears from the list.
2. A background `Thread` runs `ScanRepository.getAll()` (newest first) and reads a small copy of each photo: `PhotoLoader.load(path, PhotoLoader.THUMB_SIDE)`.
3. `showScans()` uses a `for` loop to add one `item_scan.xml` row per scan to `listHistory`. No scans: it shows `tvEmpty` and hides the "delete all" button.
4. Tapping a row sends the `scan_id` to the detail screen with `EXTRA_SCAN_ID`.
5. "সব মুছে ফেলুন" asks first (`AlertDialog`), then calls `deleteAll()`.

**Detail (`HistoryDetailActivity`)**
1. Reads the scan with `getById(scanId)`. If it is `null`: a short message, and the screen closes.
2. Shows the photo, the disease name in Bangla and English, the confidence %, the date and the time.
3. `btnOpenDisease` opens `DiseaseDetailActivity` with the disease id. `btnDelete` asks first, then deletes the row and its photo.

**How to change**

| Request | Where | Edit |
|---|---|---|
| Oldest scan first | `ScanRepository.getAll` | `DESC` → `ASC` |
| Bigger photos in the list | `item_scan.xml` | `imgThumb` width and height |
| Line between rows | `drawable/history_divider.xml` | height or colour |

**Checked on the laptop:** the app builds, the unit tests pass, and `db_check.py` runs the app's own history query and finds the newest scan first. The screens have not been run on a phone yet.

## 7. Opening the history from Home
The Home screen has a "🕘 আগের স্ক্যান" button (`btnHistory` in `activity_main.xml`). In `MainActivity.kt` its click listener makes an `Intent` for `HistoryActivity` and calls `startActivity`. Back returns to Home.

The rest of Home is still the temporary screen. When the real Home screen replaces it, keep `btnHistory` and its click listener.

**How to change:** the button text is `btn_history` in `strings.xml`; its colours are `home_history` and `home_history_text` in `colors.xml`.

## 8. Next step
Taking or choosing a photo on Home (F1, F2). Until then no new scan can be made from the app, so the history shows "এখনো কোনো স্ক্যান নেই".
