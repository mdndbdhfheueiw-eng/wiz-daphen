# WVD Pocket Android 0.034

Private project repository for the Android companion app.

## Current source upload gate

The Android source archive must be committed at the repository root with the exact filename:

`wvd-pocket-source-0.034.tar.gz`

The `.github/workflows/build-debug.yml` workflow is configured to start on that exact file being pushed. It then validates the project, runs the macro smoke test, builds the Android debug APK, and checks package/version, signature and zip alignment before publishing the artifact.

Upload the archive as a single file using GitHub **Add file → Upload files**. Do not extract it. Keep the filename unchanged.

## Desktop source synchronization

The Android app checks the public desktop source repository `arnold2957/wvd` and caches immutable source snapshots with SHA-256 metadata. Downloaded Windows/Python source is not executed. Features become runnable only after reviewed Android-native ports are implemented and verified.

## Truthful status

No APK or live-game execution is claimed until a successful workflow artifact, physical-device install, and game-side state evidence exist. The local macro smoke test is not a game integration test.
