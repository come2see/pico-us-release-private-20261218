#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
cd "$PROJECT_ROOT"

if [[ -n "${RELEASE_TEST_JAVA_HOME:-}" ]]; then
  export JAVA_HOME="$RELEASE_TEST_JAVA_HOME"
else
  PICO_JAVA_CANDIDATES=("$HOME"/.pico/primer-cli/jdk/*/Contents/Home)
  if [[ -x "${PICO_JAVA_CANDIDATES[0]}/bin/java" ]]; then
    export JAVA_HOME="${PICO_JAVA_CANDIDATES[0]}"
  fi
fi
if [[ ! -x "${JAVA_HOME:-}/bin/java" ]]; then
  echo "Set RELEASE_TEST_JAVA_HOME to JDK 17–23." >&2
  exit 2
fi
export PATH="$JAVA_HOME/bin:$PATH"

PICO_TEST_SDK="$HOME/.pico/release-test-resources/android-sdk"
if [[ -n "${RELEASE_TEST_ANDROID_HOME:-}" ]]; then
  export ANDROID_HOME="$RELEASE_TEST_ANDROID_HOME"
elif [[ -f "$PICO_TEST_SDK/platforms/android-35/android.jar" ]]; then
  export ANDROID_HOME="$PICO_TEST_SDK"
fi
if [[ ! -f "${ANDROID_HOME:-}/platforms/android-35/android.jar" ]]; then
  echo "Android SDK Platform 35 is required; set RELEASE_TEST_ANDROID_HOME." >&2
  exit 2
fi
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export GRADLE_USER_HOME="${RELEASE_TEST_GRADLE_USER_HOME:-$HOME/.pico/release-test-resources/gradle}"

exec ./gradlew --no-daemon --console=plain -PrequireReleaseSigning assembleRelease "$@"
