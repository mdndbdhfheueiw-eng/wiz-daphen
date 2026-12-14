# WVD Pocket 0.068 — Task Queue and Verification Coordinator

## Added
- In-memory task queue with unique step IDs.
- Explicit states: pending, ready, verifying, succeeded, retry wait, paused and blocked.
- Safety planner gate is evaluated before a step can become ready.
- A READY step is only eligible for a future executor; this module does not dispatch game input.
- Completion requires positive verification evidence; uncertain outcomes pause instead of counting as success.
- Retry is bounded by the step's configured maximum; duplicate queue IDs are rejected.
- Global pause prevents further preparation.

## Absolute no-ash rule
The coordinator delegates to AutoTaskEngine. Revival, temple revival, Fire After Death and unknown actions remain blocked. There is no override path in the queue. Unknown UI or ash risk pauses.

## Boundary
This is orchestration logic, not a live game controller. No Android Accessibility tap, touch injection, ADB command, or game action is implemented here. An external executor and verified game-state adapter remain separate work and must not bypass the gate.

## Tests
Covers duplicate IDs, no dispatch during preparation, positive-evidence completion, bounded retry, forbidden revival blocking, and global pause/resume.
