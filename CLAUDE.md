# Claude instructions for WVD Pocket

Read `docs/HANDOFF_TO_CLAUDE_0.093.md` and `docs/VERIFICATION_STATUS_0.093.md` before changing code.

- Work on the existing Android + cross-platform WVD project; do not create a fake replacement.
- Android APK is the first priority. Keep native Windows Steam and emulator adapters as distinct targets.
- The Android build is generated from a pinned source archive and ordered migration patches; inspect the workflow before editing.
- Preserve safety: no random fallback taps; ambiguous/stale visual evidence pauses; action dispatch is not success until a fresh observation verifies the expected state.
- Do not claim phone installation, game control, OCR completeness, Steam support, or SQLite sync without direct evidence.
- Every code change must include tests and a CI run. Keep build logs, APK checksum, package/version/signature checks, and emulator evidence.
- User is non-technical. Do not ask for complex command-line steps. Never claim remote access to the user's PC.
- Preserve Chinese Simplified/Traditional and Japanese item-name recognition, name-first item matching, quantity and equipment filters, and the specified willpower/revival rules.
- Do not delete upstream desktop/emulator behavior or blindly reuse desktop coordinates on Android.
