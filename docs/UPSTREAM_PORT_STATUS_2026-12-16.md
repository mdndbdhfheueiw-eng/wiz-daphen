# WVD Pocket upstream port status — 2026-12-16 (verified update)

## Revisions inspected
- Upstream: https://github.com/arnold2957/wvd, branch master, inspected tree commit 2b4ac9e3472fa969788914af7f439b68aed54f9c.
- Android port: https://github.com/mdndbdhfheueiw-eng/wiz-daphen, branch codex/android-build-skill-0.074. Latest inspected branch head: 58f2ba85975db1ed37a283e5a6bef029d712ffbc.
- Upstream is a Python desktop/ADB automation application with OpenCV template matching/ROI checks, task route handling, map/chest/combat state logic, character skill selection and recovery flows.
- Upstream tree inspection found 743 image assets under resources/images, including 84 character portrait templates under spellskill/char.

## Port coverage and evidence
| Area | Verified state | Remaining gap |
|---|---|---|
| Task data | quest.json is byte-identical to upstream; 62 definitions, 168 target points, 48 route arrays, 150 route steps, 2 callback metadata entries | Data is not equivalent to executable task logic |
| Task parser 0.084 | Typed metadata/target/route parsing; CI run 49679112119 completed successfully | No task execution interpreter |
| Route hint parser 0.085 | Parser tests, APK build, package/version/signature/alignment checks passed; artifact ZIP 16945637890 contains APK | Parsed hints remain non-dispatchable; no touch actions are sent |
| Typed route schema 0.086 | Source/test committed; first CI run 49682794951 failed before this step because the preceding 0.085 installer stopped | Optional route fields are classified/preserved; retry is part of run 49683697476 |
| Route transition planner 0.087 | Source/test committed; earlier CI attempts stopped at the same 0.085 installer defect | Ports StateEoT decision semantics only; latest retry is part of run 49683697476 |
| Task UI | Catalog browse/select/store | Not connected to an execution engine |
| Screen capture/OCR | MediaProjection + ML Kit Chinese OCR and conservative parsers | No calibrated vision confidence suitable to authorize actions |
| Visual template matching | No upstream OpenCV template pack found in inspected Android repo or 0.085 APK | Character/floor/map/chest/battle/skill/target-arrow image recognition absent |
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

## 0.085 verified APK evidence
- GitHub Actions run 49682119283 completed test/build/verification/upload successfully; artifact 16945637890 is named WVDPocket-debug-0.085.
- Downloaded ZIP integrity passed and contains WVDPocket-debug-0.085.apk (47,273,442 bytes) plus checksum file.
- Extracted APK SHA-256: 1e418f381c43554bff7e36d9809771e8abbd20bb626138f0f6678ec4d1f382af; it matches the checksum inside the ZIP.
- This verifies a real APK artifact only. It does not prove phone installation or game-side execution.

## 0.086 route schema work
- Commit 7436c794c7795f650905d4d43104395a4ce0b68f adds a typed lossless view of optional _EOT fields: command hint, template reference, coordinate spec, or other.
- The parser preserves original field order and unknown values. Template/destination identifiers are not interpreted as shell commands.
- Run 49682794951 failed before reaching the 0.086 step: the earlier 0.085 installer incorrectly assumed the structural validator contained versionCode/versionName declarations. Therefore the 0.086 unit test has not yet been reported as passing.

## 0.087 route transition work
- Commit 6957d6bcc53a4ab2dba468b857c20a40a6ae8be3 adds a deterministic planner based on upstream StateEoT semantics.
- Inspection of upstream src/script.py lines 1884–1950 confirms the route state machine distinguishes town, worldmap, L1, L2 and the terminal dungeon marker. Town/world selects intoWorldMap; town/EOT selects EdgeOfTown; worldmap resolves a destination template; L1/L2 locate a dungeon entrance and then separately confirm GotoDung.
- The planner requires verified fresh screen evidence (confidence >= 0.90, age <= 2500 ms), blocks stale/weak/mismatched evidence, and always reports mayDispatch=false.
- Earlier 0.087 runs stopped at the same 0.085 installer defect, before the planner test. No 0.087 APK is claimed.

## 0.088 vision-template pack work
- Commits under patches/0.088 add a runtime manifest parser/loader with per-image SHA-256 and path validation.
- The CI importer pins upstream WVD commit 2b4ac9e3472fa969788914af7f439b68aed54f9c and imports all 743 PNGs (17,642,812 source bytes), plus the upstream GPL-3.0 license.
- The loader decodes only manifest-listed images and verifies size/hash before decode. This does not yet provide template matching or route action dispatch.
- The corrected full build/test retry is run 49683697476, currently in progress. No 0.088 APK is claimed.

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


## Addendum — 2026-12-16, route-hint audit and build correction

- 0.085 route-hint parser sources are committed under `patches/0.085/`. It recognizes only the legacy `input swipe x1 y1 x2 y2 [duration]` text grammar, validates coordinate/duration bounds, and always returns `isDispatchable() == false`.
- The first 0.085 workflow attempt failed after both the 0.084 task parser tests and 0.085 route-hint tests passed. The failure was in `tools/apply_route_hint_parser_085.py`: it looked for `_build_source/android-app/tools/validate-project.sh`, while the project validator is at `_build_source/tools/validate-project.sh`.
- Fixed the validator path and added explicit existence and 0.084 baseline assertions in commit `331b68765b86e6c35baaae879f0e6b1e82d176d9`. Rebuild run 49682467761 is in progress; no 0.085 APK is claimed until artifact contents and APK metadata are checked.
- A recursive Android repository tree audit (210 tracked entries, not truncated) found zero PNG/JPG/WebP vision-template assets and no route executor, opcode interpreter, map/floor/chest recognizer, or combat executor classes. The accessibility service exists, but the audit still finds no connection from route steps to a verified input-and-postcondition loop.
- Inspection of all 150 imported route rows shows the second field is a semantic route/location key (examples include `TradeWaterway`, `DH-R4`, `FFXI/GCN`, `IWO/IWO`), not a generic executable opcode. The optional third field is mixed: some rows contain legacy swipe text, others contain a destination/reference string or structured values. Therefore a safe swipe-text parser alone is not a complete route interpreter. Next parser work must type the route key and classify every extra argument without treating destination IDs as shell/input commands.
- No Android phone installation, wireless ADB session, device-side SQLite readback, OurPlay/Google Play game session, or GitHub-to-phone database synchronization has been evidenced. SQLite migrations being packaged in an APK do not prove device database creation or synchronization.


## Addendum — 2026-12-16, mobile port priority and route state semantics

The active priority is to port the existing desktop WVD script to the Android APK before expanding unrelated features. Existing task data, combat/resource rules, OCR, farming, overlay and recovery features remain migration requirements, but are not to be described as operational until their Android runtime path is connected and tested.

The route port must proceed from source semantics, not from copying PC emulator coordinates:
1. Preserve each source route row and all optional values.
2. Classify the current screen with fresh visual evidence.
3. Select the route action for that observed level.
4. Resolve destination/template references using Android-calibrated vision assets.
5. Dispatch only through a permissioned Android input adapter.
6. Capture a fresh frame and verify the expected postcondition before advancing the route cursor.

Persistent record limitation remains: repository documentation and SQL migration sources are committed, but no physical phone-local project folder, phone SQLite readback, or GitHub↔device synchronization has been verified in this session.


## Addendum — build installer correction
The 0.086 and earlier 0.087 workflow failures were traced to a bad assumption in the 0.085 patch installer: validate-project.sh is a structural validation script and does not contain app version declarations. The installer now verifies the file exists and appends parser checks without trying to parse or rewrite a version that is not there. The app Gradle version remains explicitly checked at each patch step and again by aapt on the final APK. The same version-agnostic validator handling was applied to 0.086–0.088 installers.

The 0.088 workflow also stages both APK and checksum under the exact 0.088 artifact prefix. Run 49683697476 is the current full-chain validation after these corrections.


## Addendum — 2026-12-16, upstream image and viewport port
- 0.088 imports all 743 PNG templates (17,642,812 source bytes) from the pinned upstream commit 2b4ac9e3472fa969788914af7f439b68aed54f9c. The build generates per-file SHA-256 metadata, packages the upstream GPL-3.0 license, and adds an Android loader that verifies the hash before decoding.
- 0.089 adds an explicit transform from upstream's verified 900x1600 canonical coordinate space into a measured Android viewport. It rejects aspect-ratio distortion and out-of-frame rectangles; it does not assume the phone's full screen is the game viewport.
- 0.089 source and tests are committed in patches/0.089; full build/test run 49683891057 is queued.
- Run 49683697476 is the preceding 0.088 full-chain retry after fixing the validator installer; its result and artifact must still be inspected. No 0.088 or 0.089 APK is claimed here.
- Even after these steps pass, the Android app still needs a real template matcher, automatic/manual viewport calibration UX, route executor connection, permissioned gesture dispatch and fresh-frame post-action verification. No phone install or real game session has been evidenced.


## Addendum — CI failure audit and correction (2026-12-16)
- Full build runs 49683697476 (0.088) and 49683891057 (0.089) both failed in the 0.088 template-loader test step; neither produced a deliverable APK.
- Exact failing test: `UpstreamTemplatePackTest > parsesPinnedFullUpstreamManifest`, reported as `AssertionError at UpstreamTemplatePackTest.java:8`. The test manifest was being written to `app/src/main/src/test/resources` because the importer treated `app/src/main` as the module root.
- Corrected `tools/import_upstream_templates_088.py` to write the fixture to `app/src/test/resources` (the Gradle test-resource path). Fix committed as 49ace6f256a41c75722dad0d7c91ed9055c0e9b4.
- This is a source-level fix only. A new full CI run must pass the template-pack test, all prior migration tests, the viewport tests, APK verification and artifact integrity checks before 0.089 can be called built. No phone install or game runtime verification is implied.


## Addendum — Android template matcher 0.090
- Added `UpstreamTemplateMatcher`: grayscale normalized cross-correlation intended to reproduce the upstream `cv2.TM_CCOEFF_NORMED` visual match semantics and 0.80 acceptance threshold.
- Supports bounded ROI search, coarse sampling followed by full-resolution local refinement, and returns match rectangle, center and confidence. It reports evidence only and has no input dispatch path.
- Synthetic unit tests cover exact match, ROI coordinates, flat-frame/template rejection and invalid dimensions.
- Source, tests, patch installer and workflow test step are committed. Full CI run 49684757657 is in progress; no 0.090 APK or real-device matching result is claimed yet.
- The 0.089 retry run 49684542544 has passed the 0.087 route-transition planner and is currently running the pinned template import/test step after the fixture-path correction. Its final result must still be inspected.


## Addendum — base validator version pin correction
- The retry run 49684542544 successfully passed the 0.088 template import/loader tests and the 0.089 viewport tests, then failed at `Validate project`.
- The log shows the validator stopped on a stale literal assertion for `versionName '0.084'`, while the actual app Gradle version was already 0.089. This was a validator defect, not a Java compile/test failure.
- Added `tools/normalize_project_validator.py`; immediately before validation, it requires exactly one legacy three-digit version assertion and rewrites it to accept the current three-digit version. It does not remove the package-name check or final aapt version verification.
- Workflow integration committed in 2c578dce7d3dcde0aceeb44d0369150748fe24ed. Full rerun 49685060279 includes this correction. It must still pass the complete tests, build, package/signature/alignment checks and artifact verification.


## Addendum — template matcher test exposed a real coarse/refine defect
- Run 49685060279 reached the 0.090 matcher tests after 0.088 template-pack and 0.089 viewport steps passed, but failed `UpstreamTemplateMatcherTest.findsExactTemplateAndReturnsCenter` at the 0.80 acceptance assertion.
- Reproduction showed the highest coarse-grid candidate could be four pixels from the exact match, outside the original three-pixel refinement radius. This was a real algorithm defect, not a flaky build.
- Widened the full-resolution refinement radius from 3 to 6 pixels in commit 9a0118c8cacea2cb792f19ec1fed6ede129fc808. The synthetic case then has the exact location inside the refinement window. A new CI run 49685824605 was queued; it must pass the matcher test and full build before the matcher can be considered CI-verified.
- The 0.091 target-info port now includes an integration test that parses all 62 upstream tasks and all 168 `_TARGETINFOLIST` points, plus direction/ROI/default HUD exclusion tests. Those tests have not yet been confirmed green.


## Addendum — TargetInfo and target-template resolver migration
- 0.091 adds typed desktop TargetInfo semantics: default swipe sequence, four localized swipe directions, custom swipe arrays, chest ROI exclusions, default HUD masking, coordinate-point ROIs, Harken floor-template references, and position/Harken/stair/template detector classification.
- The 0.091 test fixture is the repository's actual `patches/0.071/quest.json`; the integration test expects all 62 tasks and all 168 target points to parse. It also checks every localized direction, custom swipe, ROI variant, and missing-coordinate rejection.
- 0.092 adds manifest-backed resolution for common/zh_CN/en_US target assets, nested identifiers, cursor variants and Harken fallbacks. Its catalog integration test expects every template-backed target and floor marker across the same 168 target points to resolve against the pinned 743-file manifest.
- Latest 0.091 full-chain run after matcher-radius correction: 49685824605. Latest 0.092 full-chain run: 49686035880. Both are still running at last inspection; no artifact is claimed.
