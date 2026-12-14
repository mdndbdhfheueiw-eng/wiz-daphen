# WVD Pocket 0.067 — Automatic Task Step Engine

## Scope
This increment adds a deterministic task-step decision core. It is a planner only: it returns a decision and does not send taps, touch events, accessibility actions, or game commands.

## Execution gate
A normal step can be proposed only when the UI state is verified, ash risk is explicitly classified as none, preconditions are verified, a configured target and stable step ID exist, and retry bounds are not exhausted. Duplicate in-flight actions wait for observed progress. Ambiguous or unknown state pauses for review.

## Absolute revival exclusion
REVIVE, TEMPLE_REVIVE, and FIRE_AFTER_DEATH are explicit forbidden action values. UNKNOWN is also blocked. They cannot be enabled by a profile, retry policy, learning result, fallback route, or UI toggle. The engine does not provide an execution path for revival. This implements the project’s absolute no-ash requirement.

## FFX fallback relationship
The existing FFX fallback remains a separate planner and requires a proven stuck state, configured team, unlocked mine, safe interruption and saved checkpoint. Switching to FFX does not relax the revival exclusion. Combat recovery remains paused if safety cannot be established.

## Validation
JUnit tests cover ordinary verified steps, all revival variants, unknown actions, uncertain UI, unknown ash risk, duplicate action suppression, retry exhaustion, missing target and missing step ID. APK build must run the full unit-test suite before assembly.

## Not yet proven
No live game input or end-to-end OurPlay / Google Play Daphne session is claimed. OCR recognition quality, actual game UI mappings, configured party/route data, and real device compatibility still require device-side validation.
