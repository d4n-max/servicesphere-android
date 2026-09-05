# Release Notes

## Version 1.0.3

- Added a Handyman & Maintenance setup option with practical starter job templates for common repair, installation, maintenance, and rental-turnover visits.
- Starter templates add editable local checklists and recommended photo-proof prompts to help document work clearly on site.
- Added common handyman labor, materials, and work-item suggestions without preset prices, so estimates stay under your control.
- Added maintenance-focused appointment and additional-work message templates for clearer client follow-up.
- Updated ServiceSphere for Android 16 compatibility, including API 36 targeting and release-build verification.
- Improved Android test build readiness for more reliable device testing before release.

## Play Console Release Notes — Version 1.0.3

Handyman & maintenance jobs are faster to set up with practical starter templates, checklists, photo-proof prompts, and common work-item suggestions. This update also improves Android 16 compatibility and release reliability while keeping ServiceSphere offline-first.

## Upcoming backup and sync capability
- Added optional Firebase-backed account sign-in, cloud backup, and automatic sync foundations while keeping ServiceSphere offline-first.
- Structured records may be stored in Cloud Firestore; supported photo proof and signatures may be stored in Firebase Storage when the user enables the feature.
- Signing out or disabling sync leaves local records on the device and does not delete cloud data.
- Cloud-data deletion and full restore remain unavailable; these capabilities must not be represented as released until implemented and verified.

## Version 1.0.1
- Added production Firebase Analytics activation tracking for key field service workflows.
- Tracks first client, first job, quote, invoice, photo proof, signature, PDF, and data export milestones without storing personal customer data.
- Added the primary activation event for measuring users who organize their first service job with useful details.
- Improved readiness for Google Search Ads conversion measurement across jobs, clients, quotes, invoices, photo proof, signatures, and PDF export.

## Play Console Release Notes
Improved analytics for field service job management. ServiceSphere now measures key activation milestones like first client, job, quote, invoice, photo proof, signature, PDF export, and local data export without logging customer details.

## Version 1.0.0
- Removed a misleading hamburger icon from the top bar where bottom navigation is the active app navigation model.
- Added Settings actions for rating ServiceSphere on Google Play and reading in-app Help & Support FAQs.
- Added a guided walkthrough for new users and a Settings option to replay it.
- Improved launcher icon spacing and safe-zone rendering.
- Improved app icon assets so the ServiceSphere logo displays cleanly without white corners.
- Restored the original ServiceSphere icon style and improved icon rendering to remove white corners.
- Improved launcher icon safe-zone so the ServiceSphere icon appears correctly in the app drawer.
- Manage clients and service jobs.
- Create quotes and invoices.
- Add line items, tax, discounts, and totals.
- Generate and share PDFs.
- Capture photo proof.
- Capture client signatures.
- Schedule jobs and reminders.
- Send follow-up messages.
- Export or delete local data.
- Optional Pro subscription support.

## Play Console Release Notes
Initial closed testing release of ServiceSphere. Includes clients, jobs, quotes, invoices, PDF sharing, photo proof, signatures, reminders, follow-up messages, subscriptions, and local data export/delete.
