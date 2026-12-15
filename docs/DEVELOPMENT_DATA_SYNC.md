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
- CI run: `49677813614` (in progress at last check; no artifact yet).
- Previous run `49676392442`: build and APK verification steps passed, but uploaded ZIP contained only a checksum text file, not the APK. This was traced to mismatched 0.081/0.082 artifact paths.
- Device install, wireless ADB connection, and game end-to-end test: not verified.
- Android SQLite development-journal migration: schema proposal exists separately; app integration and on-device read-back remain pending.

## Completion gate for device sync
1. Install the APK on the target phone.
2. Confirm app database migration version and journal table.
3. Insert a harmless test journal record from the app.
4. Read it back from SQLite and record the result.
5. Sync that record to the configured remote repository/service and verify the remote acknowledgement.
6. Confirm both copies have the same record ID and payload hash.
