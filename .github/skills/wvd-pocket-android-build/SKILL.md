# WVD Pocket Android Build Skill

## Purpose
Operate the Android build pipeline reproducibly and report only verifiable outcomes. Covers source readiness, JDK/Gradle/Android SDK provisioning, APK validation, and physical-device handoff.

## Repository facts
- The checked-in Android build workflow expects `wvd-pocket-source-0.049.tar.gz` at the repository root.
- Patches 0.050–0.073 are migration overlays, not a complete Android project by themselves.
- Never run the APK workflow until the base archive exists and contains the Gradle project.
- Do not treat unit tests or gesture dispatch as proof of in-game behavior.

## Required environment
- Temurin JDK 17.
- Gradle 8.9.
- Android SDK command-line tools.
- `platforms;android-35` and `build-tools;35.0.0`.
- Android platform-tools / adb for physical-device tests.

## Standard procedure
1. Run `bash scripts/android-build-preflight.sh` from the repository root.
2. Confirm the base archive exists, is readable, and contains android-app/settings.gradle (or .kts) and android-app/app/build.gradle (or .kts).
3. Confirm every patch referenced by the workflow exists.
4. Provision JDK, Gradle and SDK in CI or a network-enabled workstation; accept SDK licenses.
5. Apply patches in workflow order. Stop on any missing input.
6. Run unit tests before assembling the APK.
7. Build the debug APK; validate package/version, APK existence, zip integrity and SHA-256.
8. Upload the APK and build report as workflow artifacts.
9. For device testing, confirm adb authorization, install the exact artifact, launch it, and record device model / Android version / app version.
10. Verify game behavior independently from screenshots or state transitions. ADB gesture dispatch alone is not proof that the game accepted an action.

## Fail-closed rules
- Missing base archive, Gradle project, patch, SDK platform, or Build Tools => stop before build.
- Unknown task target, low-confidence OCR, unexpected game screen, or loss of game foreground => pause automation.
- Never execute desktop ADB command strings imported from quest data.
- Never claim APK built, device connected, or game tested without corresponding evidence.

## Required build report
Record commit SHA, source archive SHA-256, JDK/Gradle/SDK versions, test summary, APK path/size/SHA-256, package/version metadata, and workflow run URL. If blocked, record the exact missing prerequisite.


## Compact overlay and continuous recognition
- The compact floating panel is a control surface; hiding/minimizing that panel must not stop the foreground capture/task service.
- Keep game foreground as a hard requirement for touch dispatch. A truly background/minimized game may stop rendering or reject gestures; never claim background interaction works without device-specific evidence.
- Use user-approved MediaProjection for screen frames and on-device Chinese OCR. The user must initiate capture and Android may show an ongoing foreground-service notification; use a low-importance, silent channel where platform policy permits, never suppress mandatory system disclosure.
- Keep AccessibilityService enabled only as the separately authorized input adapter if gesture dispatch is required. Do not repeatedly open Settings or show tutorial prompts during normal operation. Explain the one-time system authorization clearly.
- Feed frame freshness, projection validity, game foreground state, OCR confidence and recognized game state into BackgroundTaskGate. Stale frames, revoked capture, screen lock or game leaving foreground => PAUSE. Low-confidence OCR => OBSERVE_ONLY.
- Overlay visibility/size/edge docking must not itself pause recognition.
- Recognition observations may continue while the control panel is hidden; actions require verified state and a separate permitted input adapter plus post-action screen evidence.
