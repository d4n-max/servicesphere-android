# Handyman & Maintenance Starter Pack

## Purpose

This offline-first starter pack helps a solo handyman or property-maintenance business create better documented jobs with less repeated typing. It is a single focused specialization, not a template marketplace.

## Business type

New setup recommends `Handyman & Maintenance`; `General Field Service` remains available. The selection is stored in the existing local DataStore preference. Older installations keep their current selection and therefore retain general behavior unless the owner deliberately changes it.

## Included templates

Minor plumbing repair, fixture installation, door or lock repair, wall repair and touch-up, electrical fixture replacement, property maintenance visit, and rental turnover inspection are available from the optional Start from template picker on a new handyman job. Applying a template only fills an empty title/description and creates independent, editable checklist and photo-requirement rows when the job is saved.

The electrical template intentionally contains no licensing, certification, or compliance claims.

## Common line items

The pack defines labor, materials/supplies, and common-work descriptions such as service call, general labor, plumbing fittings, wall patch repair, furniture assembly, and rental turnover inspection. Defaults never include a price. Custom reusable descriptions are local-only records.

## Checklist and photo requirements

`job_checklist_items` has stable IDs, a completed state, and manual sort order. `job_photo_requirements` is separate from attached `job_photos`; a requirement may reference a photo ID/local URI without owning or deleting the photo. Both remain recommendations, not completion blockers.

## Data safety and migration

Room schema version 6 adds `job_checklist_items`, `job_photo_requirements`, and `common_line_item_templates` through `MIGRATION_5_6`. The migration creates tables and indexes only; it does not alter existing jobs, IDs, photos, invoices, or files. Job deletion removes its checklist and photo-requirement rows. JSON export and delete-all-data include the new data.

## Analytics

The existing analytics abstraction provides privacy-safe event names for specialization selection, template picker/application, checklist completion, photo requirement completion, common line-item addition, custom-template save, and documentation-complete job completion. Event properties must be IDs, counts, specialization, or screen/source only—never names, titles, notes, prices, photos, signatures, or message text.

## Manual QA

1. Clean-install, choose Handyman & Maintenance, and create one job from every template.
2. Edit/reorder/delete checklist items; complete some; restart and confirm persistence.
3. Add photos through the existing picker/camera flow; associate requirements; remove a requirement and verify the photo remains.
4. Complete jobs with missing recommendations and confirm the acknowledgement is optional.
5. Create quote and invoice line items; verify every common item starts with no price; save/reuse a custom item.
6. Confirm quote-to-invoice and job-to-invoice remain explicit actions, then preview and confirm a follow-up before sharing.
7. Export JSON, inspect the three new arrays, delete all data, then upgrade a v5 database and confirm existing records remain.
8. Repeat on a small phone with large font and in airplane mode.

## Known limitations

The current pack is intentionally one vertical. It has no cloud-synced templates, inventory, dispatch, trade marketplace, mandatory documentation, or compliance guarantees.
