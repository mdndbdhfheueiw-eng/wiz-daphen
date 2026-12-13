# WVD Pocket development priority — confirmed 2026-12-13

Full platform support remains a long-term requirement, including Android OurPlay/Google Play, Windows Steam, Windows Android emulators (including MuMu), Steam Deck, Linux and macOS. The immediate delivery sequence is explicitly mobile-first:

1. Audit the existing public desktop repository `arnold2957/wvd` and the Android 0.034 source. Map core modules, task data, dependencies, platform assumptions and migration gaps.
2. Build the Android code needed for a minimal genuinely runnable app: launch, permissions, foreground game targeting, accessibility input, floating panel and safe pause/stop behavior.
3. Produce a verified APK that can be downloaded and installed on the user's Android phone.
4. Validate installation, startup, accessibility and overlay behavior on Android 14.
5. Test OurPlay and Google Play game variants separately, requiring fresh correlated in-game state feedback for any command marked successful.
6. Only after Android delivery and validation, resume Windows Steam, Windows emulator, Steam Deck/Linux and macOS work.

A structure check is not a Gradle build; a successful APK build is not a device install; a device install is not proof of game integration. Simulated input tests never count as real game execution.
