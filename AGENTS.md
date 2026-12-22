# Release test fixture

This is an intentionally small **Android Spatial** app for the US Release CLI
build → GitHub Release → preview tests. Its `build.tech_stack` is
`android_spatial`. Keep the counter, history, and settings in one PICO Spatial
window, with SpatialUI and `PicoTheme`.

- Keep the internal `pico-cli@1.0.1-beta.3` and its matching
  `pico-general-agentic-tools@1.1.1-beta.3` Skill bundle pinned.
- On 2026-12-22, the tester explicitly authorized installing and using the
  catalog-selected public `@picoxr/pico-release-cli-us@0.1.14` for the original
  managed workflow. This supersedes the previous internal-only Release rule.
  Managed Auth and Release were verified `ready`; recheck the catalog when needed.
- Resolve Release through `pico-cli tool list --format json` and the provider
  Skill. When `onPath` is false, use `pico-cli tool exec pico-release <args...>`.
  The separately installed `/opt/homebrew/bin/pico-release-cli-us` is still
  `0.1.14-internal`; do not accidentally substitute it for the managed public
  package. Record the actual package/version in test evidence; public results do
  not independently certify the internal artifact.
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

<!-- pico-cli:plugin-context:pico-spatial-agentic-tools:start -->
## Plugin Context

### Spatial Accessibility Runtime Fast Path

For gameplay or a business goal, load the `spatial-accessibility` Skill directly.
Reject requests requiring real-time reactions before code, device queries or dispatch.
Unknown scenes fail closed. A supplied source-proven static initial state uses one goal
call without an extra setup query; cosmetic NPC movement alone does not reject the task.

For a clear single action, when project instructions already declare the CLI entry, device,
package, target and action arguments, use this fast path:
- execute exactly one declared `interact act` command, one `interact route` command for a
  Contract-declared cross-surface target, or one `interact batch` command for multiple
  ordered actions;
- do not read additional plugin context, invoke a Skill, inspect source, query first, call
  `--help`, or repeat a performed mutation;
- use `--action <string-key>` and `--arguments '<json-object>'`; never use `--args`,
  `--key`, or put JSON after `--action`;
- append `--refresh never --compact --format json` for local transform actions;
- return dispatch results separately from application goal completion; `performed` is not
  completion evidence.

Exact single-action shape:

```bash
pico-cli interact act --device <serial> --package <package> \
  --semantic-id <semantic-id> --action <string-key> \
  --arguments '<json-object>' --refresh never --compact --format json
```

Exact cross-surface shape:

```bash
pico-cli interact route --device <serial> --project <app-project> \
  --component <contract-id> --action <string-key> \
  --arguments '<json-object>' --compact --format json
```

For development, authoring, audit, unknown targets or arguments, ambiguity, or runtime failure, read `./PICO-SPATIAL-AGENTIC-TOOLS.AGENTS.md` for the full PICO Spatial plugin guidance.
<!-- pico-cli:plugin-context:pico-spatial-agentic-tools:end -->
