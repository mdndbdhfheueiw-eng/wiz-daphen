# Upload gate — WVD Pocket 0.034

Required repository path: `wvd-pocket-source-0.034.tar.gz` (repository root).

Expected archive SHA-256:

`bb0f501b21b8895bcadc80b2c06102608981bd754121dc2b09cbc602ba60a31a`

The archive is a build input, not an APK. Upload it without extracting it. The push path filter in `.github/workflows/build-debug.yml` will then trigger the build. The workflow checks for package `com.wvdpocket`, versionCode `44`, versionName `0.034`, APK signature verification and zip alignment, then uploads the APK artifact.

If the checksum does not match, do not build from that file. No APK should be described as available until the Actions run is successful and the artifact is retrieved.
