# WVD Pocket Android 0.044

Private project repository for the WVD Pocket Android MVP.

## Android source and build
The repository includes `wvd-pocket-source-0.044.tar.gz`. GitHub Actions validates and builds it using JDK 17, Gradle 8.9 and Android SDK 35. A verified debug APK is published as a workflow artifact for 30 days after a successful run.

Package: `com.wvdpocket`; versionCode `45`; versionName `0.044`; minSdk 26; targetSdk 35.

## MVP scope
This is the first real Android-native source baseline: app shell, overlay permission flow, floating panel, and read-only AccessibilityService registration. It does not yet implement OCR, game-state recognition, combat actions, farming, equipment/wiki import, or offline learning. No live OurPlay or Google Play test is claimed.

## Safety
Revival, temple operations, plot-changing actions, purchases, and destructive inventory actions are not implemented. The no-ash rule is immutable; uncertain states must stop.

## Desktop source synchronization
The public desktop repository remains a reference source. Python/Windows code is not executed on Android; platform-specific behavior must be ported and tested natively.
