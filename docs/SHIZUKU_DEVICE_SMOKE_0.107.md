# Shizuku device smoke test 0.107

This patch adds the official Shizuku API/provider 13.1.5 and a diagnostics screen.

The screen checks Binder availability, app permission, Shizuku UID, and executes only fixed read-only commands:
- id
- getprop ro.build.version.release
- getprop ro.product.model

It does not tap, swipe, capture the game, install packages, or modify settings. UID 2000 means ADB shell; UID 0 means root. A successful CI build proves compilation/package validity only; a real-device pass requires the installed app to display the live command output.

The API/provider coordinates and provider declaration follow the official Shizuku-API guide: https://github.com/RikkaApps/Shizuku-API
