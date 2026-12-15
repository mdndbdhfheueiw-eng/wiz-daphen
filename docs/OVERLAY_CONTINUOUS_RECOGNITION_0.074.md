# Compact Overlay + Continuous Recognition — 0.074

## User requirement
The game and script control panel should be usable in a compact/floating layout while recognition and task processing continue. Avoid repeated accessibility setup prompts and noisy notifications.

## Architecture
1. **Floating control panel**: Android overlay window; supports compact mode, edge docking, opacity and resize. Hiding the panel must not stop the capture or task service.
2. **Capture service**: user-started MediaProjection session in a foreground service. Capture frames at a controlled rate; use an ongoing low-importance/silent notification channel where supported. Android's required foreground-service disclosure cannot be hidden.
3. **Recognition pipeline**: on-device Chinese OCR (simplified/traditional) plus GameStateParser. Store observations locally. OCR confidence must be calibrated before results can authorize actions.
4. **Task coordinator**: runs independently of panel visibility, consumes recognized states and task queue entries.
5. **Input adapter**: separately authorized Android AccessibilityService gesture dispatcher (or another legitimate supported input mechanism). Avoid reopening Settings during every task; the user enables the service once. Android does not permit an ordinary app to inject arbitrary taps into another app without an authorized mechanism.
6. **Verification**: after every action, inspect a fresh frame and verify the expected state transition before marking success.

## Foreground/background distinction
- Supported first target: game remains the foreground app; WVD Pocket's panel is compact/edge-docked above it. Capture and task processing continue when the panel is collapsed.
- If the game itself is sent to the background/minimized, Android/game may stop rendering, throttle it, or reject touch dispatch. This is device/game-specific and must be tested; never assume arbitrary background touch injection.
- Screen lock, projection revocation, stale frames, game losing foreground, or uncertain recognition => pause action dispatch.

## Implemented in this patch
`BackgroundTaskGate` formalizes the gate:
- Overlay visibility does not block a valid foreground session.
- Game not foreground / capture revoked / stale frame / locked screen => PAUSE.
- Low-confidence or unrecognized OCR => OBSERVE_ONLY.
- Only fresh, recognized, high-confidence foreground observations can pass the action gate. This gate itself does not send gestures.

## Remaining integration work
- Wire MediaProjection OCR output into the gate and task coordinator.
- Add low-noise notification channel and explicit persistent-service lifecycle controls.
- Implement/verify compact panel hide/show, resize and edge docking without stopping services.
- Connect a separately authorized input adapter and independent post-action verification.
- Validate on the user's Android 14 phone with OurPlay and Google Play game builds separately.

## Acceptance tests
1. Collapse panel while game remains foreground: OCR observation cadence continues.
2. Restore panel: task state and capture session remain intact.
3. Lose game foreground: task dispatch pauses immediately.
4. Revoke screen capture or lock device: task dispatch pauses.
5. Inject uncertain/low-confidence OCR: observation only, no action.
6. Confirm a low-importance silent notification is used where Android permits; system-required service disclosure remains visible.
7. Demonstrate actual game state changes before marking any action successful.
