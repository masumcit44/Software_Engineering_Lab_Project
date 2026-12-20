# Local database — AgroLeaf AI

**Owner:** Md. Masum Akondha (proposal section 7: database developer)
**Files:** `app/src/main/java/com/eu/agroleaf/data/` → `AgroDatabase.kt` · `DiseaseRepository.kt` · `Models.kt`
**Laptop check:** `python model_tools/db_check.py`

The proposal (section 4) asks for a small SQLite database on the phone. It stores disease information and, later, the saved scan results. No internet and no extra library are needed: Android has SQLite built in (`SQLiteOpenHelper`).

---

## 1. Tables (same as the E-R diagram)

| Table | Columns | Filled by |
|---|---|---|
| `disease` | `disease_id` (PK, e.g. `blast`), `name_en`, `name_bn`, `about_en`, `about_bn`, `severity`, `call_expert_bn` | `diseases.json`, once |
| `symptom` | `symptom_id` (PK), `disease_id` (FK), `symptom_en`, `symptom_bn` | `diseases.json`, once |
| `solution` | `solution_id` (PK), `disease_id` (FK), `solution_type` (`cause` / `prevention`), `solution_en`, `solution_bn` | `diseases.json`, once |
| `scan_result` | `scan_id` (PK), `disease_id` (FK), `image_path`, `confidence_score`, `scan_date`, `scan_time` | the app, after a clear result (next step) |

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

## 5. Next step
Save each clear result into `scan_result` (photo copied into the app's own folder, only its path stored) and show the Scan History list (features F10 and F11).
