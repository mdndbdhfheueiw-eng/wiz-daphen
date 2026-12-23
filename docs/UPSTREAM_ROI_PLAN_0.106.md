# Calibrated ROI geometry adapter — 0.106

## Change
Adds `UpstreamRoiPlan`, which consumes the 0.105 TargetInfo representation:
- First rectangle maps to the crop rectangle.
- Remaining rectangles map, in original order, to exclusion masks.
- All geometry is transformed from the upstream 900×1600 desktop frame through the existing calibrated viewport transform.
- Duplicate masks are preserved because the desktop source can append the same HUD exclusions twice for chest/default.

## Tests
Tests map chest/null (one crop + six masks), chest/default (one crop + twelve masks), explicit chest ROI, and rejection of point-only ROI.

## Boundary
This module only calculates viewport rectangles. It does not crop/mask bitmap pixels, run template matching, or dispatch touches/swipes. It refuses non-rectangular ROI types rather than guessing.
