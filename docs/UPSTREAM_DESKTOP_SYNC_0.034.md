# WVD Pocket 0.034 — Desktop Upstream Synchronization

Audited upstream: https://github.com/arnold2957/wvd, branch `master`, commit `363981c1bb41ccd43b14407338d3d47c6b2bf5ae`.

The upstream README identifies wvdas as Windows 10/11 software using Python 3.10 and MuMu/ADB. Its requirements include OpenCV Python, pure-python-adb, pywebview and win10toast. Core automation is concentrated in `src/script.py`; the UI/controller/updater also use Windows desktop assumptions.

## Implemented locally in 0.034
- Android INTERNET permission.
- Immutable upstream commit polling, tree allowlist, bounded source downloads, SHA-256 manifest and staged commit into app-private storage.
- Immediate sync check on app resume/manual request and six-hour Android JobScheduler network check.
- UI reports source commit, cached file count, documented feature headings and desktop-only blockers.

## Critical limitation
Downloaded Python remains inert source data. It is not executed by Android. Windows GUI/notification APIs and desktop ADB assumptions cannot be made Android-compatible by copying Python files. Every capability must be traced to upstream source, ported to a reviewed Kotlin/native adapter, tested, built into a new APK, installed and verified against real game feedback. Unported functions must remain marked unsupported.

No hot-loading or arbitrary Python execution is enabled. No APK, device sync, or live-game test is claimed until externally verified.
