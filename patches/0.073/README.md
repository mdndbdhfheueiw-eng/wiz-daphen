# WVD Pocket 0.073 — optional accessibility input bridge

## User constraints
- Do not intercept, consume, or block physical touch input.
- No spoken feedback, TextToSpeech, screen reader, touch exploration, or system input/navigation changes.
- Accessibility feedback is visual only; the service does not retrieve window content.
- Only explicit WVD Pocket session commands can request a tap.
- One gesture at a time, minimum 350 ms between tap dispatches, coordinates must be on-screen.
- When the configured game package leaves the foreground, the active automation session is stopped.
- When the service is interrupted/unbound/destroyed, the active session is stopped.

## Android permission boundary
The user must enable the WVD Pocket service manually in Android Settings > Accessibility. The app cannot silently enable or disable a system accessibility service. When the game/emulator exits, WVD Pocket can automatically stop the input session and become idle; the Android accessibility switch remains enabled until the user turns it off in system settings.

## Input API
WvdAccessibilityService.startSession(context, targetPackage) starts a session only for the named foreground package.
WvdAccessibilityService.requestTap(context, x, y) requests one serialized tap.
WvdAccessibilityService.stopSession(context) stops the session.
The service does not currently expose arbitrary swipes, key events, global navigation actions, or text entry.

## Safety status
This patch provides the low-level input bridge only. It does not claim that game-specific coordinates, quest routes, or task actions are calibrated or safe. The task engine must verify OCR state and explicit preconditions before issuing each tap, and must verify the resulting screen state afterward. Unknown state means no action.
