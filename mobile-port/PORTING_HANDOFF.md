# WVD Pocket Android — Task Port Handoff

Updated: 2026-12-23 (0.107 handoff)
Upstream pin: `arnold2957/wvd@2b4ac9e3472fa969788914af7f439b68aed54f9c`
Working branch: `codex/shizuku-device-smoke-0.107`

## 1. Imported source catalogue

| Item | Verified count / evidence | Status |
|---|---:|---|
| Task definitions | 62 (47 dungeon, 15 quest) | Imported |
| Target points | 168 | Imported and indexed |
| Route rows | 150 | Imported and typed |
| Legacy swipe hints | 38 | Preserved as inert metadata |
| Special callback tasks | 2 | Callback names and references parsed; behavior not executable |
| Floor-check tasks | 9 | Template references parsed; live floor recognition not connected |

The imported `quest.json` is pinned to upstream commit `2b4ac9e3472fa969788914af7f439b68aed54f9c`; its manifest records the source blob SHA and GPL-3.0 license.

## 2. Android port work that exists

- 0.084 typed task parser: parses task identity, metadata, target rows, route rows, optional arguments, and task hints.
- 0.085 legacy swipe hint parser: parses safe metadata only; no raw coordinate dispatch.
- 0.086 lossless route schema: preserves route level, destination and optional fields.
- 0.087 verified-screen route planner: planning only; `mayDispatch=false`.
- 0.088–0.092 template pack, viewport transform, template matcher and target-template resolver foundations. Device-specific live calibration and full catalogue matching are not yet connected.
- 0.093 item identity/name-alias resolver and OCR selection UI. This is not proof that every game item is recognized from a live screenshot.
- 0.097 target behavior families.
- 0.098 two special-junk callback references validated.
- 0.099 return-to-town (`_RTT`) metadata parsed.
- 0.100 floor-check template references parsed (including ordered alternatives).
- 0.101 route destination classification introduced.
- 0.102 corrected L1/L2 semantics: these are level destinations, not necessarily dungeon entrances.
- 0.103 corrects desktop target parity for namespaced stair tokens (e.g. `FFXI/stair_zone4`) and slash-qualified template paths.
- 0.104 adds bounds validation for every custom swipe vector in `UpstreamTargetInfo`: both endpoints must remain within the upstream 900×1600 reference frame. Negative and out-of-frame values are rejected; nested swipe sequences are checked vector by vector. No input dispatch is enabled.
- 0.105 fixes a desktop parity bug in chest ROI defaults: null ROI produces one full-frame crop plus six HUD masks (7 rectangles), while literal `default` produces one default crop plus twelve HUD masks (13 rectangles). Explicit chest ROI also receives six HUD masks. The Android model now exposes `mainRectangle` and `excludedRectangles` separately, matching desktop `CutRoI` semantics.
- 0.106 adds `UpstreamRoiPlan`, mapping the crop rectangle and ordered exclusion masks through the calibrated 900×1600-to-device viewport transform. It preserves duplicate masks where the desktop source produces them and rejects point-only ROI inputs.\n- 0.107 adds official Shizuku API/provider 13.1.5 and a dedicated read-only diagnostics screen. It reports Binder availability, app permission and execution UID, then runs only fixed `id` / `getprop` checks. It does not tap, swipe, capture game frames, or modify device settings.

## 3. Full-catalogue semantic audit

The 0.103 audit reads every target row and fails on malformed or unclassified entries. Current expected classification of the 168 target rows:

| Family | Count |
|---|---:|
| Position / map coordinate target | 82 |
| Template target (includes chest and namespaced templates) | 31 |
| Harken | 16 |
| Stair / floor target | 16 |
| Automatic chest | 15 |
| Leave dungeon | 5 |
| Automatic mark | 3 |
| Unknown | 0 |

These counts mean all target tokens have a recognized metadata family; they do not mean all target actions are implemented.

## 4. Build evidence and current state

- 0.102 APK was assembled, package/version/signature/alignment checks passed, and GitHub Actions uploaded artifact `WVDPocket-debug-0.102` (40,885,680 bytes; SHA-256 `2a0bfdf967b78dfba3139320d34f46bd2bc2b9a1eacd43e2e23f4ce40bb1ee6a`).
- The 0.102 emulator launch step was cancelled by a later workflow push before it produced a pass/fail result. This is not emulator success.
- Earlier 0.101 run failed in its overall workflow; the 0.100 run was cancelled.
- 0.103 Actions run `51305666217` was observed in progress at the 0.092 step when 0.104 work began; it had not yet reached the 0.103 target audit, APK assembly, or emulator launch. Do not treat it as a pass.
- Inspection found an APK workflow naming defect in the 0.103 workflow: it staged `WVDPocket-debug-0.103.apk` but attempted to hash/upload a `0.102` filename. The 0.104 workflow corrects the version check, staged APK, checksum filename, and artifact name together.
- 0.104 Actions run `51306439557` was superseded by the 0.105 workflow push before any test or APK artifact was produced; it is not a pass.
- 0.105 Actions run `51308677601` was superseded by the 0.106 workflow push before tests began; it is not a pass.
- 0.106 Actions run `51308827924` built and uploaded `WVDPocket-debug-0.106` (40,887,600 bytes; SHA-256 `829164e5a3db9cee1fbf50da0416200d4630587bf61c805ff608c36821b22dd9`). Gradle reported `BUILD SUCCESSFUL`; APK package/version, signature and alignment checks ran. The emulator booted, but the smoke script failed before `adb install` because `$GITHUB_WORKSPACE` was empty inside the runner script; therefore no APK installation or app launch was verified.\n- 0.107 branch adds Shizuku diagnostics and changes the emulator script to resolve evidence/APK paths from `$PWD`; this is a proposed fix and remains unverified until its own workflow completes.
- No Android emulator foreground-activity success is currently established for 0.102/0.103/0.104.
- No real phone install, Shizuku control, or live-game end-to-end test is claimed.

## 5. Remaining blockers before executable migration

1. Implement Android target vision parity: actual screenshot cropping/masking using the calibrated ROI plan, live template lookup, position/grid conversion, map UI and floor-specific confirmation. The ROI plan currently computes geometry only; it does not yet process bitmap pixels. The swipe metadata parser and bounds checks are present, but swipe execution is not.
2. Connect template matching to real captured game frames with device-specific calibration and confidence thresholds.
3. Port route transitions, world-map destination selection, dungeon entry and in-dungeon floor transitions separately.
4. Implement the two callback tasks and special dialogue / force-stop / return-to-town hooks.
5. 0.107 first establishes Shizuku Binder/permission/UID diagnostics and a harmless read-only shell probe. After a real-phone pass, implement a guarded input executor (Shizuku UserService preferred over deprecated `newProcess`) with lifecycle, permission, timeout and action receipts.
6. Capture a fresh frame after each action and verify the expected postcondition before advancing.
7. Port the desktop combat, chest, loot, recovery, revival, task-loop and stop-condition state machines.
8. Add deterministic recorded-screen tests and per-task parity tests for all 62 tasks.
9. Complete 0.107 compile + emulator install/launch checks, then install on the user's real phone and capture the read-only Shizuku probe result before game screenshots or any input.
10. Keep Windows Steam WIZ Daphne as a separate platform adapter; Android input and calibration cannot be assumed reusable.

## 6. Safety and truthfulness

- Catalogue import, parser success and semantic classification are not executable migration.
- Every task remains `CATALOG_IMPORTED_ROUTE_NOT_EXECUTABLE` until the complete execution/verification chain exists.
- Never dispatch raw desktop coordinates on Android.
- Unknown or ambiguous targets must pause rather than tap guessed coordinates.
- Deduct willpower only after revival success is observed and confirmed.
