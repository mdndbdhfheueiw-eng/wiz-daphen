# WVD Pocket Android Build Environment — 0.074

## Repository audit
Audited private repository base commit `4c5eb34bb7189c604d57d39695707a8576f5c62e`.

The checked-in workflow `.github/workflows/build-debug.yml` provisions Temurin JDK 17, Gradle 8.9, Android SDK platform 35, and Build Tools 35.0.0. It then extracts `wvd-pocket-source-0.049.tar.gz` and applies migration patches 0.050–0.073.

## Critical source prerequisite
The repository tree audit did not find `wvd-pocket-source-0.049.tar.gz`. Without this archive, the workflow cannot reconstruct the Android Gradle project. Installing the toolchain alone cannot produce an APK.

The patch directory is not a substitute for the base source archive. Do not trigger or report a successful APK build until the archive is restored and its contents are validated.

## Preflight
Run:

```bash
bash scripts/android-build-preflight.sh
```

The script checks the archive, required Gradle project entries, representative migration patches, and locally visible toolchain components. Missing local JDK/Gradle/SDK is reported as a warning because GitHub Actions can provision these; missing base source or patch inputs is a hard failure.

## Current status
- GitHub Actions workflow exists.
- CI toolchain provisioning steps are defined.
- Base Android source archive: not found in audited repository tree.
- Complete Android Gradle project: therefore not verified.
- APK artifact: not verified / not produced by this audit.
- Physical device connection: not verified.

## Next release gate
Restore the exact base Android source archive (or commit a complete Android Gradle project), run preflight, then execute the workflow and inspect the artifact. Record workflow run URL and APK SHA-256 before calling the build successful.
