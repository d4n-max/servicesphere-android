# ServiceSphere (repo: servicesphere-android)

Offline-first Android workspace for solo tradespeople and small field-service teams: clients, jobs, quotes, invoices, notes, checklists, photos, signatures, reminders, PDFs and a "Today" field-work cockpit. Live on Google Play as `com.servicesphere.app`, version 1.0.4 (versionCode 10).

`README.md` is the overview. `docs/` has specs (PAYWALL_STRATEGY, PRICING_STRATEGY, BACKUP_SYNC_SETUP, PERMISSIONS_AUDIT, PROFESSIONAL_DOCUMENTS, QA_CHECKLIST, RELEASE_READINESS, BUILD_RELEASE_GUIDE...).

## Stack
- Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModels, coroutines; compileSdk/targetSdk 36, minSdk 26, JVM 11
- Room + KSP (schemas exported to `app/schemas/`), DataStore, WorkManager reminders
- Firebase Analytics, Auth, Firestore, Storage, App Check (optional backup/sync); RevenueCat
- Gradle Kotlin DSL with a version catalog (`gradle/libs.versions.toml`)

## Commands (PowerShell)
- `.\gradlew.bat testDebugUnitTest`, `.\gradlew.bat lintDebug`, `.\gradlew.bat assembleDebug`

## Layout
- `app/src/main/java/com/servicesphere/`: `ui/`, `billing/`, `reminders/`, `share/`, `messaging/`, `handyman/` (vertical pack), `activation/`, `appcheck/`, `review/`
- The many `*.png`/`*.xml` files in the repo root are old QA screenshots and UI dumps, not source

## Rules
- The app must stay fully usable offline and without an account. Sync is optional.
- Every Room schema change needs a migration and an exported schema; never use destructive migrations.
- Quote → job → invoice conversions must stay duplicate-safe.
- Never build a release, bump `versionCode` or touch Play Console without Daniel's explicit go-ahead.
