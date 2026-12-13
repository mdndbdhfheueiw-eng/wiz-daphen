# Upload gate — WVD Pocket 0.034

Required repository path: `wvd-pocket-source-0.034.tar.gz` (repository root).

Expected archive SHA-256:

`faed114a2295d1f4be97caac5f524a3b30cc9ca763f2b8a0f53136521bac1529`

The archive is a build input, not an APK. Upload it without extracting it. The push path filter in `.github/workflows/build-debug.yml` will then trigger the build. The workflow checks for package `com.wvdpocket`, versionCode `44`, versionName `0.034`, APK signature verification and zip alignment, then uploads the APK artifact.

The local archive includes the corrected 0.034 version labels in the Android main screen and floating overlay, plus the source-audit and mobile-first priority records. If the checksum does not match, do not build from that file. No APK should be described as available until the Actions run is successful and the artifact is retrieved.
