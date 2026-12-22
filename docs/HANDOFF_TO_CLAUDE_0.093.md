# WVD Pocket — Claude handoff (2026-12-20)

## 1. Mission and priorities
Continue the existing repository; do not restart or replace it with a mock project.
Primary deliverable: a genuinely installable Android APK for WIZ Daphne on Android phones, supporting OurPlay and Google Play variants. Preserve future native Windows Steam support and the existing desktop/emulator compatibility path.
The user is non-technical and wants evidence, not claims. Do not ask them to run complex commands or repeatedly change phone settings. Do not claim remote access to their Windows PC.

## 2. Repositories
- Active project: https://github.com/mdndbdhfheueiw-eng/wiz-daphen
- Active branch: `codex/fix-emulator-tcg-smoke-0.093`
- Upstream reference: https://github.com/arnold2957/wvd
- Latest known source commit for 0.093 build: `cc5a021420ea4247fddc21d3acc0504b1b072726`
- Read-only ADB helper commits are later branch commits: BAT `76498a331c6d94873564eb3892b24f4ce04778e2`; PS1 `2e27946ba98d21d5fd2d2eca5e8196ab4e326e5b`.

## 3. Verified build evidence — do not overstate
GitHub Actions run: https://github.com/mdndbdhfheueiw-eng/wiz-daphen/actions/runs/50576149333
Run ID: `50576149333`; job ID: `156058876378`; source SHA: `cc5a021420ea4247fddc21d3acc0504b1b072726`.
- Unit/validator steps through APK assemble and APK package/version/signature/alignment verification passed.
- APK artifact upload passed.
- Artifact: `WVDPocket-debug-0.093`, ID `17345821184`, 40,887,512 bytes, SHA-256 `a24043312c43b8c107a766e18dc647c14a700533d444c25e9d0e1dffcde787a6`. Artifact expires 2027-01-19.
- CI emulator installed APK successfully (`adb install` returned `Success`) and sent launch intent (`monkey` returned `Events injected: 1`).
- Final foreground-activity grep returned no match and caused job exit 1. Therefore overall workflow is FAILURE. There is no proof that the app reached foreground or completed a usable launch. Do not describe this as a fully passed build or successful app launch.
- This was a GitHub-hosted CI emulator, NOT the user's Vivo phone. No phone install, live game capture, game automation, or end-to-end test has been verified.
- Artifact can be downloaded from the Actions run page above, under Artifacts. Do not fabricate a direct APK URL.

## 4. Current implementation boundary
The Android source is assembled by workflow from a pinned base Android source archive plus ordered migration patches. Review the workflow and patch chain before editing; do not assume a conventional complete Gradle project exists at repository root.
Implemented foundations documented in source/workflow include:
- task/quest parser and typed route schema; route transition planner with verified-screen safety boundary;
- imported upstream image template pack and integrity checks; Android viewport transform; template matcher; target/template resolver;
- item name resolver with normalization, aliases and ambiguous/not-found states; screenshot OCR selection flow;
- combat/resource policies, OCR parsers, farming/relic planning and SQLite schema migrations.
These do NOT yet constitute a complete live automation loop.

Known non-implemented / unverified:
- Full live screen capture + OCR observation loop and continuous inventory recognition.
- Safe action executor wired from route planner through Android authorized input to post-action screenshot/state verification.
- Real-time item-drop count confirmation and fully populated authoritative item catalog; internal catalog keys are not official game IDs.
- Revival executor and confirmed-success-only resource deduction in live gameplay.
- Overlay permission lifecycle, robust edge docking/resizing and real game coexistence validation.
- Native Windows Steam window capture, DPI-aware calibration, focus-safe input and packaging.
- Full emulator compatibility smoke test.
- Phone-local SQLite initialization/readback and GitHub backup/sync proof.
- Any real-device or real-game end-to-end test.

## 5. User requirements that must be preserved
- Chinese Simplified/Traditional and Japanese text recognition; item targeting by displayed names, not guessed unknown IDs.
- Farming by target item and quantity; equipment/weapon filters for quality, stars, affixes.
- Desktop task/route semantics should be migrated with calibrated viewport mapping. Never copy raw desktop coordinates as phone coordinates.
- Never use random grid fallback taps. Missing/ambiguous visual evidence must pause safely.
- In combat: each successful revival costs 30 willpower; recovery is 1 point per 6 minutes; max capacity configurable in 90–110 range. Reignite/Rebirth Fire: 1 every 2 hours, maximum 3. Deduct only after success is confirmed.
- Runtime memory/journal SQLite should record tasks, metrics, failure causes, recovery counts, device differences and build/test evidence; sync only with explicit, verifiable backup semantics.
- Android APK is first priority; preserve native Steam and emulator as distinct future adapters.

## 6. Immediate engineering tasks (ordered)
1. Fix CI emulator smoke step: do not fail only because an exact activity string is absent. Capture package state, installed package, launch command exit, logcat, foreground activity and screenshot. Treat launch intent accepted separately from foreground verified. Fail only with an actionable diagnostic; do not weaken the actual launch test.
2. Re-run CI and inspect artifact ZIP contents and SHA-256. Verify APK exists, package `com.wvdpocket`, version and signing details.
3. Extract the source archive + patches in CI and run all unit tests; retain reports as artifacts.
4. Add a deterministic integration harness around observation -> route proposal -> safety gate -> dispatch receipt -> fresh observation -> post-action verification. Mock adapters are test-only and must be clearly labelled.
5. Implement Android live capture and authorized input as separate adapters with permission/lifecycle handling; never enable automatic dispatch until verification gates are connected.
6. Finish item OCR pipeline, catalog provenance and user-confirmed aliases. Unknown/ambiguous item names must never silently resolve to a wrong item.
7. Implement revival resource ledger with transactional, confirmed-success-only deductions and time-based regeneration tests.
8. Add native Windows Steam adapter and CI independently; preserve emulator adapter separately.
9. Add DB export/import/sync with checksums, conflict handling and user-visible logs.
10. Prepare a real-device test protocol for when user can provide ADB access; do not block all code/test work on this.

## 7. Definition of done / honesty labels
Report each feature as one of: source committed; unit-tested; CI-built; artifact inspected; installed on CI emulator; foreground launch verified; installed on user phone; real-game smoke-tested.
Never merge these states into a single “working” claim. Keep raw logs and screenshots as evidence.


## 8. CI diagnostic improvement committed after 0.093 artifact
- Commit: `d71e84c19431c3aaa7ddf626ab4925b668608edc`
- Workflow run: https://github.com/mdndbdhfheueiw-eng/wiz-daphen/actions/runs/50630175417
- The smoke test now installs with `adb install -r`, resolves the actual launcher component, invokes `am start -W`, records launch status, package path, activity dump, package dump, logcat and emulator screenshot.
- A separate `if: always()` artifact upload preserves diagnostic files even if the foreground assertion fails.
- At handoff time, this run was queued; its result must be checked before claiming the fix works.

## Latest CI launch-diagnostics revision
- Commit: 4c0abcccd9976981e0e709771c2414b5bd1a1707
- Run: https://github.com/mdndbdhfheueiw-eng/wiz-daphen/actions/runs/50630250192
- Status at last check: queued.
- Follow-up change ensures the launch output, exit code, activity/package dumps, logcat and screenshot are collected before deciding whether launch passed, so a launch failure still leaves diagnostics.
- Previous run 50630175417 was cancelled by the newer workflow run; it is not a test pass or failure of the APK itself.


## 0.094 GPT / Claude free-account handoff
- New Android page: `AssistantBridgeActivity`, linked from Settings in `PocketHomeActivity`.
- Uses official ChatGPT and Claude URLs via Android ACTION_VIEW and a system ACTION_SEND chooser for a project handoff prompt.
- This is intentionally user-mediated and uses the user's own free account quota. It is NOT an API integration and cannot run model responses in the background.
- No API keys, passwords, cookies, or account tokens are embedded or stored.
- CI must verify manifest registration, versionCode 94 / versionName 0.094, APK assembly/signature/alignment, and emulator launcher evidence.
- Do not call this a working GPT/Claude in-app channel until a user confirms opening the target app/browser on a physical device.


## 7. Audited Android task-port bundle (2026-12-22)
- Repository folder: `mobile-port/` (catalogue, per-task index, route opcode map, GPL-3.0 license, README and handoff).
- Export artifact workflow: https://github.com/mdndbdhfheueiw-eng/wiz-daphen/actions/runs/50952399345
- Artifact: `WVDPocket-Android-Task-Port-2026-12-22`, ID `17502078583`; export job passed catalogue and safety-boundary validation.
- Bundle ZIP contains 57 files, including patches 0.084–0.093, task catalogue and related port documents. SHA-256 of downloaded outer artifact ZIP: `56cf3946953245359bc95b0a83089f55d04d0767ce15f712bf21fd0b782af354`.
- Counts validated in CI: 62 tasks, 168 target points, 150 route rows. This validates imported task data and bundle integrity, NOT live executable parity.
- Critical boundary remains unchanged: `UpstreamTaskDefinition.isExecutable() == false` and `UpstreamRouteTransitionPlanner.Plan.mayDispatch() == false`. The Android action executor and post-action verification loop are not yet wired. Do not describe all 62 tasks as executable.
