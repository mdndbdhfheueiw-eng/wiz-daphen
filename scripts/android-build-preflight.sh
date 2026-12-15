#!/usr/bin/env bash
set -Eeuo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ARCHIVE="$ROOT/wvd-pocket-source-0.049.tar.gz"
FAIL=0
ok(){ printf "[OK]   %s\n" "$*"; }
warn(){ printf "[WARN] %s\n" "$*"; }
fail(){ printf "[FAIL] %s\n" "$*"; FAIL=1; }
printf "WVD Pocket Android build preflight\nRoot: %s\n" "$ROOT"
if [[ -f "$ARCHIVE" ]]; then
  ok "Base source archive exists"
  if tar -tzf "$ARCHIVE" >/dev/null 2>&1; then
    ok "Base source archive is readable"
    LIST="$(tar -tzf "$ARCHIVE")"
    if grep -Eq "(^|/)android-app/settings\\.gradle(\\.kts)?$" <<<"$LIST" && grep -Eq "(^|/)android-app/app/build\\.gradle(\\.kts)?$" <<<"$LIST"; then
      ok "Archive contains Android Gradle project files"
    else
      fail "Archive lacks expected android-app Gradle project files"
    fi
  else
    fail "Base source archive is corrupt or unreadable"
  fi
else
  fail "Missing required base source archive: wvd-pocket-source-0.049.tar.gz"
fi
for path in patches/0.050/LocalLearningDbHelper.java patches/0.050/CombatRuleStore.java patches/0.071/TaskCatalogActivity.java patches/0.071/quest.json patches/0.073/ObservationDashboardActivity.java .github/workflows/build-debug.yml; do
  [[ -f "$ROOT/$path" ]] && ok "Found $path" || fail "Missing $path"
done
if command -v java >/dev/null 2>&1; then ok "$(java -version 2>&1 | head -n 1)"; else warn "Java not installed locally (CI may provision it)"; fi
if command -v gradle >/dev/null 2>&1; then ok "$(gradle --version | grep -m1 '^Gradle ')"; else warn "Gradle not installed locally (CI may provision it)"; fi
SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [[ -n "$SDK" && -d "$SDK" ]]; then
  ok "Android SDK root: $SDK"
  [[ -d "$SDK/platforms/android-35" ]] && ok "Android 35 platform installed" || warn "Android 35 platform missing"
  [[ -d "$SDK/build-tools/35.0.0" ]] && ok "Build Tools 35.0.0 installed" || warn "Build Tools 35.0.0 missing"
  [[ -x "$SDK/platform-tools/adb" ]] && ok "ADB available" || warn "ADB platform-tools missing"
else warn "ANDROID_SDK_ROOT/ANDROID_HOME is not configured locally (CI may provision it)"; fi
if (( FAIL )); then printf "\nPRECHECK FAILED: do not start APK build until source prerequisites are fixed.\n" >&2; exit 2; fi
printf "\nPRECHECK PASSED: source prerequisites exist; environment provisioning/build may proceed.\n"
