# WVD Pocket upstream port status — 2026-12-16

## Revisions inspected
- Upstream: https://github.com/arnold2957/wvd, branch `master`, tree commit `2b4ac9e3472fa969788914af7f439b68aed54f9c`.
- Android port: https://github.com/mdndbdhfheueiw-eng/wiz-daphen, branch `codex/android-build-skill-0.074`, inspected tree before 0.084 workflow completion.
- Upstream is a Python desktop/ADB automation application. Its `src/script.py` is about 194 KB; it includes OpenCV template matching/ROI checks, task route handling, map/chest/combat state logic, character skill selection and recovery flows.
- Upstream tree contains 743 image files under `resources/images`, including 84 character portrait templates under `spellskill/char`.

## What has actually been ported
| Area | Evidence in Android repository | Status |
|---|---|---|
| Task catalogue | `patches/0.071/quest.json` is byte-for-byte identical to upstream `resources/quest/quest.json` | Imported |
| Task coverage | 62 definitions, 168 target points, 48 `_EOT` route arrays containing 150 route steps, 2 special-junk callbacks | Data imported; not executable |
| Task UI | `TaskCatalogActivity` browses and stores selected task ID/name | Selection only |
| Task parser | 0.084 adds typed parsing for task metadata, target points, route level/action/arguments and callback metadata | Parser implementation; CI pending |
| Combat configuration | `CombatRuleStore`, `CombatRuleEditorActivity` | Local rule storage/editor; not a complete combat executor |
| Combat safety | `AutoTaskEngine`, `TaskExecutionCoordinator`, `TaskQueueStore` | Planning, gates, persistence and result-state tracking; queue explicitly does not dispatch input |
| Farming | `FarmPlanEngine`, `RelicBrewFarmEngine` | Decision/planning logic; no end-to-end in-game farming executor |
| Screen recognition | MediaProjection + ML Kit Chinese OCR + conservative resource/state parsers | Live OCR code; confidence not calibrated for action authorization |
| Input | `WvdAccessibilityService` | Explicitly authorized tap bridge; only TAP broadcast action, not connected to route/task execution |
| Revival resources | `CharacterResourceStore` and recovery policies | Local ledger and policy; game revival action remains blocked/not wired |
| Runtime journal | SQLite schema v4 and `RuntimeMemoryStore` | Included in 0.083 APK build; device write/readback and GitHub sync not tested |

## Important parity gap: visual assets
The inspected 0.083 APK contains `assets/quest.json`, three SQLite migrations and ML Kit model assets, but no upstream OpenCV image templates. The tracked Android repository also contains no PNG/JPG/WebP template files. Therefore the upstream's template-driven character portrait, floor, chest, map, battle-button, skill-level and target-arrow recognition is not ported yet.

The upstream README documents task-specific routes, floor validation, chest search, combat strategy groups, skill-level fallback, revival/recovery, dungeon counters and device/emulator recovery. The Android app must not be described as feature-equivalent until those capabilities are individually translated and exercised.

## Safety differences that should remain intentional
- Do not port upstream random enemy-grid clicking when target-arrow recognition fails. Android should pause/fall back to in-game auto battle unless a target is positively identified.
- Keep OCR observations separate from verified state. A recognized string alone must not authorize a revive, spend a rare resource, or mark a task complete.
- The 0.067 Android engine intentionally blocks revival actions; resource accounting is not equivalent to a game-side revival workflow.

## Build evidence
- 0.082: Actions run `49677813614`, artifact `WVDPocket-debug-0.082`, APK contents verified.
- 0.083: Actions run `49678245419`, artifact `16943848504`; downloaded ZIP contains `WVDPocket-debug-0.083.apk` (47,273,442 bytes), ZIP integrity passed, APK SHA-256 `4e58accaf6ac869ea74a8cf45e9279a2c4ae638de454582cab2a5982192b4d1b`.
- 0.084: typed task parser is committed; workflow run `49678820388` was in progress at the time of this report. No 0.084 artifact is claimed here.

## Next port sequence
1. Finish and verify 0.084 parser CI; verify it parses all 62 upstream definitions, all 168 target points and all 48 route arrays from the imported asset.
2. Port the task opcode interpreter with a strict allow-list. Initially support only safe, deterministic navigation primitives and explicit waits; reject unknown commands and Python callbacks.
3. Port screenshot normalization, coordinate scaling, ROI model and template matcher; add a versioned template asset pack with provenance and screen-layout calibration.
4. Port floor/map/chest state recognition and route-step verification.
5. Connect task coordinator to an input executor only after recognition gates pass; implement post-action fresh-frame verification.
6. Port combat strategy selection and skill execution, with target certainty and resource checks. Keep uncertain targeting fail-closed.
7. Implement death/revival as a separate verified state machine, then connect the confirmed game event to the 30-willpower ledger and Reignite logic.
8. Run emulator/device integration tests and then OurPlay and Google Play game sessions. APK CI success alone is not game integration evidence.

## Current honest conclusion
The Android project has a real APK build pipeline, local database/policy modules, screen capture/OCR and a task catalogue. It is **not yet a functional port of the upstream automation script**: the catalogue is imported, but task route execution, upstream visual templates, complete combat execution and closed-loop input verification remain the main missing pieces.
