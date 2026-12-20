# 0.093 verification ledger (2026-12-20)

## CI run
- Run: https://github.com/mdndbdhfheueiw-eng/wiz-daphen/actions/runs/50576149333
- Run ID: 50576149333
- Job: 156058876378 (build-debug-apk)
- Commit: cc5a021420ea4247fddc21d3acc0504b1b072726
- Overall: FAILURE

## Passed
- Project validation and policy/unit-test steps shown in Actions job completed successfully.
- Assemble Android debug APK: passed.
- APK package/version/signature/alignment verification: passed.
- Stage and upload artifact: passed.
- CI emulator streamed install: `Performing Streamed Install`, `Success`.
- CI emulator launch intent: `Events injected: 1`.

## Failed / inconclusive
- Final shell check searched `dumpsys activity activities` output for exact `com.wvdpocket` text and returned exit code 1.
- This does not prove app launch failed; it proves the specific foreground-activity assertion did not match.
- No screenshot, package state, logcat crash report or alternative activity evidence was captured in that final step.
- Do not call the CI run fully successful or claim foreground launch verified.

## Artifact
- Name: WVDPocket-debug-0.093
- Artifact ID: 17345821184
- Size: 40,887,512 bytes
- SHA-256: a24043312c43b8c107a766e18dc647c14a700533d444c25e9d0e1dffcde787a6
- Expires: 2027-01-19
- Download from the Actions run page's Artifacts section.

## Not tested
- User Vivo V2361GA / Android 14 USB or wireless ADB in the current session.
- APK installation or launch on user's phone.
- Real WIZ Daphne game screen capture, OCR, input, farming, combat or revival.
- Windows Steam adapter.
- Local database initialization/readback and GitHub synchronization.

## Important ADB note
The user ran the read-only BAT helper. Its output ended at:
`ERROR: * daemon not running; starting now at tcp:5037`
The BAT then attempts to download the PowerShell checker from raw.githubusercontent.com. The script itself checks the preinstalled ADB path under %LOCALAPPDATA%\WVDPocket\platform-tools. This run produced no device list and is not evidence that the phone is offline. Avoid asking the user to pair again or toggle USB settings without new evidence.


## Downloaded and inspected artifact archive
- The Actions artifact ZIP was downloaded and inspected in this session.
- ZIP contains exactly the APK and its checksum sidecar.
- Extracted APK: `WVDPocket-debug-0.093.apk`, 65,134,510 bytes.
- Extracted APK SHA-256: `a0513d60d82fb56bc32d33b74f4cfa730ef87600028fdc0039da3d414a46fc3d`.
- File identification recognizes it as an Android package (APK). This confirms the deliverable file exists; it does not establish a successful foreground launch or real-phone compatibility.


## Follow-up CI diagnostic fix
- Commit: d71e84c19431c3aaa7ddf626ab4925b668608edc
- Run: https://github.com/mdndbdhfheueiw-eng/wiz-daphen/actions/runs/50630175417
- Status at last check: queued; no new result yet.
- Changed smoke check to resolve the package launcher, use `am start -W`, save install/launch/package/activity/logcat/screenshot evidence, and upload evidence with `if: always()`.
- The fix is committed but not yet verified by a completed workflow run.

## Latest CI launch-diagnostics revision
- Commit: 4c0abcccd9976981e0e709771c2414b5bd1a1707
- Run: https://github.com/mdndbdhfheueiw-eng/wiz-daphen/actions/runs/50630250192
- Status at last check: queued.
- Follow-up change ensures the launch output, exit code, activity/package dumps, logcat and screenshot are collected before deciding whether launch passed, so a launch failure still leaves diagnostics.
- Previous run 50630175417 was cancelled by the newer workflow run; it is not a test pass or failure of the APK itself.
