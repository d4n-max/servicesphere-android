# ServiceSphere Analytics Events

Last updated: July 10, 2026

Firebase Analytics / GA4 is used for production product analytics. Event parameters must not contain client names, phone numbers, email addresses, street addresses, note or document text, signatures, photo paths, or generated file paths.

## Primary GA4 Key Event

Mark `activation_first_job_organized` as the primary GA4 key event and import it into Google Ads as the activation conversion.

| Event | Trigger | First-only | Safe parameters |
| --- | --- | --- | --- |
| `activation_first_job_organized` | A first real job is created or updated with a client, schedule, or useful job detail. Valid trigger paths are first-job onboarding, the normal job form, and job-detail enrichment. | Yes | `source_screen`, `has_client`, `has_schedule`, `has_details`, `job_status` |

## Onboarding Funnel Events

Regular onboarding funnel events are logged by `AnalyticsTracker`. Demo and first-job activation events are logged by `FirebaseActivationTracker`.

| Event | Trigger | First-only | Safe parameters |
| --- | --- | --- | --- |
| `onboarding_started` | The onboarding screen is displayed for the initial app journey. | No | `source` |
| `onboarding_completed` | The user chooses a valid onboarding path and onboarding completion is persisted. | No | `source`, `result` |
| `first_job_started` | The user taps **Create my first job**. | Yes | None |
| `onboarding_demo_started` | The user taps **Explore with a sample job**. This measures CTA intent, not creation success. | No | None |
| `onboarding_demo_completed` | The sample client, job, quote, and line items are successfully created and the sample job ID is persisted. | No | None |
| `onboarding_demo_to_real_job_started` | The user starts creating a real job from a sample-job experience. | No | None |

## Activation Events

All first-only events use the install/workspace-level `tracked_analytics_events` DataStore guard. Alternative valid trigger paths share the same event guard.

| Event | Trigger | First-only | Safe parameters |
| --- | --- | --- | --- |
| `first_client_created` | First successful client creation from first-job onboarding or the normal client form. | Yes | `source_screen` |
| `first_job_created` | First successful real job creation from first-job onboarding or the normal job form. | Yes | `source_screen`, `has_client`, `has_schedule`, `has_details`, `job_status` |
| `activation_first_job_organized` | First real job becomes meaningfully usable from first-job onboarding, job form, or job detail. | Yes | `source_screen`, `has_client`, `has_schedule`, `has_details`, `job_status` |
| `first_job_note_added` | A non-empty internal job note is successfully persisted by a job create or update. Note contents are never logged. | Yes | `source_screen` |
| `first_quote_created` | First successful quote creation. | Yes | `source_screen`, `has_client`, `item_count`, `value_bucket`, `currency` |
| `first_invoice_created` | First successful invoice creation. | Yes | `source_screen`, `has_client`, `item_count`, `value_bucket`, `currency` |
| `first_photo_proof_added` | First successful job photo proof saved from camera or gallery. | Yes | `source_screen`, `photo_source` |
| `first_signature_captured` | First successful job or invoice signature capture. | Yes | `source_screen`, `signature_target` |
| `first_pdf_generated` | First successful quote or invoice PDF generation or share. | Yes | `source_screen`, `document_type` |
| `data_export_created` | A local data export is created successfully. | No | `source_screen`, `export_type` |
| `business_setup_prompt_seen` | The post-activation business-setup prompt becomes visible. | No | None |
| `business_setup_started` | The user opens business setup from the post-activation prompt. | No | None |

## Navigation Events

| Event | Trigger | First-only | Safe parameters |
| --- | --- | --- | --- |
| `screen_view` | A mapped Compose navigation destination becomes active. | No | `screen_name`, `screen_class`, `screen`, `source` |
| `settings_opened` | The mapped Settings destination becomes active. | No | `screen`, `source` |

## Paywall and Purchase Events

| Event | Trigger | First-only | Safe parameters |
| --- | --- | --- | --- |
| `paywall_viewed` | The paywall ViewModel is created for a displayed paywall. | No | `screen`, `source`, `plan` |
| `premium_cta_clicked` | The upgrade CTA is tapped. | No | `screen`, `source`, `plan` |
| `purchase_started` | A valid RevenueCat purchase flow begins. | No | `screen`, `source`, `plan` |
| `purchase_success` | RevenueCat returns an active Pro entitlement. | No | `screen`, `source`, `plan`, `result` |
| `purchase_failed` | Purchase cannot start, fails, returns inactive entitlement, or is cancelled. | No | `screen`, `source`, `plan`, `result`, `error_type` |

## Parameter Notes

`value_bucket` intentionally avoids exact prices. Supported buckets are `zero`, `under_100`, `100_499`, `500_999`, `1000_4999`, and `5000_plus`.

`currency` is the business profile currency code only. It does not include customer, job, quote, or invoice content.
