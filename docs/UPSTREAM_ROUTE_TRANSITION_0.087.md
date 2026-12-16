# WVD Pocket 0.087 — Route transition planner

Ports the level-based dispatch semantics from upstream StateEoT into a deterministic Android-side planner:
- town + world => open world map;
- town + EOT => enter edge of town;
- worldmap => select the configured destination template;
- L1/L2 => approach the dungeon entrance and require a separate GotoDung confirmation;
- verified dungeon marker => route complete.

The planner requires fresh, verified screen evidence (confidence at least 0.90 and frame age at most 2500 ms). Unknown, stale, weak or mismatched evidence returns WAIT_FOR_VERIFIED_SCREEN. Plans are inert: mayDispatch is always false. No desktop coordinate is sent to Android and no tap/swipe is emitted.

This ports route decision semantics, not full automation. It still needs the Android visual recognizer/template pack, calibrated coordinate mapping, permissioned input adapter, and fresh-frame post-action verification before game-side execution can be enabled.
