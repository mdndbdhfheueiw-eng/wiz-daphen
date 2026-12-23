# WVD Pocket task migration — 0.098

## Upstream behavior audited
The pinned quest catalogue contains exactly two `_SPECIALJUNK` callback chains:
- `shiphold-find`: item token `fairy` → `shiphold-fairy`
- `fortress-B8F_entrance`: item token `fairy` → `fortress-B8F_trap`

The desktop README describes these as a special-junk detection handoff: after opening a chest, detect the configured junk item and change to the follow-up task. The desktop script disables repeated/fast chest opening for these tasks to avoid closing the chest UI before item inspection.

## Android port in this patch
- Inspects the full task catalogue for special-junk handoffs.
- Verifies that item token and callback task exist, and rejects missing/self-referencing callbacks.
- Keeps task switching disabled even when metadata is valid. A future implementation must first add reliable inventory OCR, chest-open state verification, and a persisted task-switch transaction.

## Scope
This patch validates the two real callback definitions from the pinned catalogue. It does not yet implement item OCR, chest interaction, or automatic task switching.
