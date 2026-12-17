# Android 16 / API 36 migration

## SDK and version change

- Previous: `compileSdk 35`, `targetSdk 35`, `minSdk 26`, version `7 (1.0.1)`.
- Current: `compileSdk 36`, `targetSdk 36`, `minSdk 26`, version `10 (1.0.4)`.

`10` is the current repository version code. Confirm it is greater than the highest code already uploaded in Play Console before upload; the repository cannot prove Play Console history.

## Toolchain audit

- Android Gradle Plugin: `8.13.2` — retained. This supports API 36.1.
- Gradle wrapper: `9.4.1` — retained; the project synchronizes and compiles with the existing wrapper.
- Launcher JDK: Temurin 17.0.19 — retained. AGP 8.13 requires JDK 17.
- Kotlin plugin: `2.0.21`; KSP: `2.0.21-1.0.28`; Compose BOM: `2024.12.01` — retained because the API-level increase does not require a Kotlin/Compose migration.
- Room `2.6.1`, WorkManager `2.9.1`, Firebase BoM `33.7.0`, RevenueCat `9.23.1`, Activity Compose `1.9.3`, Core KTX `1.15.0` — retained after compile verification. No production dependency upgrade was required solely to compile and target API 36.
- Added existing catalog entries `androidx.junit` and `androidx.espresso.core` to `androidTestImplementation`. This fixes the repository's previously unresolvable instrumentation-test source set; it does not affect the shipped app.

## Android 16 behavior audit

- Edge-to-edge: no `windowOptOutEdgeToEdgeEnforcement` use exists (the opt-out is ignored when targeting 36). `MainActivity` calls `enableEdgeToEdge()` with dark system-bar icons, the custom `ServiceSphereTopBar` pads itself below the status bar, and the `NavHost` consumes the `Scaffold` insets so form screens' `navigationBarsPadding()`/`imePadding()` are not applied twice. Before December 2026 the custom top bar drew under the status bar on Android 15+ and the status-bar icons were white on a white surface.
- Predictive Back: no `Activity.onBackPressed`, `OnBackPressedDispatcher`, or `KEYCODE_BACK` interception exists. The one Compose `BackHandler` (walkthrough) uses the supported AndroidX API.
- Large screens: no manifest orientation, resizability, or aspect-ratio restrictions are declared. No temporary restricted-resizability opt-out was added.
- Photos: uses `PickVisualMedia` plus `TakePicture` with an app-managed FileProvider URI; no broad media/storage permission is declared.
- Reminders: WorkManager unique work, notification channels, runtime notification permission, immutable notification PendingIntent, and notification deep-link navigation remain unchanged.
- Local data: Room remains schema version 6 with explicit migrations 1→6; no destructive migration is used. Files, PDF sharing, export and FileProvider remain app-managed/content-URI based.

## Automated verification

Run from the repository root:

```powershell
.\gradlew.bat --stop
.\gradlew.bat clean
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
.\gradlew.bat assembleRelease
.\gradlew.bat bundleRelease
.\gradlew.bat connectedDebugAndroidTest
git diff --check
```

Record the exact outcomes with the release artifact. `connectedDebugAndroidTest` requires a running API 36 emulator/device.

### This migration pass

- `gradlew --stop` and `clean`: passed.
- `assembleDebug`, `testDebugUnitTest`, and `lintDebug`: passed on API 36.
- `verifyReleaseAppCheckProvider`, `assembleRelease`, and `bundleRelease`: passed.
- `connectedDebugAndroidTest`: Android test APK compiled and packaged, then stopped with `No connected devices`; no device-side test ran.
- `jarsigner -verify` reports `app-release.aab` is unsigned. This is expected: no private release signing config is stored in this repository.
- `git diff --check`: passed.

## API 36 emulator QA

1. Clean-install, complete onboarding, then create/edit a business profile and client.
2. Create/edit a dated job, enable a reminder, receive it, and open the job from the notification.
3. Add camera and Photo Picker proof, capture a signature, then restart and confirm local persistence.
4. Build a multi-line-item quote; convert through the existing quote workflow; generate/preview a quote PDF and generate/share an invoice PDF.
5. Complete a job, preview/confirm a follow-up message, and export JSON/CSV.
6. Rotate every partially completed form; test Back from forms, dialogs, sheets, and details; verify status/navigation bars, keyboard, and sticky actions never hide controls.
7. Repeat on 7-inch and 10-inch tablet emulators, landscape, split-screen/resizable windows, and airplane mode.
8. Open RevenueCat paywall and verify its safe fallback. Test delete-all-data.
9. Upgrade from the published API 35 build and verify all existing Room records, managed photos, signatures, PDFs, and preferences remain.

## Release instructions and limitations

The Gradle project intentionally contains no release signing configuration, keystore, passwords, or Play upload-key material. A signed AAB can only be produced after the owner supplies the private signing configuration through Android Studio or secure local configuration. Confirm the upload key and that version code 10 exceeds every Play Console upload, then upload first to Internal or Closed Testing. A signed API 36 AAB is not itself proof that the Play policy warning is resolved; publish to the required Play track and confirm its status in Play Console.
