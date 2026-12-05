# Nazim's screens, app text and colours

**Owner:** Md. Nazim Uddin
**Files:** `res/values/strings.xml` · `res/values/colors.xml` · `AboutActivity.kt` · `activity_about.xml`

---

## 1. strings.xml: all the words in the app
- Every button, title and message is one line: `<string name="btn_take_photo">📷 ছবি তুলুন</string>`.
- A layout uses it as `android:text="@string/btn_take_photo"`; Kotlin uses `getString(R.string.btn_take_photo)`.
- **Why one file?** Bangla text is in one place, easy to check, and easy to change without touching code.

**How to change**
| Request | Edit |
|---|---|
| Change a button's text | Change the text between `>` and `<` on that button's line |
| Add a new text | Add a line `<string name="new_name">লেখা</string>`, then tell the screen owner the name |
| Add my ID to the About page | Edit the `about_team` line |

## 2. colors.xml: all the colours
| Name | Colour | Used for |
|---|---|---|
| `agro_green` | `#2E7D32` | Buttons |
| `agro_green_dark` | `#1B5E20` | Titles |
| `agro_light` | `#E8F5E9` | Screen background |
| `agro_warning` | `#E65100` | "Not Sure" and warning text |
| `agro_text` | `#212121` | Normal text |

`#2E7D32` = red `2E`, green `7D`, blue `32` (hexadecimal, 00–FF each).
**How to change:** edit the hex code on one line, and every screen that uses that colour changes.

## 3. About screen (`AboutActivity` + `activity_about.xml`)
- Home's "ℹ️ অ্যাপ সম্পর্কে" button (Tanjil's code) opens it with an `Intent`.
- `AboutActivity.onCreate` only calls `setContentView(R.layout.activity_about)`.
- The layout: `ScrollView` (lets you scroll on small phones) → vertical `LinearLayout` → title + 3 paragraphs + an orange warning.
- `sp` = text size (follows the phone's font setting), `dp` = spacing (same look on every screen).

**How to change**
| Request | Edit |
|---|---|
| Bigger title | `android:textSize="28sp"` on the title |
| Add a new paragraph | Add a `TextView` with a new string from `strings.xml` |
| Remove the warning | Delete the last `TextView` |

## 4. Disease content (`assets/diseases.json`)
- Comes from our CoU AI Hackathon project. Sources: BRRI, DAE, IRRI (listed inside each entry under `sources`). **No chemical doses.**
- A list of 8 entries: the 6 model classes (`healthy, blast, brown_spot, leaf_smut, tungro, sheath_blight`) plus `not_rice` and `not_sure` (message text only; the Disease List skips them).
- **The `id` values must be exactly the model class ids** in Masum's `ModelConfig.CLASSES`.
- Fields the app uses (read by Tanjil's `DiseaseInfo.kt`):

| Field | Example |
|---|---|
| `id` | `"blast"` |
| `name.bn` / `name.en` | `"ব্লাস্ট রোগ"` / `"Rice Blast"` |
| `summary.bn` | one-sentence description |
| `symptoms[].bn` | list of symptoms |
| `prevention[].bn` | list of what to do |
| `whenToCallExpert.bn` | when to call 16123 |

**How to change**
| Request | Edit |
|---|---|
| Fix a Bangla word | Change the text inside the quotes |
| Add a symptom | In that disease's `symptoms` list, add `{ "bn": "...", "en": "..." }` with a comma before it |
| Check the file is still valid | `python -m json.tool app/src/main/assets/diseases.json` (no error = valid), or look for red marks in VS Code / Android Studio |

## 5. List card (`item_disease.xml`)
One white card per disease in Tanjil's Disease List: `tvNameBn` (20sp, bold, dark green) and `tvNameEn` (15sp). Tanjil's code makes one card per disease in a `for` loop and fills these two ids.
**How to change:** card colour → `android:background`; space between cards → `layout_marginTop`; text sizes → `textSize`.
