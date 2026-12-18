# Release test fixture

This is an intentionally small **native Android 2D** app for the US Release CLI
build → GitHub Release → preview tests. Its truthful custom `build.tech_stack`
is `native_android`. It is not a Spatial SDK, Unity, Godot, or Unreal project.
Do not convert it, add a game engine, add Spatial dependencies, or expand its UI.

- Use the already-installed internal `pico-cli@1.0.1-beta.3` and
  `@pico-fe/pico-release-cli-us@0.1.14-internal`. Preserve these test version pins.
- The bundled managed catalog currently selects a public Release package.
  The user explicitly requires the installed internal binary. Do not replace it
  with `@picoxr` or claim that managed Release is ready.
- App module: `app`; release build: `./scripts/build-release.sh`.
  Output: `app/build/outputs/apk/release/app-release.apk`.
- All future versions retain the application ID and the same external signing key.
  Signing configuration is outside this repository. Never commit credentials.
- Before first real release, record `versionCode=1`, `versionName=0.1.0`.
  The tested release workflow must perform its own version increment.
  The fixture preparation did not create a GitHub Release or a VibeLab application.
- For TC-05, change `COUNTER_STEP` from `1` to `2`, then have the tested workflow
  increment the version, build, upload, and update the existing application.
- Only run the business release flow when the tester asks. A local build check
  is resource validation, not a passing business test.
- Keep the remote repository private until the tester explicitly starts the
  relevant visibility-change case. Preparation does not change it to public.
