# WVD Pocket task migration — 0.096

This patch is the next incremental port layer on the existing 0.093 branch. It does not replace the upstream task catalogue or claim automatic execution.

## What changed
- Adds a lossless behavior profile for each upstream `quest.json` entry.
- Preserves and classifies `_FloorCheck`, `_RTT`, `_SPECIALDIALOGOPTION`, `_SPECIALFORCESTOPINGSYMBOL`, `_SPECIALJUNK`, `_SPECIALJUNK_CALLBACK`, `_TARGETINFOLIST`, and `_EOT`.
- Retains the complete raw task object and enumerates any source fields not yet classified, preventing silent field loss as upstream adds metadata. The pinned 62-task catalogue currently contains 9 floor checks, 13 return-to-town flows and 2 special-junk callbacks; it has 0 per-task `_SPECIALDIALOGOPTION` and 0 `_SPECIALFORCESTOPINGSYMBOL` values, so these optional hooks remain recognized but are not falsely reported as populated.
- Adds a 62-task fixture test and checks that the two special-junk callbacks remain present.

## Honest boundary
This is metadata/behavior-hook preservation, not complete runnable task parity. It does not dispatch map taps, combat, chest opening, dialogues, callbacks, return-to-town, fishing, mining, daily tasks, or recovery actions. All task execution remains disabled pending the dedicated Android task runtime and evidence-backed tests.
