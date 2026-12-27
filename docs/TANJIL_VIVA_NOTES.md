# Viva notes (Tanjil): questions madam may ask, and short answers

Adapted to the code that is really on branch `tanjil74432/work`. Where a part belongs to Masum or
Nazim it says so: explain how it fits in, but say whose it is.

| Question | Short answer | Show this |
|---|---|---|
| What is an Activity? | One screen = one Kotlin class + one XML layout. `onCreate` runs when it opens; `setContentView` shows the layout. | `MainActivity.kt` |
| How does a button open another screen? | `setOnClickListener` -> `Intent(this, X::class.java)` -> `startActivity(intent)`. | `MainActivity.onCreate` |
| How do you send data to another screen? | `intent.putExtra(KEY, value)`; the other screen reads `intent.getStringExtra(KEY)`. Keys are constants: `EXTRA_IMAGE_PATH`, `EXTRA_DISEASE_ID`. | `openIfPhoto()`, `addCard()` |
| How does the camera work? | We ask the phone's camera app to take the photo (`TakePicture`). It saves into our cache file through a FileProvider address, so no camera permission is needed. The FileProvider shares only the `cache/camera/` folder. | `startCamera()`, `file_paths.xml`, manifest `<provider>` |
| Gallery? | `GetContent("image/*")` gives the photo's Uri. A background thread copies it to a file (`copyFromUri`, max 40 MB) and then the Result screen opens. | `pickPhoto`, `ImageUtils.copyFromUri` |
| Why a background thread for the gallery copy? | A big or cloud photo can take seconds; on the screen thread the app would freeze (ANR). The reviewer found this. | `pickPhoto` |
| Why make big photos smaller? | A 12 MP photo needs ~48 MB of memory; the model needs 224x224. `inSampleSize` reads it smaller by a power of two (2, 4, 8 ...) so the shorter side stays at least 512 px. **Masum's `PhotoLoader`** does this, we reuse it. | `PhotoLoader.sampleSize()` |
| Why are some photos sideways? | The phone writes "rotate 90 degrees" in the JPEG's EXIF data; `PhotoLoader` reads it and turns the Bitmap. | `PhotoLoader.load()` |
| What photos do we refuse? | Unreadable files, more than 100 MP, or a shape more than 10:1. Same message as "no photo". | `ImageUtils.isSaneSize()` |
| Where does disease text come from? | `assets/diseases.json` (Nazim's content), copied into SQLite once by Masum's `AgroDatabase`. The list reads it with `DiseaseRepository.getAll()`. | `DiseaseListActivity` |
| Why not RecyclerView? | Only 6 cards. A `for` loop + `inflate` + `addView` is simpler to read and explain. | `DiseaseListActivity.addCard` |
| Why skip `not_rice` / `not_sure` in the list? | They are messages for the Result screen, not diseases. The database leaves them out, and `DiseaseCards.visible()` checks again. | `DiseaseCards.kt` |
| What if the disease data is broken? | The list catches the error and shows "no info" text, no crash. `DiseasesJsonTest` also checks the file on every test run. (Known gap: Masum's Result screen does not catch it yet.) | `DiseaseListActivity`, `DiseasesJsonTest` |
| What is `themes.xml`? | The app-wide look: green top bar and status bar, and the `AgroButton` style for the green Home buttons. We did not set a window background, because Masum's History cards are the same light green and would disappear. | `themes.xml` |
| Where do the screen titles come from? | `android:label` of each activity in the manifest, pointing at existing Bangla strings. | `AndroidManifest.xml` |
| Why is everything portrait? | Team decision: `android:screenOrientation="portrait"` keeps the layouts simple for a phone-only app. Lint notes that Android 16 may ignore the lock on large screens (`docs/LINT_BASELINE.md`). | `AndroidManifest.xml` |
| Why is the APK about 126 MB? | Model + ONNX Runtime native libraries. `abiFilters` keeps the two ARM types (phones) and x86_64 (the emulator); without it the APK was 162 MB (measured). With ARM only it is about 77 MB, but then an x86_64 emulator cannot install it. | `app/build.gradle.kts` |
| Why `allowBackup="false"`? | Scan history holds field photos; by default they would go to the cloud backup. Trade-off: no restore on a new phone. | `AndroidManifest.xml`, `docs/SECURITY_REVIEW.md` |
| Does the app use the internet? | Our code does not, and the model runs on the phone. But the ONNX Runtime library adds INTERNET permission and a telemetry component to the built app; we did not check what it sends. Open item. | `docs/SECURITY_REVIEW.md` finding 1 |
| What does Gradle do? | Downloads libraries (AppCompat, ONNX Runtime) and builds the APK. | `app/build.gradle.kts` |
| How is it tested? | 43 JUnit tests on the laptop (`gradlew testDebugUnitTest`) + Android lint (0 errors). Camera, gallery and screens were **not** tested on a phone yet. | `app/src/test` |

## Live changes to practise (each under 2 minutes; undo with `git checkout -- <file>`, do not commit)
Recipes 4 and 5 make a unit test fail on purpose (`normalDiseases_areKeptInOrder`, the `isSaneSize` limit test). That is expected; revert afterwards.
1. Add a 6th Home button -> copy a Button in `activity_main.xml` + one line in `onCreate`.
2. All green Home buttons bigger text -> `themes.xml` -> `AgroButton` -> `textSize`.
3. Top bar colour -> `themes.xml` -> `colorPrimary` (or Nazim's `colors.xml`).
4. Hide "healthy" from the list -> add `&& it.id != "healthy"` in `DiseaseCards.visible`.
5. Allow bigger photos -> `ImageUtils.MAX_PIXELS` (and `MAX_PHOTO_BYTES` for gallery files).

## Fixes from the mock viva
No mock viva has taken place yet, so nothing is recorded here. Add rows after it.

| What madam / the team found | What I changed | File |
|---|---|---|
| _(none yet)_ | | |

## Changes made on this branch after code review (real, from the review log)
| Review finding | Change |
|---|---|
| Gallery copy blocked the screen thread | Copy now runs on a background thread (`pickPhoto`) |
| Gallery file names clashed and piled up | Unique names, `safeName`, old copies deleted after 1 hour |
| Gallery picker missing on some phones would crash | `startGallery` catches `ActivityNotFoundException` |
| Photo finishing while Home was in the background was dropped | Held in `pendingPhoto`, opened in `onResume` |
| Window background hid Masum's History cards | Removed `windowBackground` from the theme |
| Security doc claimed "no permissions" | Rewritten: ONNX Runtime merges INTERNET + telemetry into the built app |
