# App screens (Tanjil)

Screens owned by Tanjil: Home, Camera and Gallery, Disease List.
Every screen = one `.kt` file (the logic) + one `.xml` file (the look).
All text comes from `strings.xml` and all colours from `colors.xml` (Nazim's files).

## Home

**Files:** `MainActivity.kt`, `res/layout/activity_main.xml`

**What it does:** shows the title, a subtitle and 4 buttons.

| Button (id) | What it does | Handled by |
|---|---|---|
| `btnTakePhoto` | Shows a "coming soon" message for now (camera comes on Day 2) | `showComingSoon()` |
| `btnUploadPhoto` | Shows a "coming soon" message for now (gallery comes on Day 2) | `showComingSoon()` |
| `btnDiseaseInfo` | Opens the Disease List screen | `openScreen(DiseaseListActivity::class.java)` |
| `btnAbout` | Opens the About screen | `openScreen(AboutActivity::class.java)` |

**How it works:**
1. `onCreate` loads `activity_main.xml` with `setContentView`.
2. `setupButtons()` finds each button with `findViewById` and gives it a `setOnClickListener`.
3. To open another screen, `openScreen()` makes an `Intent` and calls `startActivity`.

**Other files that make Home work:**
- `AndroidManifest.xml` lists every screen. A screen not listed there crashes the app. `screenOrientation="portrait"` stops the screen from rotating.
- `app/build.gradle.kts` has the `onnxruntime-android` line. It downloads the library that runs the model on the phone.

### How to change
- **Change a button's text:** edit its string in `strings.xml` (Nazim's file). Ask Nazim.
- **Change the order of the buttons:** in `activity_main.xml`, move the `<Button>` block up or down.
- **Add a new button:** copy one `<Button>` block in `activity_main.xml`, give it a new `android:id` (for example `btnHelp`) and a new `@string`. In `MainActivity.kt`, add a `findViewById` line and a `setOnClickListener` in `setupButtons()`. Add the new string to `strings.xml` (ask Nazim).

## Camera and Gallery

TODO (Day 2)

## Disease List

TODO (Day 3)
