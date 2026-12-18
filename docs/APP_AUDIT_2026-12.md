# App audit — December 2026

Static review of `main` at `2f6ebde` (version 10 / 1.0.4, compile/target SDK 36). Nothing here was run on a device; the fixes in this branch still need `testDebugUnitTest`, `lintDebug` and an API 35/36 emulator pass.

## Play policy: "App must target Android 16 (API 36)"

- The code already targets API 36 (`app/build.gradle.kts`: `compileSdk = 36`, `targetSdk = 36`, since commit `ef018bf`).
- Play Console reports the highest non-compliant target as API 35, so a bundle built before that commit is still live on at least one track (production most likely).
- Fix: upload a signed AAB built from this repository (targetSdk 36) and roll it out to **production**. A testing-track release alone does not clear the warning. The repository is now on version code 11 / 1.0.5 for this production release.
- Deadline: from 31 Aug 2026 Play blocks updates for apps that don't meet the target-API requirement.

## Fixed in this branch

1. **Top bar under the status bar on Android 15+.** Targeting 35+ forces edge-to-edge, but `ServiceSphereTopBar` is a custom `Surface` that never applied status-bar insets, so the logo/title sat under the clock. The theme also set `windowLightStatusBar=false`, giving white status-bar icons on a white bar.
   - `MainActivity`: `enableEdgeToEdge()` with dark icons, so API 26–34 and 35+ behave the same.
   - `ServiceSphereTopBar`: `statusBarsPadding()`.
   - `NavHost`: `consumeWindowInsets(padding)`, so form screens that add `navigationBarsPadding()`/`imePadding()` no longer get double bottom space.
   - `styles.xml`: dropped deprecated `statusBarColor` (ignored on 35+), light status bar on.
2. `ANDROID_16_API_36_MIGRATION.md` still said version 9 / 1.0.3; updated to 10 / 1.0.4.

## Recommendations (not changed)

- **Auto Backup rules are not wired.** `backup_rules.xml` and `data_extraction_rules.xml` exist but the manifest doesn't reference them and both are empty templates. With `allowBackup="true"`, Android backs up the whole app (Room DB with client data, DataStore, files) to the user's Google Drive. That's arguably useful, but it should be a deliberate choice: either wire the files with explicit includes/excludes or set `allowBackup="false"` and rely on in-app export/Firebase sync.
- **R8 enabled for release (Dec 2026).** Play flagged "DEX code optimization below threshold — Obfuscation 0%" on 10 (1.0.4), fix by Feb 2027. Release now uses `isMinifyEnabled = true`, `isShrinkResources = true` and `proguard-android-optimize.txt`; see `app/proguard-rules.pro`. Smoke-test the release build before upload (see the PR test plan).
- **Toolchain age.** Kotlin 2.0.21, Compose BOM 2024.12, Firebase BoM 33.7, Room 2.6.1 all still work on API 36, but they're a year+ old. Plan one upgrade pass (Kotlin 2.2.x → Compose BOM 2025.x → Firebase BoM 34) rather than piecemeal bumps.
- `RELEASE_NOTES.md` has no 1.0.4 entry.
- Repo root holds many QA screenshots/UI dumps; consider moving them to `docs/qa/` or out of git.

## Checked, no issues found

- Permissions: CAMERA, INTERNET, POST_NOTIFICATIONS only; camera feature optional; Photo Picker instead of storage permissions.
- Predictive back: no `onBackPressed` overrides; one AndroidX `BackHandler`.
- Large screens (Android 16 ignores orientation/resizability on ≥600dp): no restrictions declared.
- Reminders: WorkManager, immutable `PendingIntent`, no exact-alarm permission.
- FileProvider: not exported, app-private paths only.
- Room: schema 6 exported, explicit migrations, no destructive fallback.
- Release App Check uses Play Integrity only (`verifyReleaseAppCheckProvider` task).
- RevenueCat key comes from `local.properties`/Gradle property, not source.
