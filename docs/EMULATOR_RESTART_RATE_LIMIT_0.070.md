# WVD Pocket 0.070 — Emulator unresponsive recovery

## Requested behavior
When 10 or more consecutive emulator commands fail to make progress and the emulator is confirmed unresponsive, offer one controlled restart instead of repeatedly tapping a restart control.

## Rate limits and safety
- Require 10 consecutive failed/unresponsive observations; a successful command resets the streak.
- Restart is not allowed while a battle, save/write, loading transition, or other unsafe critical section is active. The caller must provide a positive safe-to-restart decision.
- At most one restart request may be pending; repeated observations cannot create repeated clicks.
- Minimum interval: 5 minutes between confirmed restarts.
- Maximum: 2 confirmed restarts in any rolling 30-minute window; beyond that, pause for review.
- Count a restart only after the host confirms it actually started.
- After a restart, wait for the emulator to recover and verify the app/game state before resuming queued commands.
- Preserve the task queue; never replay a possibly completed command without fresh state verification.

## Implementation boundary
EmulatorRestartPolicy is a deterministic policy module. It does not yet own emulator process lifecycle, Android intents, ADB, accessibility taps, or game input. Real automatic restart requires an authorized host adapter and on-device/emulator testing. This is deliberately not represented as complete functionality.

## Device-first priority
Do not delay installing and launching the current Android APK to add more policy modules. First validate 0.069 on the Android 14 phone, then connect to the actual game and use measured failures to tune the thresholds.
