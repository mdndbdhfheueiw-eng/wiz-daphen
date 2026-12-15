# WVD Pocket Runtime Memory — schema v2

The additive v2 migration separates project development records from runtime evidence.

## Evidence provenance
- `SIMULATED`: fixtures and unit tests; never count as device/live-game success.
- `DEVICE_TEST`: app verified on a physical device, not necessarily in a live game.
- `LIVE_GAME`: observed while WIZ Daphne is foregrounded and running.
- Validation: `UNVERIFIED`, `CONFIRMED`, `CONTRADICTED`, `OBSOLETE`. Unknown is neither success nor failure.

## Recorded layers
Device and game profiles; runtime sessions; task and step executions; metric samples; OCR observations; categorized failure events; individual recovery attempts; strategy versions, evaluations and experiments; environment events and feedback.

## Metrics
OCR empty rate, field accuracy, confidence and latency; state-transition latency; action confirmation and duplicate-action counts; task completion and false-completion counts; recovery attempts, depth, duration and outcome; capture/service interruptions; foreground/background changes; memory, thermal and power conditions when available. Batch/window samples rather than writing every rendered frame.

## Failure taxonomy
Examples: `OCR_EMPTY`, `OCR_LOW_CONFIDENCE`, `OCR_WRONG_FIELD`, `STATE_UNKNOWN`, `STATE_MISMATCH`, `INPUT_TIMEOUT`, `INPUT_NOT_CONFIRMED`, `CHARACTER_DEFEATED`, `COMBAT_STUCK`, `TASK_STEP_MISMATCH`, `TARGET_NOT_FOUND`, `ITEM_INSUFFICIENT`, `INVENTORY_FULL`, `CAPTURE_INTERRUPTED`, `SERVICE_RESTARTED`, `THERMAL_THROTTLE`, `LOW_MEMORY`, `APP_BACKGROUND`, `PROJECTION_REVOKED`, `OVERLAY_PERMISSION_LOST`.

## Strategy safety
Scores are descriptive, not execution authorization. Keep candidates in `CANDIDATE` or `OBSERVE_ONLY`; require independently confirmed evidence before activation. Unsafe actions or false completion block promotion. Preserve parent versions and rollback capability. Unknown observations do not enter success/failure denominators.

## Privacy and device segmentation
Local-only by default. Avoid storing full screenshots; retain short diagnostic windows only when explicitly enabled. OCR may capture notifications, so collection is opt-in. Compare strategies by device, game channel/build, resolution and coordinate profile; do not pool OurPlay and Google Play evidence without compatibility validation. WAL, foreign keys, busy timeout, transactions and batched writes are recommended.
