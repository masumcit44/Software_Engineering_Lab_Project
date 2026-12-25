# PROJECT_PROGRESS

## Project information
- Project: AgroLeaf AI (Android, Kotlin, ONNX Runtime)
- Repository: https://github.com/masumcit44/Software_Engineering_Lab_Project
- Working branch: `tanjil74432/work` (created from `origin/main` @ 6dce07a; upstream deliberately unset, `push.default=nothing`)
- Git identity: Tanjil Shaiket <tanjilshaiket74432@gmail.com>; no AI trailers
- Audit date: 2026-12-26

## Initial audit (status: done)
- Baseline on `main` @ 6dce07a: `testDebugUnitTest` + `assembleDebug` BUILD SUCCESSFUL (JDK 17, SDK 37.1, Gradle 9.9.3).
- `Tanjil_Tasks.rar` Day 2-7 are NOT on `main`. Only the Day 1 skeleton exists.
- Do not copy archive files over `main`: archive `MainActivity.kt` drops Masum's History button (F11); archive `build.gradle.kts` drops `testImplementation junit`. Changes must be merged by hand.
- Archive `ImageUtils.kt` (Day 2/5) overlaps Masum's `PhotoLoader.kt`/`ImageStore.kt` (EXIF + downscale). Reuse theirs; add only what is missing.
- Archive `DiseaseInfo.kt` overlaps Masum's `data/DiseaseRepository.kt` (SQLite). Day 3/5 needs reconciling, not duplicating.
- Archive `strings.xml`-dependent keys (e.g. `msg_no_photo`, `btn_take_photo`) must be checked against Nazim's current `strings.xml`.

## Issues
| Sev | Issue | Status |
|---|---|---|
| High | Archive files would regress teammates' work if copied | open, handled by manual merge |
| Medium | Duplicate image/disease loaders (ImageUtils vs PhotoLoader/ImageStore, DiseaseInfo vs DiseaseRepository) | fixed: archive copies not used; PhotoLoader and DiseaseRepository reused |
| Medium | Home screen still the Day-1 placeholder look (btnHistory only) | fixed CP02 |
| Low | No version 1.0, BUILD_AND_RELEASE.md, viva notes | fixed CP13-15 |

## Roadmap v2 (10 h target, 16 checkpoints, intervals ~30/40/50 min; a checkpoint with no real verified change is reported as skipped, never padded)
| # | Milestone | Status |
|---|---|---|
| 01 | Audit + this progress file (docs only) | done a201dd5 |
| 02 | Day 1 c2: real Home screen, keep History button | done 9452506 |
| 03 | Day 2: camera + gallery launchers, FileProvider, file_paths.xml | done bed99f1 |
| 04 | Day 2: ImageUtils unit tests (copy limit, cleanup, camera folder) | done e8190f8 |
| 05 | Day 3: disease list uses existing DiseaseRepository/diseases.json (+ review fixes for 02-05) | done f02319f |
| 06 | Day 3: disease card safety filter + tests; pending-gallery-photo lifecycle fix | done 14206c2 |
| 07 | Day 4: theme, button style, screen titles | done 0691b30 |
| 08 | Day 4: abiFilters smaller APK, verify build | done e873d6a |
| 09 | Day 5: big photo / odd-shape refusal (isSaneSize); EXIF + downscale already in Masum PhotoLoader (7 tests) | done 58eb8a3 |
| 10 | Day 5: diseases.json validation tests (guards broken JSON); Disease List already survives DB errors | done 05039b2 |
| 11 | Lint run + triage doc (0 errors, 60 warnings, none blocking) | done 501ada5 |
| 12 | Security review doc + allowBackup=false | done 7b5590a |
| 13 | Day 6: version 1.0 (versionCode 2) | done 64e61fa |
| 14 | Day 6: docs/BUILD_AND_RELEASE.md (no GitHub Release made) | done 5d692d6 |
| 15 | Day 7: docs/TANJIL_VIVA_NOTES.md (mock-viva table left empty: no viva held) | done 44e9bed |
| 16 | Final audit, docs sync, full test + build | done (this commit; see `git log`) |

Execution: in-session only. No background automation (not available / not approved).
## GitHub progress
| CP | Time | Milestone | Hash | Push | Tests |
|---|---|---|---|---|---|
| 01 | 2026-12-26 | audit doc | a201dd5 | ok to origin/tanjil74432/work | baseline testDebugUnitTest+assembleDebug OK |
| 02 | 2026-12-26 | Home screen | 9452506 | ok | testDebugUnitTest+assembleDebug OK |
| 03 | 2026-12-26 | camera + gallery, FileProvider scoped to cache/camera, ImageUtils | bed99f1 | ok | testDebugUnitTest+assembleDebug OK; no on-device test yet |
| 04 | 2026-12-26 | ImageUtils unit tests (4 new; 26 total pass) | e8190f8 | ok | testDebugUnitTest OK |
| 05 | 2026-12-26 | disease list on DiseaseRepository; review fixes: gallery copy off main thread, unique names + cleanup, picker guard, inline empty message, 4 more tests (30 total) | f02319f | ok | testDebugUnitTest+assembleDebug OK; independent reviewer: CHANGES REQUESTED then APPROVE (minor "result dropped if app backgrounded" was fixed in CP06) |
| 06 | 2026-12-26 | DiseaseCards filter (6 tests, 36 total); gallery photo held until Home resumes; stale pending cleared on new launch | 14206c2 | ok | testDebugUnitTest+assembleDebug OK; reviewer APPROVE (open minor: pending photo lost on process death) |
| 07 | 2026-12-26 | green theme, AgroButton style, per-screen titles; windowBackground dropped after review (would hide History cards) | 0691b30 | ok | testDebugUnitTest+assembleDebug OK; reviewer CHANGES REQUESTED then APPROVE |
| 08 | 2026-12-26 | abiFilters arm64-v8a+armeabi-v7a: debug APK 162.2 MB -> 77.5 MB (measured) | e873d6a | ok | testDebugUnitTest+assembleDebug OK; reviewer APPROVE (note: x86 emulators can no longer install it) |
| 09 | 2026-12-26 | isSaneSize: refuse >100 MP, >10:1, zero/negative sizes (2 tests; 38 total) | 58eb8a3 | ok | testDebugUnitTest+assembleDebug OK; reviewer APPROVE |
| 10 | 2026-12-26 | DiseasesJsonTest (5 tests; 43 total) + test-only org.json dependency | 05039b2 | ok | testDebugUnitTest+assembleDebug OK; reviewer APPROVE |
| 11 | 2026-12-26 | lintDebug: 0 errors / 60 warnings; docs/LINT_BASELINE.md triage (docs only, no code change) | 501ada5 | ok | lintDebug BUILD SUCCESSFUL; reviewer CHANGES REQUESTED then APPROVE |
| 12 | 2026-12-26 | docs/SECURITY_REVIEW.md; allowBackup=false. Review found ONNX Runtime merges INTERNET + telemetry provider into the built app (open item) | 7b5590a | ok | testDebugUnitTest+assembleDebug OK; reviewer CHANGES REQUESTED (doc inaccuracies) then APPROVE; backup change not device-tested |
| 13 | 2026-12-26 | versionCode 2 / versionName 1.0 (verified in merged manifest) | 64e61fa | ok | testDebugUnitTest+assembleDebug OK; reviewer APPROVE |
| 14 | 2026-12-26 | docs/BUILD_AND_RELEASE.md (facts checked against build output; checklist NOT run on a phone) | 5d692d6 | ok | docs only; reviewer APPROVE (4 nits applied) |
| 15 | 2026-12-26 | docs/TANJIL_VIVA_NOTES.md adapted to real code; review-change table | 44e9bed | ok | docs only; reviewer APPROVE (nits applied) |

## Final audit (CP16)
Verified on a fresh clone of the pushed branch (`44e9bed`), clean build:
- `gradlew clean testDebugUnitTest assembleDebug`: BUILD SUCCESSFUL; 43 unit tests, 0 failures, 0 errors, 0 skipped; debug APK 77.5 MB.
- `lintDebug` (run at CP11 on the same code except CP12-15, which changed only the manifest backup flag, version and docs): 0 errors, 60 warnings (see docs/LINT_BASELINE.md).
- Git: 15 commits ahead of `main`, 0 behind, 0 merge commits; `origin/main` is still 6dce07a (unchanged); no force-push was used; all commits by Tanjil Shaiket with no AI trailers; no teammate-owned file modified; no secrets, keystores, APKs or local.properties tracked.
- Independent reviewer: every checkpoint 02-15 was reviewed by a separate agent; 4 review rounds first came back CHANGES REQUESTED (the CP02-05 batch, 07, 11 and 12) and were fixed and re-approved; the rest were approved first time (some with nits applied). Reviewer approval is a read-only code review, not a device test.

## Not done / remaining
- **No on-device testing at all** (camera, gallery, screens, backup change, model run). Checklist in docs/BUILD_AND_RELEASE.md.
- ONNX Runtime merges INTERNET, ACCESS_NETWORK_STATE and a telemetry provider into the built app; remove the permissions with `tools:node="remove"` and verify on a phone (docs/SECURITY_REVIEW.md #1).
- Masum: `ResultActivity` `getById` calls are outside try/catch (corrupt diseases.json would crash Result).
- Nazim: `DiseaseDetailActivity` is still the placeholder, so tapping a disease card opens an empty screen.
- No release build type / signing; no dependency vulnerability scan; no GitHub Release created (needs approval).
- x86/x86_64 emulators cannot install the APK (ARM-only filter); use a phone or an ARM emulator image.
- A gallery photo picked just before the app is killed in the background is lost (minor).
- Timing: checkpoints were pushed when each was built, tested and reviewed, not on a 30/40/50-minute clock; exact wall-clock durations were not recorded.
- Scheduling: no background automation exists; work ran in a single interactive session.

## Testing progress
- Unit tests: 43 pass. Lint: 0 errors / 60 warnings. Build: pass (clean clone). Security review: done (docs/SECURITY_REVIEW.md), 4 items open (#1, #8, #9, #10). Integration/on-device: not run.