# WVD Pocket 0.071 — Upstream Task Catalogue Import

- Source repository: https://github.com/arnold2957/wvd
- Source revision: 363981c1bb41ccd43b14407338d3d47c6b2bf5ae
- Source data: resources/quest/quest.json
- Imported task definitions: 62
- Categories: 主线前三章 6；最新任务 5；主线第四章 10；FFXI联动 9；任务洞窟 14；矿石 7；月常 5；其他 6

The Android app exposes a read-only catalogue screen and persists the selected upstream task ID/name locally. This closes the empty-task-list UI gap.

Execution boundary:
- Catalogue import is not a route/vision/input port.
- Selecting a task records intent only; it does not dispatch taps, movement, combat, item use, revival, or dungeon navigation.
- Each task's target points, floor checks, image/template dependencies, dialogue branches, map assumptions, and callbacks must be ported and tested separately.
- Unknown prerequisites and destructive/ash-risk behavior remain blocked pending safety verification.
- Upstream repository license is GPL-3.0; retain attribution and license notices when redistributing derived material.
