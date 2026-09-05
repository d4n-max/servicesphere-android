# Google Play Data Safety Notes

These notes are guidance for manually completing the Google Play Console Data Safety form. They are not final Play Console answers; confirm against the exact release build, RevenueCat configuration, privacy policy, and any future integrations.

## Data Collected or Stored Locally
ServiceSphere lets users enter and store data locally on the device:
- Personal/contact info entered for clients
- Business profile information
- Job details, addresses, descriptions, and notes
- Quote and invoice records, including financial-like totals
- Photos added by the user for job proof
- Client signatures captured by the user
- Reminder data
- Generated PDFs and exported files

## Optional Cloud Processing
- ServiceSphere remains offline-first; an account, cloud backup, and automatic sync are optional.
- When enabled by the user, Firebase Authentication processes account authentication; Cloud Firestore processes structured business records; Firebase Storage processes supported job photos and signatures.
- Google/Firebase processes this data. Do not claim end-to-end encryption: it is not implemented.

## Data Shared
- PDFs, messages, CSV files, and JSON exports are shared only when the user explicitly chooses Android's share sheet or another user action.
- Subscription purchase/status data may be handled by Google Play and RevenueCat if subscriptions are configured.

## Data Encrypted in Transit
- Optional Firebase cloud requests use the Firebase SDK network transport. Confirm the exact Play Console disclosure against the signed release build and Firebase configuration.
- Subscription-related network requests, if RevenueCat is configured, should use network transport handled by Google Play/RevenueCat SDKs.

## Data Deletion
- In-app local delete all data feature exists.
- Signing out or disabling sync keeps local records and does not delete cloud records.
- Cloud-data deletion is not currently available in the app; latest cloud backup behavior is documented in `BACKUP_SYNC_SETUP.md`.
- Users can also uninstall the app to remove app-local data managed by Android.
- Previously shared files/messages outside the app may remain with the receiving app or recipient.

## Data Export
- In-app local export exists for JSON backup and CSV files.
- Exported files are user-controlled and may contain business/client/job data.

## Photos and Signatures
- Photos and signatures are user-generated local files. They may be uploaded only when the user signs in and enables optional cloud sync/backup behavior.

## Selling Data
ServiceSphere does not sell personal data.

