# WVD Pocket mobile UI adaptation — 0.075

## Direction
Replace the legacy button-stacked entry screen with a native Android mobile shell. The design adapts the desktop WVD GUI's useful information architecture: scrollable grouped settings, collapsible/independent sections, role/strategy cards, and clear separation between general settings and task-specific configuration. It does not shrink the desktop window into a phone screen.

## Navigation
Five persistent destinations:
- Home: game connection, capture status, safe start, key actions.
- Tasks: imported task catalog, item farming, equipment targeting.
- Strategy: combat rules and offline-learning review.
- Data: OCR, observation history, Wiki catalog.
- Settings: capture authorization and legacy migration entry.

## Interaction principles
- One purpose per page; avoid long stacks of unrelated controls.
- Category cards open dedicated feature screens.
- Advanced settings stay behind dedicated pages/expandable groups.
- Do not claim a task is running merely because capture started.
- Capture authorization is explicit and user initiated.
- Existing feature Activities remain reachable during migration.

## Integration status
This shell is an initial navigation/UI layer. The legacy MainActivity and feature Activities remain in the project. The OCR-to-task execution chain, overlay lifecycle, and action verification still require integration and device testing. This patch must not be described as a completed APK or a verified game automation build.
