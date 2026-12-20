# WVD Pocket Windows Wireless ADB Helper

This helper bootstraps Google's Android Platform Tools into %LOCALAPPDATA%\WVDPocket\platform-tools, then guides a user through Android Wireless Debugging pairing and TCP/IP connection.

## User flow
1. On the Android phone, enable Developer options > Wireless debugging.
2. Open Pair device with pairing code and keep that screen open.
3. Double-click Connect-WVDPocket.bat.
4. Enter the pairing IP:port shown on that pairing screen and type the current six-digit pairing code into the hidden prompt. The code is not written to the transcript.
5. Return to the main Wireless debugging screen and enter its IP address & port (this is a different port from the pairing port).
6. The helper runs adb devices -l and only reports success if a device is in device state.

## Safety and verification
- Downloads Platform Tools only from Google's official dl.google.com HTTPS endpoint.
- Does not change Windows PATH or require administrator privileges.
- Does not install an APK, tap the game, or claim gameplay success.
- Logs diagnostic output under %LOCALAPPDATA%\WVDPocket\logs.
- A successful ADB transport is not proof that WVD Pocket is installed or that game capture/control works.
- If the pairing code was previously exposed, cancel that pairing dialog and generate a fresh code before running the helper.
