# WVD Pocket development data synchronization

## Required storage targets
1. GitHub branch `codex/android-build-skill-0.074`: authoritative versioned source, migration scripts, requirements, decisions, test results, CI run references, and release checksums.
2. Android app-private SQLite database: device-side journal and runtime observations. This target is **not confirmed connected or written yet**; wireless ADB is not currently verified. Do not report device sync until an installed build opens the database and a read-back check confirms the rows.
3. APK/CI artifacts: immutable build outputs with run ID, commit SHA, artifact ID, package/version, signing verification, file size, and SHA-256.

## Sync rules
- Every journal record has a stable `record_id`, UTC timestamp, record type, app version, source commit, payload, and sync state.
- Write locally first; upload only when authenticated network access is available. Keep pending records until the server-side commit is confirmed.
- GitHub is not a substitute for the phone's SQLite database; phone-only records must be exported/synced explicitly.
- Never store passwords, access tokens, or other secrets in source control or journal payloads.
- Preserve append-only history; corrections are new records referencing the superseded record.
- Do not overwrite game-resource balances from unverified OCR. Preserve OCR observations as unverified until independently confirmed.
- Do not claim phone synchronization from a GitHub commit or CI result.

## Current verified checkpoint (2026-12-15 UTC)
- Project branch: `codex/android-build-skill-0.074`
- APK artifact naming/upload path correction commit: `58e39d16c87919a1edd67b055926e312217f5fc4`
- Verified 0.082 CI run: `49677813614` succeeded. Artifact ID `16943293884`, archive size 23,272,465 bytes, contains `WVDPocket-debug-0.082.apk` (47,272,883 bytes) plus checksum file. APK SHA-256: `7572b5287a297530189e0f4e0fd5a56d27bdcd28af75e05cef51db4403c21060`. CI verified package `com.wvdpocket`, versionCode 82/versionName 0.082, signature and zip alignment; archive was downloaded and ZIP integrity checked.
- The earlier run `49676392442` did upload only a checksum text file due to mismatched artifact paths; that issue was fixed and the later run above produced a real APK.
- Device development journal schema v4 and runtime store upgrade are being integrated for 0.083. Commits include `512c5b146167333dbbb0b1a40a63ec06a84116f5`, `835b07665f75e057b5b25bd62e5459d7dcf70cc5`, `98b925e8bce0ff7e44d87ebad883d54e419d9a01`, `a78b23ae625a176901b61eca5d82f4c1495290e0`, and upload-path fix `b7eeabd4f449dcac7eb1fece2b8aea8e2b2c2a43`. The 0.083 workflow is still in progress; no 0.083 artifact yet.
- Device install, wireless ADB connection, and game end-to-end test: not verified.
- Android SQLite development-journal migration: schema proposal exists separately; app integration and on-device read-back remain pending.

## Completion gate for device sync
1. Install the APK on the target phone.
2. Confirm app database migration version and journal table.
3. Insert a harmless test journal record from the app.
4. Read it back from SQLite and record the result.
5. Sync that record to the configured remote repository/service and verify the remote acknowledgement.
6. Confirm both copies have the same record ID and payload hash.
