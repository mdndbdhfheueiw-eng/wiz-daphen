# WVD Pocket 0.061 — Offline learning metric isolation

## Change
The offline candidate engine now calculates outcome metrics per (monster_id, action_id) pair. Previously, grouping all actions for one monster could allow successful observations from one action to hide deaths or failures associated with another action.

## Rules
- Unknown outcomes, missing IDs, and confidence below the configured threshold are excluded.
- NaN confidence is excluded.
- Each monster/action pair receives its own sample count, success rate, and death rate.
- Insufficient samples remain insufficient; unsafe death rate blocks a candidate.
- Candidates remain review-only and are never activated or written into live combat rules.
- This change does not enable data collection; the existing opt-in setting remains required.

## Validation
Added regression tests proving that a safe action cannot mask a dangerous action for the same monster, plus tests for unknown/low-confidence/NaN exclusion and death-rate blocking. GitHub Actions is the authoritative Android compile and unit-test check for this patch.
