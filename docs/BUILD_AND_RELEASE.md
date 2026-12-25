# Build and release

## Version
`app/build.gradle.kts`: `versionCode = 2` (a whole number that must go up with every release) and
`versionName = "1.0"` (what people see).

## Build on a Windows PC (what was used for this branch)
Needs: JDK 17, Android SDK (platform 37.1; build-tools are chosen by the Android Gradle Plugin, 36.0.0 was installed here), and a git-ignored `local.properties` in the
project root that points to the SDK. Never commit `local.properties`.

```powershell
# local.properties (one line, forward or escaped back slashes)
#   sdk.dir=D\:\\Android\\Sdk
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot'   # example: adjust to your JDK 17 folder
.\gradlew.bat testDebugUnitTest assembleDebug
```

Android Studio users can instead press **Run** with a phone connected. The first build downloads
Gradle 9.9.3 and the libraries, so it needs internet and takes a few minutes.

- Output: `app\build\outputs\apk\debug\app-debug.apk`. Measured size with the ARM-only filter: **about 77 MB**
  (162 MB before the filter). Copy it as `AgroLeafAI-v1.0.apk`.
- It is a **debug** APK (signed with the local debug key and marked `debuggable`). Fine for the lab and a demo; not for the Play Store.
  A store release needs a release build type with its own signing key, which must never be committed
  (see `docs/SECURITY_REVIEW.md`, finding 8).
- Only ARM libraries are included (`abiFilters`). An x86/x86_64 emulator image cannot install this build
  (`INSTALL_FAILED_NO_MATCHING_ABIS`). Use a real phone or an ARM emulator image.

## Install on a phone
Send the APK (Drive / USB) and open it on the phone, allow "Install unknown apps" for that app once, then
Install. Or with USB debugging: `adb install -r AgroLeafAI-v1.0.apk`.

## GitHub Release (not done automatically)
The APK is a build output and is **not** committed. It is attached to a GitHub Release. Creating a release
is a public action, so it is done by a person after the checklist below passes:

```powershell
gh release create v1.0 AgroLeafAI-v1.0.apk --title "AgroLeaf AI v1.0" --notes "First release."
```

(`gh` was not found on the PC used for this branch; the release can also be created on github.com.)

## Checklist before a release (needs a real phone)
These steps have **not** been run on a device for this branch. Only the build, 43 unit tests and lint
(0 errors) were run.

- [ ] App builds from a clean `git pull` and opens
- [ ] Home: 5 buttons; History opens the scan list
- [ ] Take photo: the camera opens, a photo opens the Result screen; Back in the camera shows "photo not found"
- [ ] Upload: pick a photo, Result opens; a big (12 MP+) photo works; a non-photo file shows the message
- [ ] A photo of a wall shows Not rice / Not sure
- [ ] Disease List shows the 6 cards; tapping one opens the Detail screen (Nazim's screen; still a placeholder on this branch)
- [ ] Each screen has its title in the green top bar; Back works everywhere
- [ ] Airplane mode: everything still works (the model runs on the phone)
- [ ] Rotate the phone: the screens stay portrait

## Next release
`versionCode = 3`, `versionName = "1.1"`, build, tag and release as above.
