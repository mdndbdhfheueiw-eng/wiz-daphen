# WVD Pocket 0.069 — Persistent Safe Task Queue

## Added
- SQLite schema migration from local DB version 5 to version 6.
- Persistent task_queue table records task identity, action, target, payload, state, attempts, safety gate, timestamps and verification note.
- Queue store supports enqueue, ready, external-dispatch acknowledgement, positive-evidence verification, bounded retry, pause/resume and local listing.
- Action allow-list permits only ordinary movement/combat/menu/item actions.
- Revival, temple revival, Fire After Death, UNKNOWN and any unlisted action are rejected before persistence and recorded as safety blocks.
- Queue insertion requires verified UI, ash risk exactly PROVEN_NONE, verified preconditions, configured target and bounded retry count.

## Boundary
TaskQueueStore stores and verifies queue state only. It does not dispatch Android gestures, taps, accessibility commands or ADB input. READY means eligible for a separately implemented executor, not that the game was operated.

## Validation
Pure Java tests cover the action allow-list and strict safety gate. CI also validates the DB migration and store source presence. Actual Android database upgrade and game integration still require device-side validation.