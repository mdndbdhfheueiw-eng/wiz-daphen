# Upstream TargetInfo Coordinate Bounds — 0.104

## Change
The desktop WVD source stores swipe vectors in its 900×1600 reference frame. The Android TargetInfo parser preserved default and custom swipe sequences, but custom vectors were converted to integers without checking that either endpoint remained inside the reference frame.

0.104 adds a strict bounds check to every custom swipe vector:
- x coordinates: 0 through 900
- y coordinates: 0 through 1600
- Negative values and values beyond those limits are rejected with a parse error.
- Every vector in a multi-swipe list is checked; a single invalid vector rejects the complete specification.
- Existing four named directions and default swipe sequences remain unchanged.

## Verification
The new JUnit suite checks negative coordinates, width overflow, height overflow, nested custom sequences, and accepted frame-boundary values. The existing UpstreamTargetInfoTest still parses all 62 task definitions and 168 target points.

## Safety boundary
This is parser validation only. It does not execute swipes, taps, or any other input. Position conversion, live viewport calibration, screenshot evidence and post-action verification remain separate requirements.
