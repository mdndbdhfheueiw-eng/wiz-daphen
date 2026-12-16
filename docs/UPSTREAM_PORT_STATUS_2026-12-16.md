# WVD Pocket upstream port status — 2026-12-16 (verified update)

## Revisions inspected
- Upstream: https://github.com/arnold2957/wvd, branch master, inspected tree commit 2b4ac9e3472fa969788914af7f439b68aed54f9c.
- Android port: https://github.com/mdndbdhfheueiw-eng/wiz-daphen, branch codex/android-build-skill-0.074. Latest inspected branch head: 741c0f43c983785428a7a77ae45b5d689f48ceb4.
- Upstream is a Python desktop/ADB automation application with OpenCV template matching/ROI checks, task route handling, map/chest/combat state logic, character skill selection and recovery flows.
- Upstream tree inspection found 743 image assets under resources/images, including 84 character portrait templates under spellskill/char.

## Port coverage and evidence
| Area | Verified state | Remaining gap |
|---|---|---|
| Task data | quest.json is byte-identical to upstream; 62 definitions, 168 target points, 48 route arrays, 150 route steps, 2 callback metadata entries | Data is not equivalent to executable task logic |
| Task parser 0.084 | Typed metadata/target/route parsing; CI run 49679112119 completed successfully | No task execution interpreter |
| Route hint parser 0.085 | Parser/test patch committed; CI run 49680234642 failed in the install script before project validation/build | Retry run 49682119283 is in progress; no 0.085 artifact claimed |
| Task UI | Catalog browse/select/store | Not connected to an execution engine |
| Screen capture/OCR | MediaProjection + ML Kit Chinese OCR and conservative parsers | No calibrated vision confidence suitable to authorize actions |
| Visual template matching | No upstream OpenCV template pack found in inspected Android repo or 0.083 APK | Character/floor/map/chest/battle/skill/target-arrow image recognition absent |
| Input | Accessibility bridge has explicit TAP authorization path | Not connected to route executor; no action-result closed loop |
| Combat | Local combat rules/editor and safety/policy code | No complete live combat/skill/target executor |
| Farming | Farm and relic-brew planning modules | No complete in-game farming execution |
| Revival/resources | Character resource ledger and policies | Verified game revival action is blocked/not wired; local resource ledger does not control game |
| Overlay | Floating panel/overlay code exists in source pipeline | Device behavior, edge docking, resize and game overlay coexistence not confirmed on handset |
| Persistence | SQLite migrations 002–004 and runtime journal store are included in built source pipeline | No device DB readback, local phone-folder archive verification, or GitHub↔device synchronization proof |
| Platform coverage | Android build target | OurPlay, Google Play, Steam/Steam Deck/Linux/macOS/Windows/emulator end-to-end parity not demonstrated |

## 0.084 build evidence
- GitHub Actions run 49679112119: success, commit 089e706e9251e5c434624461859a1d74e1f7240d.
- The run's parser test/build pipeline succeeded. A successful workflow is not proof of handset installation or game integration.
- APK artifact download and binary/signature/hash verification must be recorded separately from the workflow conclusion.

## 0.085 failure analysis and retry
- Run 49680234642 failed at tools/apply_route_hint_parser_085.py while opening the project validator at the wrong path. The preceding 0.084 parser test succeeded; the 0.085 parser test also reported BUILD SUCCESSFUL before the script failed at the validator-path lookup.
- No APK assembly or upload ran in that failed workflow.
- The installer script now asserts the expected validator path and 0.084 baseline before rewriting it.
- Retry run 49682119283 is in progress at the time of this update. No success is claimed until its job completes and the APK artifact is inspected.

## Safety rules retained
- Do not port upstream random enemy-grid clicking when target-arrow recognition fails. Pause/fall back to in-game auto battle unless a target is positively identified.
- OCR observations remain unverified until corroborated by fresh frames/state checks. OCR alone must not authorize revival, rare-resource spending, or task completion.
- Route parser output is a hint only; isDispatchable remains false. No route input dispatch is enabled by 0.085.

## Full missing-work checklist
1. Route opcode interpreter with allow-list, wait/timeouts, floor/route preconditions, pause/resume and idempotent task checkpoints.
2. Upstream visual assets: inventory, licensing/provenance, screen-size calibration, ROI normalization, OpenCV-compatible matching or Android-native equivalent.
3. State recognition for floor, map, exits, chests, battle, party status, skill level, target arrow, death and recovery.
4. Task coordinator → input executor wiring with explicit user enablement, foreground/game identity guard, bounded coordinates, rate limits and fresh-frame post-action verification.
5. Combat strategy group translation, character/skill matching, target confidence, MP/resource checks, skill downgrade and safe fallback.
6. Revival state machine: positively confirm death/revival result; unique event ID; deduct 30 willpower only after verified success; 1 point per complete 6 minutes with partial time retained; per-character 90–110 cap; Reignite cap 3 and 1 per complete 2 hours; clock rollback and duplicate-event protection.
7. Overlay integration tests: SYSTEM_ALERT_WINDOW grant, game-over-overlay behavior, edge docking, scaling, touch pass-through/drag and orientation/resolution changes.
8. SQLite migration/runtime tests on actual device; export/restore and journal consistency; only then claim phone-local persistence and GitHub synchronization.
9. Wireless ADB pairing and device smoke tests; install APK, launch, capture real game frames, confirm task actions and verify post-action states.
10. Separate compatibility testing for OurPlay, Google Play and each requested desktop platform. Android success cannot imply Steam/desktop support.
11. Release hygiene: APK version/package/signature/hash, reproducible artifact link, crash logs, permissions/privacy review, rollback and migration backup.

## Honest conclusion
The project has a genuine Android APK CI pipeline, imported task data, a tested typed task parser, OCR/resource policy code and SQLite schema migrations. It is not yet an end-to-end WVD automation port. In particular, the route executor, upstream visual-template recognition, connected input executor, combat/revival workflows, verified overlay/device behavior and phone/GitHub data synchronization remain open.
