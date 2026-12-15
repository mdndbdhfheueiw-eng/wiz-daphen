# WVD Pocket 0.081 — Combat-resource OCR observations

## Scope
Adds a conservative multilingual parser for Willpower and Reignite values and wires it into the user-authorized MediaProjection OCR callback.

## Labels
Simplified/Traditional Chinese: 意志力, 再起之火. Japanese: いしりょく, 再起の火. English fallback: Willpower, Reignite. Full-width digits, colon and slash are normalized.

## Validation
Willpower current must be 0..cap and cap 90..110. Reignite must be 0..3. Missing, malformed or out-of-range fields remain unknown; no defaults are fabricated.

## Persistence and safety
Observations are written to runtime metric_samples with source OCR_UNVERIFIED. The last parsed snapshot is exposed in app preferences for a future dashboard. This patch does NOT initialize character_resources, spend resources, confirm a revival, or authorize a game action. A verified character-selection and resource-reconciliation flow is required before OCR values can affect spendable balances.

## Tests
JUnit tests cover Simplified Chinese, Traditional Chinese, Japanese, full-width digits, invalid caps, impossible values and absent text.
