# Public WIZ Daphne automation reference review

Reviewed public repository: https://github.com/arnold2957/wvd (wvdas, GPL-3.0).

This is a Windows/desktop automation application. Its README documents useful game-specific design concepts, but its desktop implementation is not directly reusable as an Android app.

## Android-native features to adapt
- Stall/frozen-frame detection and timeout recovery, with evidence before recovery.
- Per-quest profiles separated from global defaults.
- Ordered combat-strategy queues with priority and count.
- Reset stale repeat-action assumptions and rebuild queues after death/revive/restart.
- Recovery hooks after battles/chests, with safe pause if recovery fails.
- Timestamped logs and screenshots for diagnosis.

## Constraints
- Do not port Windows APIs, emulator executable paths, or desktop ADB assumptions.
- Keep interaction behind Android capability adapters; lock the foreground package dynamically.
- Accessibility gesture dispatch means only that a gesture was submitted, not that the game accepted it.
- Require screenshot/state verification before reporting an in-game action as successful.
- No wvdas source code has been copied. If code is later adapted, comply with GPL-3.0.

## Current WVD Pocket gap
Version 0.032 includes macro parsing/running, foreground-target guard, accessibility gesture dispatch, and overlay. It does not yet include game-specific computer vision, battle-state recognition, quest state machines, robust stall detection, or confirmed revive/death recovery. These require implementation and real-device evidence.
