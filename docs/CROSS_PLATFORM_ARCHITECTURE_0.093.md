# WVD cross-platform architecture target (0.093)

## Product scope

WVD is a shared game-automation project with two first-class runtime targets:

1. Android WIZ Daphne, including OurPlay and Google Play installations.
2. Native desktop WIZ Daphne launched through Steam (Windows is the first desktop implementation target).

The existing upstream WVD desktop/emulator workflow remains a compatibility source and must not be silently discarded. Emulator support is a distinct adapter, not a substitute for native Steam support.

## Shared core

Keep game-independent and platform-independent behavior in a shared core:

- Typed quest/task catalog and route DSL parsing.
- Route transition planning and task lifecycle/state machine.
- Target semantics (TargetInfo), template identifiers and locale fallback.
- Combat decision rules and resource ledger/policies.
- Safety gates, retry budgets, timeouts, evidence requirements and audit events.
- Versioned task/data formats and deterministic unit tests.

The core must not import Android classes, Android Accessibility APIs, ADB classes, Windows APIs, Steam APIs, screen-capture APIs, or desktop input libraries. It consumes normalized observations and emits proposed actions; it does not directly control a device.

## Platform adapters

### Android adapter
- MediaProjection capture and Android permission/session lifecycle.
- Android display/rotation/inset/viewport calibration.
- Overlay window, edge docking and resize/scale controls.
- Accessibility/gesture dispatch behind explicit permission and safety gates.
- Package/process selection for OurPlay and Google Play variants.

### Steam desktop adapter
- Detect and bind to the selected WIZ Daphne Steam game window/process.
- Capture the game client area, accounting for DPI scaling, window borders, resolution changes and display selection.
- Calibrate game-client coordinates independently from desktop coordinates.
- Translate approved normalized actions into desktop mouse/keyboard input.
- Detect focus loss, pause/menu/dialog states and minimize/restore conditions; stop rather than click blindly.
- Do not assume Steam launch implies a stable executable path or that window coordinates equal game coordinates.

Windows is the first native Steam target. Keep the adapter boundary portable so Linux/Steam Deck can be assessed separately; do not claim those targets are implemented until their capture/input adapters and CI tests exist.

### Emulator adapter
- Preserve the upstream WVD ADB/emulator connection and task behavior where applicable.
- Use its own capture, coordinate calibration and input implementation.
- Never reuse emulator coordinates as Android-native or Steam coordinates without calibration.

## Normalized contracts

The shared core should work with normalized data contracts such as:

- FrameObservation: timestamp, platform/session ID, viewport dimensions, rotation, image/evidence reference and capture health.
- TargetEvidence: target ID, template ID, confidence, matched bounds/center, ROI provenance and exclusion-mask status.
- ProposedAction: semantic action, normalized target/gesture, preconditions, timeout and unique action ID.
- ActionReceipt: accepted/rejected/dispatched/unknown result, platform error and timestamp.
- PostActionVerification: expected state transition, observed state, confidence and pass/fail/unknown.

A dispatch is not success. The core must wait for a fresh post-action observation and verify the expected state transition. Unknown or stale evidence must stop the task.

## Coordinate and perception invariants

- Desktop upstream 900x1600 coordinates are source semantics only; they are not device coordinates.
- Every adapter maps through its own calibrated viewport transform.
- ROI exclusions must be preserved as masks/regions, not discarded when searching a large rectangle.
- Point ROIs, floor-template references, cursor variants and locale fallbacks must remain explicit.
- A target match is visual evidence only. It does not prove the target is actionable or that an action succeeded.
- Never port the desktop random-grid fallback taps to mobile or Steam.

## Build and verification strategy

- Keep Android Gradle/APK CI independent from desktop adapter CI.
- Add shared-core deterministic tests that run without a game client.
- Add adapter unit tests using synthetic frames and mocked input backends.
- Add desktop Windows CI for compile/package and adapter tests before claiming Steam readiness.
- Real-game smoke tests must separately record game version, platform, resolution, capture method, input method, observed result and logs.
- Label every status accurately: source committed, unit tests passed, CI build passed, artifact verified, installed, game smoke-tested.

## Current verified boundary (as of 0.092 work)

The Android repository has imported the upstream task/target metadata and pinned 743 image templates, plus parsers, route planning, viewport mapping, template matching and target-template resolution work. These are foundation components.

The current Android target modules are not yet a complete live route/action/verification chain. The target-template resolver resolves asset paths; it does not dispatch input. The matcher provides evidence; it does not prove game-state transitions. The 0.092 APK must not be called delivered until the corrected CI run produces and verifies the actual APK artifact.

No native Steam adapter, Windows packaging, Steam-window capture/input integration, or Steam real-game test is verified by this document. This file establishes the required architecture and acceptance boundary; it is not evidence those implementations already exist.
