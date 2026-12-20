# WVD Pocket 0.095 — Free ChatGPT / Claude handoff

## User billing constraint
The user explicitly requires using the free quota in the official ChatGPT and Claude mobile apps and does not want separate paid API usage or API keys.

## Implemented handoff
- A native Android page assembles the latest on-device OCR text, parsed state, capture status, timestamp and last OCR error.
- The prompt is editable and is filtered for common key/token/password patterns before sharing.
- Android Sharesheet allows the user to choose an installed ChatGPT or Claude app if it appears as a supported text-sharing target.
- A copy-to-clipboard fallback is available.
- WVD Pocket registers as an Android text-share target. A user can share a ChatGPT/Claude response back to WVD Pocket, where it is saved locally; manual paste and save are also available.
- The user reviews and sends the content inside the official app, then copies the answer back manually.

## Explicit limitations
This is a user-mediated free-app handoff, not a direct machine-to-machine API integration. The APK does not access ChatGPT/Claude login cookies, app databases, private chat history, or free-plan quota endpoints. Android app sandboxing prevents WVD Pocket from silently reading another app's response. There is no API key and no model API network call in this feature.

## Validation
Unit tests cover prompt content, secret-like string redaction, and bounded payload length. CI must additionally build and install the APK. Whether a given installed official app appears in the system share panel depends on that app's supported Android share intents and installed version; this must be verified on a real phone.
