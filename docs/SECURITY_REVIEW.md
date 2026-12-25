# Security review (checkpoint 12)

Scope: the Android app on branch `tanjil74432/work` (manifest, file sharing, stored data, secrets).
Method: read the manifest and code, `git grep` for secrets, lint results. Not a penetration test.

## Findings

| # | Area | Finding | Action |
|---|---|---|---|
| 1 | Permissions / network | The app's **own** manifest declares no permissions. The **merged** (built) manifest does contain `INTERNET` and `ACCESS_NETWORK_STATE`, plus a `ai.onnxruntime.TelemetryInitializer` provider: all three come from the `onnxruntime-android:1.32.0` library, not from our code. Our code makes no network calls (no networking code in the repo), and the model runs on the phone, but this review did **not** check what ONNX Runtime's telemetry component does, so "no data leaves the device" is **not** claimed. | Open. Recommended next step: add `tools:node="remove"` for both permissions in our manifest, then confirm on a real phone that the model still runs and re-read the merged manifest. Not done here because it cannot be tested without a device. |
| 2 | Exported components | `MainActivity` is the only exported activity (launcher). The other activities have no intent-filter, so they are not exported. The FileProvider has `exported=false`. The merged manifest also has AndroidX's `ProfileInstallReceiver` exported, but it requires the signature-level `DUMP` permission (shell/system callers only). | None needed. |
| 3 | FileProvider | Shares only `cache/camera/` (`file_paths.xml`), `grantUriPermissions=true`, not exported. Gallery copies live in `cache/gallery/` and are not shared. A unit test (`fileProviderPaths_matchCameraFolder`) fails if the folder name and the share rule drift apart. | Done in CP03. (The Day 2 file in `Tanjil_Tasks.rar` shared the whole cache with `path="."`; that version was not used.) |
| 4 | Backups | `allowBackup="true"` with only the empty template rules (`backup_rules.xml`, `data_extraction_rules.xml`, not even referenced) meant the scan-history database and the saved field photos were copied to the user's cloud backup. | **Fixed in this checkpoint:** `allowBackup="false"`. Trade-offs: no cloud restore and no device-to-device transfer of scan history. It does not protect a rooted phone or a debuggable build (debug builds are `debuggable`). To restore later, re-enable it and write real include/exclude rules. |
| 5 | Untrusted input | Gallery file: name reduced to a bare file name, size capped at 40 MB, copied off the UI thread, decoded only if it has a sane size (<= 100 MP, <= 10:1). Bad files give the normal "photo not found" message. | Fixed in CP03/05/09. |
| 6 | Secrets | `git grep` for key/secret/password/token patterns in tracked text files found nothing. `local.properties` is git-ignored. No keystore, `.env` or `.apk` is tracked. | None needed. |
| 7 | SQL | `DiseaseRepository` and `ScanRepository` use bound parameters (`?`). No string-built queries with user input were found in the reviewed repository code. | None needed. |
| 8 | Release build | `buildTypes` has no release config: no code shrinking, no signing config in the repo. | Open. Needed before a public release; a signing key must never be committed. |
| 9 | Crash on corrupt data | `ResultActivity` (Masum) reads the disease database outside `try/catch`. The data file is app-owned, so this is a robustness issue, not an attack path. `DiseasesJsonTest` guards the file. | Open, reported to the owner in `docs/LINT_BASELINE.md`. |
| 10 | Dependencies | ONNX Runtime 1.32.0, AppCompat 1.7.1. Not scanned against a vulnerability database in this session (no network scanner available). | Open: run `dependencyCheck` or GitHub's dependency alerts. |

## Verification

Build and unit tests pass after the manifest change. The backup change was not exercised on a
device (`adb backup` / `bmgr` not run).
