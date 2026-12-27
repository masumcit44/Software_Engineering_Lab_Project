# Lint baseline (checkpoint 11)

Command: `.\gradlew.bat lintDebug` (JDK 17, SDK 37.1). Result on branch `tanjil74432/work`:
**0 errors, 60 warnings.** The build is green. Report: `app/build/reports/lint-results-debug.html` (not committed).

This is a triage, not a clean-up: most warnings sit in files owned by Masum or Nazim, which this
branch does not edit. Owner = the main author of the file (some files have several authors).

| Rule | Count | Where | Owner | Verdict |
|---|---|---|---|---|
| SetTextI18n | 16 | HistoryActivity, HistoryDetailActivity, ResultActivity (text built with `+`) | Masum | Not edited. Works today; only a problem if more languages are added. |
| LockedOrientationActivity / DiscouragedApi | 14 | AndroidManifest (portrait lock on every screen) | team decision | Intentional (phone-only app, portrait). Android 16 may ignore the lock on large screens. |
| GradleDependency / NewerVersionAvailable / UseTomlInstead | 11 | build.gradle.kts, libs.versions.toml | shared | Not changed. Flagged: appcompat 1.7.1 (1.8.0 exists), the catalog's stale appcompat 1.6.1 / core-ktx 1.10.1 / androidx-test junit / espresso / material, Tanjil's test-only `org.json` (newer exists), and 4 "use the version catalog" hints. Upgrading AppCompat needs a device test. The catalog is used only for the Android Gradle Plugin version (root `build.gradle.kts`); the app writes its dependencies directly in `app/build.gradle.kts`, so the catalog's library entries are unused and out of date. |
| Overdraw | 5 | main, disease list, about, result, item_disease | Tanjil + others | Cosmetic (each layout paints a background on top of the theme's). Removing the layouts' own backgrounds and moving the colour to the window would fix it, but the window colour is the same as Masum's History cards (agro_light on agro_light), so it was deliberately not done. |
| UnusedResources | 5 | `msg_coming_soon` (no longer used since camera/gallery work), `label_summary`, `black`, `backup_rules.xml`, `data_extraction_rules.xml` | Nazim / template | Strings left in place (Nazim's file). The two XML files are not referenced by the manifest: `allowBackup="true"` with no rules means the scan-history database and saved photos go into Android backups. Handled in the security checkpoint (CP12). |
| ExifInterface | 2 | PhotoLoader | Masum | Works on minSdk 24. Optional switch to `androidx.exifinterface`. |
| UseKtx | 2 | LeafClassifier | Masum | Style only. |
| HardcodedText | 1 | activity_disease_detail.xml (placeholder text) | Nazim | Placeholder screen, still to be built by Nazim. |
| RtlSymmetry | 1 | item_scan.xml | Masum | Bangla and English are left-to-right. Harmless. |
| OldTargetApi | 1 | targetSdk 34 | team decision | Deliberate: 35+ forces edge-to-edge and changes the status bar (comment in build.gradle.kts). |
| ChromeOsAbiSupport | 1 | build.gradle.kts | Tanjil | Intentional: only ARM libraries are shipped to keep the APK at about 77 MB. |
| StaticFieldLeak | 1 | AgroDatabase | Masum | False alarm: it stores `applicationContext`, not an Activity. |

Nothing here blocks a release. Items worth doing later, in this order:
1. Masum: put the two `getById` calls in `ResultActivity` inside `try/catch` (a corrupt `diseases.json` would crash the Result screen; `DiseasesJsonTest` guards the file in the meantime).
2. Nazim: build the real Disease Detail screen (it is still the "DiseaseDetailActivity" placeholder).
3. Team: decide on the dependency upgrades with a phone at hand.
