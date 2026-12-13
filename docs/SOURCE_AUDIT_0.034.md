# Source audit — WVD Pocket 0.034 (2026-12-13)

## Upstream baseline
- Repository: https://github.com/arnold2957/wvd
- Branch: master
- Audited commit: 363981c1bb41ccd43b14407338d3d47c6b2bf5ae
- Desktop version: 3.3.6
- Repository tree: 761 files, including 8 Python files.
- Main Python files: `src/script.py` (~192 KB), `src/gui.py` (~65 KB), `src/main.py`, `src/utils.py`, `src/auto_updater.py`.
- Task data: `resources/quest/quest.json` parses to 62 quest entries across 8 categories, with 168 target points in `_TARGETINFOLIST`.
- Dependencies include `pure-python-adb`, `opencv-python`, `pyinstaller`, `win10toast`, `loguru`, `babel`, `pywebview` and `py7zr`.
- README targets Windows 10/11, Python 3.10 and primarily MuMu 15 with ADB.

## Functional map
- `src/script.py`: automation state machine, ADB input/screenshot, quest/map/combat/recovery execution. Portable business rules may be extracted; device input and screenshot paths must be rewritten for Android.
- `src/gui.py`: desktop configuration UI and strategy editor using Tkinter/pywebview; rebuild required on Android.
- `src/main.py`: app lifecycle, worker thread and message coordination; lifecycle pattern can be adapted, Windows-specific startup cannot.
- `src/utils.py`: configuration, logging, image helpers and Windows-specific utilities; each capability requires review.
- `src/auto_updater.py`: desktop self-update; do not reuse directly for Android APK updates.
- `resources/quest/quest.json`: task definitions and target-point routes; inspect schema, coordinates and image references before migration.
- `resources/images/**`: recognition templates; must be version/language checked and tested against real screenshots.

## Android 0.034 status
The Android project contains MainActivity, AccessibilityService, foreground target guard, bounded macro parser/runner and immutable upstream source snapshot sync. The overlay includes drag, dock, resize and opacity controls. The current app is still a porting skeleton: it does not yet have the full game vision pipeline or the original quest/combat state machine. Downloaded desktop Python remains inert data and is never executed.

## Build and test truth
- Project structure validation passed.
- Macro smoke test passed 23 assertions using a fake GameInput adapter only.
- Local environment has Java but no Android SDK environment variables and no Gradle command.
- CI workflow is prepared to build package `com.wvdpocket`, versionCode 44, versionName 0.034; source archive must first be uploaded to repository root.
- No APK build, physical Android installation, or OurPlay/Google Play live-game validation is currently verified.

## Immediate work
Follow the confirmed mobile-first priority document: complete source audit, finish Android build blockers, deliver installable APK, then perform device and game-side validation. Other platforms remain in scope but deferred.
