# WVD Pocket Android — Task Port Handoff

Date: 2026-12-22
Upstream pin: `arnold2957/wvd@2b4ac9e3472fa969788914af7f439b68aed54f9c`
Repository branch: `codex/fix-emulator-tcg-smoke-0.093`

## 1. Delivered in this bundle
| Item | Evidence | Status |
|---|---|---|
| Upstream task catalogue | `catalog/quest.json`, upstream Git blob 3ef2bda31f5f26a78250f33ef55622d08e29375e | Imported |
| Task index | `catalog/task-index.json` | 62 entries indexed |
| Task manifest | `catalog/manifest.json` | 168 target points, 150 route steps, 38 legacy swipe hints |
| Route opcode map | `runtime/route-opcode-map.json` | Semantics mapped, dispatch blocked |
| Android typed parser | `patches/0.084/UpstreamTaskDefinition.java` | Parses metadata; `isExecutable=false` |
| Route hint parser | `patches/0.085/UpstreamRouteHintParser.java` | Inert parsing only |
| Lossless route schema | `patches/0.086/UpstreamRouteSchema.java` | Preserves optional fields; not executable |
| Verified-screen planner | `patches/0.087/UpstreamRouteTransitionPlanner.java` | Plans route transition; `mayDispatch=false` |
| Vision foundation | `patches/0.088–0.092` | Template pack, viewport transform, matcher, resolver; live game calibration still needed |

## 2. Coverage facts
- 62 task definitions; categories: 主线前三章 6 / 最新任务 5 / 主线第四章 10 / FFXI联动 9 / 任务洞窟 14 / 矿石 7 / 月常 5 / 其他 6.
- 168 target points; 150 route rows; 38 legacy swipe hints; 2 tasks with special callback metadata.
- These counts describe source data preservation, not end-to-end runnable task coverage.

## 3. Remaining work before claiming executable migration
1. Port every target type to Android vision semantics: target template, ROI, scan direction, floor checks, and target-specific confirmation.
2. Implement all route state transitions with fresh frame evidence and calibrated coordinates.
3. Port destination teleport/map-selection behavior and all L1/L2 dungeon-entry behavior.
4. Implement the 2 special callback tasks and any dialogue/force-stop/return-to-town hooks.
5. Connect a guarded Android input executor to planner output, with explicit permission/lifecycle and action receipts.
6. After every action, capture a fresh frame and verify the expected screen/marker before advancing.
7. Port combat, chest/loot, item pickup, revival/recovery, task loops and stop conditions.
8. Add per-task parity tests and run the entire 62-task suite against deterministic recorded screen fixtures.
9. Verify on Android emulator and then a real phone/game. No real-device run is currently claimed.

## 4. Current CI status (0.094)
GitHub Actions run: https://github.com/mdndbdhfheueiw-eng/wiz-daphen/actions/runs/50734259878
- APK assemble, package/version/signature/alignment checks and artifact upload passed.
- Emulator launch job failed because the CI emulator never completed boot (`Timeout waiting for emulator to boot`). This is an emulator infrastructure failure, not proof that the APK itself crashed or launched successfully.
- No emulator screenshot/foreground evidence artifact was produced.
- No user-phone install or real-game automation test has been verified.

## 5. Non-negotiable safety/accuracy
- Never label catalogue import or route planning as executable migration.
- Never dispatch stale/ambiguous vision targets or uncalibrated desktop coordinates.
- Never deduct willpower until a revival success is observed and confirmed.
- Keep Steam/desktop automation as a separate platform adapter; do not assume Android input code is reusable on Windows.
