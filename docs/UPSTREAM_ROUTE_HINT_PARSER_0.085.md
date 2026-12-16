# WVD Pocket 0.085 — safe legacy route hint parsing

## Scope
0.085 adds a strict parser for the optional legacy text field attached to upstream route rows. It recognizes only: input swipe x1 y1 x2 y2 [durationMs].

## Safety contract
- The parser produces inert typed metadata only.
- Coordinates are limited to 0..2000; duration is 50..5000 ms (default 350 ms).
- Shell chaining, taps, Python callback text, unknown commands, malformed numbers and out-of-range values are rejected or classified unsupported.
- Result.isDispatchable() always returns false. This is not a route executor and cannot control the game.
- Route node names such as town, L1, L2 and TradeWaterway remain semantic destination identifiers, not Android actions.

## Tests
JUnit covers accepted swipe syntax, explicit duration, absent hints, malformed/non-text hints, shell injection, unknown commands and coordinate/duration bounds.

## Remaining work
A route state machine must resolve each destination against verified screen state, map coordinates through per-device calibration, request explicit authorized input, capture a fresh frame, and verify the expected transition before advancing. Unknown or ambiguous transitions must pause.
