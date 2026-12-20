# WVD Pocket 0.094 — refresh to current upstream task snapshot

## Source pin
- Repository: https://github.com/arnold2957/wvd
- Branch: `master`
- Exact source commit: `10788dd0ed2c78e4d2df4931df7cdb4cbfaf30d8`
- Upstream quest file SHA: `775ed86826c576b93f66eb78507b5af933c2d981`

## Imported content
- 63 task definitions (up from 62 in the previous Android snapshot).
- 170 target points (up from 168).
- 153 route rows (up from 150).
- 2 special-junk task transition callbacks.
- Adds the `RRT` route/task definition and its prerequisites in the source metadata.
- The new upstream image revision adds five PNG templates: RRT map/entrance in Chinese and English, and `dispatch_again`.

## Important execution boundary
This update removes stale task and vision-asset snapshots and refreshes the Android catalogue and template manifest. It makes the parser and target-template coverage tests validate against the current upstream source. It does **not** mean all 63 tasks are already executable on a phone. Desktop-specific Python callbacks, OpenCV state transitions, route interaction, dialog branches, and combat logic still need Android adapters and end-to-end verification.

## Validation added
The 0.094 build checks:
1. all current task definitions parse;
2. all 170 target rows map to a supported target-info shape;
3. every template-backed target resolves in the pinned template pack;
4. the template manifest matches all 748 PNG files and total byte size;
5. the APK version is 0.094 and follows the ordinary signing/alignment/emulator smoke checks.

Unknown/unsupported task opcodes remain blocked rather than guessed.
