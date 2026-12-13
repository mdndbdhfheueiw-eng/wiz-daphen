# Android MVP source delivery 0.044

## Delivered source
- Native Java Android application with package `com.wvdpocket`.
- Main screen and status display.
- Android overlay permission flow and floating on-top panel service.
- Accessibility service registration as a read-only scaffold; no tap/gesture/action dispatch.
- Build validation script and CI archive layout.

## Explicitly not complete
- No OCR, game-state recognition, combat engine, item/relic farming, equipment recognition, FFX mining, offline learning, or wiki data importer.
- No real-device testing on OurPlay or Google Play has occurred.
- No APK is claimed until GitHub Actions produces and verifies the artifact.

## Safety invariant
The absolute no-ash rule remains immutable. This MVP has no revive/temple action implementation. Unknown game state must never trigger an action.
