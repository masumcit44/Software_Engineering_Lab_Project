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
