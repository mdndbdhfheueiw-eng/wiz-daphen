# WVD Pocket Android — Desktop task port bundle

**Bundle status:** imported and indexed task catalogue; **not a completed live automation port**.

## Contents
- `catalog/quest.json`: byte-for-byte task catalogue from upstream WVD pinned commit `2b4ac9e3472fa969788914af7f439b68aed54f9c`.
- `catalog/task-index.json`: per-task index with category, target count, route-step count and explicit execution status.
- `catalog/manifest.json`: source provenance and integrity/count metadata.
- `runtime/route-opcode-map.json`: Android route-state mapping and safety boundary.
- `PORTING_HANDOFF.md`: handoff checklist, verification evidence and remaining work.

## What is already ported
- All 62 task definitions are imported from the pinned upstream catalogue.
- 168 target points and 150 route steps are preserved.
- Desktop route levels and destination names are retained; legacy swipe hints are identified (38) and remain inert.
- Existing Android source contains typed task parsing (0.084), legacy swipe hint parsing (0.085), lossless route schema (0.086), verified-screen route planner (0.087), template pack/transform/matcher/resolver (0.088–0.092), and name-first item identity/OCR UI (0.093).

## What is NOT yet ported to executable behavior
- The Android task definition explicitly returns `isExecutable() == false`.
- Route planner explicitly returns `mayDispatch() == false`.
- No complete executor is connected from fresh screen observation through authorized input to a new screenshot and verified postcondition.
- Special callback tasks (2) require callback-specific implementations.
- Target-specific ROI/swipe semantics, dialogue branches, combat, item collection, floor checks, recovery and return-to-town behavior still need parity work and tests.
- Real-device/game end-to-end operation has not been verified.

## Safety
Do not run raw desktop coordinates on Android. Use calibrated viewport mapping and current visual evidence. Unknown or ambiguous targets must pause, not tap a guessed location. Keep the dispatch gate closed until action receipts and post-action verification are implemented.

## Build
The source is assembled by the repository GitHub Actions workflow from a pinned base Android source archive plus ordered patches; this repository is not a conventional standalone Android Studio project at its root.
