# Upstream route audit and conservative destination semantics 0.102

The pinned imported catalogue contains 62 task definitions and 150 `_EOT` route rows. The 0.102 audit parses every row and fails closed on malformed or unknown rows.

A key correction: an `L1` or `L2` source row is not sufficient evidence that its destination is a dungeon entrance. These rows also encode destinations within dungeon routes. 0.102 therefore classifies them as `LEVEL_DESTINATION`, not `DUNGEON_ENTRANCE`. This removes the earlier overclaim and avoids applying a GotoDung confirmation requirement to every floor transition.

The audit is metadata validation only. It does not execute route commands, touch the screen, infer coordinates, or claim that all route behaviors are implemented. All dispatch remains disabled.
