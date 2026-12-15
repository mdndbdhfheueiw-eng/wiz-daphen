# WVD Pocket 0.082 — Conservative OCR conflict handling

- Parse all matching resource readings in a frame, not just the first.
- If repeated readings conflict, leave that resource unknown rather than choosing one.
- Reject negative willpower readings instead of accidentally parsing the positive suffix.
- Validate Reignite denominators: an explicit denominator must be exactly 3; values such as 2/4 are unknown.
- Preserve the 0.081 rule: all OCR values remain OCR_UNVERIFIED and cannot mutate spendable resources or trigger game input.
- Tests cover duplicate conflicts, malformed/negative values and invalid denominators in addition to multilingual/full-width inputs.
