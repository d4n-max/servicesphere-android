# Privacy Policy

Effective date: TODO before release

ServiceSphere is an offline-first Android app for managing field service records such as clients, jobs, quotes, invoices, photo proof, signatures, reminders, PDFs, and local exports.

TODO: Replace support@example.com with your real support email before Play submission.

Contact: support@example.com

## Information You Enter
ServiceSphere may store information that you choose to enter into the app, including:
- Business profile details
- Client contact details
- Job details and notes
- Quote and invoice data
- Photos added as job proof
- Client signatures
- Reminder settings and scheduled reminder data
- Generated PDF files
- Exported JSON or CSV files

## Local Storage and Optional Cloud Features
ServiceSphere is offline-first: records are saved locally first and remain available without an account or internet connection. Signing in, cloud backup, and automatic sync are optional and are disabled until the user enables them.

When a user signs in and chooses backup or sync, Firebase Authentication identifies the account; Cloud Firestore may process structured business records such as clients, jobs, quotes, invoices, and line items; and Firebase Storage may process supported job photos and client signatures. Google/Firebase processes this cloud data under its own terms and privacy practices. ServiceSphere does not implement end-to-end encryption.

Generated PDFs and data export files are created locally on your device. If you choose to share those files or messages through Android's share sheet, the selected receiving app or service may process that information according to its own terms and privacy policy.

## Subscriptions
If subscriptions are enabled, purchase and subscription status may be handled by Google Play and RevenueCat. ServiceSphere may use subscription status to unlock Pro features. Google Play and RevenueCat may process purchase-related data according to their own policies.

## Data Sharing
ServiceSphere does not sell personal data. Cloud processing happens only after the user signs in and explicitly enables optional backup or sync. Data may also be shared when the user exports, sends, or shares content, or when subscription services are used for purchase verification.

## Export and Deletion
ServiceSphere includes in-app tools to export local data and to delete local records from the device. Signing out or disabling sync stops cloud synchronization but does not delete local records or cloud data. Cloud-data deletion is not currently available in the app. Deleting local data does not remove files or messages already shared with other apps, nor cloud data retained by an enabled optional backup/sync account.

Manual cloud backup currently retains the latest backup object for the account/business path until it is replaced by a later backup or removed through Firebase account administration. Do not rely on this technical behavior as a legal retention promise.

## Security
Because ServiceSphere stores records locally, you are responsible for protecting access to your device, backups, exported files, and shared PDFs/messages. Use your device lock screen and avoid sharing exports with untrusted recipients.

## Changes
This policy may be updated before or after release. The current version should be hosted at the privacy policy URL used in Google Play Console.
