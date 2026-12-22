# US Release Private Fixture

Small Android Spatial app for US Release CLI testing. It uses PICO Spatial SDK
6.3.4 and SpatialUI on PICO OS 6.3 or later. One planar Spatial window displays
the installed version and three pages: Counter (tap Add to count), History (recent
increments, Undo and Clear), and Settings (count step and Reset). The app has no
backend services.

## Build

```bash
./scripts/build-release.sh
```

Output: `app/build/outputs/apk/release/app-release.apk`.

Requires JDK 17–23 (the setup uses the PICO-managed JDK 21), Android SDK Platform
35, Build Tools 36.0.0, and internet access for the first dependency download.
Gradle 8.13 and Android Gradle Plugin 8.13.2 are pinned. The wrapper is included.
The build script can use the PICO test SDK prepared on this machine or explicit
`RELEASE_TEST_JAVA_HOME`, `RELEASE_TEST_ANDROID_HOME`, and
`RELEASE_TEST_GRADLE_USER_HOME` overrides.

## Signing

The release is non-debuggable. The build script requires an external test signing
key. Running `./gradlew assembleRelease` directly without signing properties
produces an unsigned APK for the platform build.
The build reads `~/.pico/release-test-resources/signing.properties` by default.
For another machine, provide `RELEASE_TEST_SIGNING_PROPERTIES` with:

```properties
storeFile=/absolute/path/to/your-test-key.jks
storePassword=your-test-password
keyAlias=release-test
keyPassword=your-test-password
```

The key and signing properties must stay outside this repository. Keep the same
key for all versions of this app. This fixture's key is only for these disposable
test applications.

## Test baseline

- Technical stack: `android_spatial` (PICO Spatial SDK and SpatialUI).
- Application ID: `io.github.come2see.releasefixture.privateapp`.
- Initial `versionCode`: **1**; initial `versionName`: **0.1.0**.
- Initial button behavior: **Add 1**.
- For the version update case, change `COUNTER_STEP` to `2` in `app/build.gradle`.
  Have the tested Skill increment both version fields and retain the app ID/key.
- No GitHub Release, version tag, VibeLab app ID, or submitted review is created
  during fixture preparation.

This repository is a build/upload/upgrade test fixture, not a production app.
Fresh build and package verification do not establish a successful VibeLab release
or an actual headset installation. Those business tests remain with the tester.

Keep this repository private for the initial private-repository cases. The code
is disposable and contains no production data; changing visibility belongs to
the tester's case execution and is not performed during resource preparation.
