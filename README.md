# Palmetto Smile Studio

A native Android app for **Palmetto Dental Studio** — a private, no-pressure smile
assessment, general treatment education, transparent pricing, a monthly payment
estimator, and consultation/emergency request flows, backed by Supabase.

This is a real Android Studio project: Kotlin, Jetpack Compose, Material 3, Clean
Architecture (presentation / domain / data), MVVM, Hilt, Room (SQLCipher-encrypted),
Retrofit-free networking via Ktor/[supabase-kt](https://github.com/supabase-community/supabase-kt),
CameraX, the system Photo Picker, WorkManager, and EncryptedSharedPreferences.

## Status and how to verify it

This project was written in a sandboxed environment with **no access to the
Android SDK or to Google's Maven repository** (the outbound network policy blocks
`dl.google.com` and even `services.gradle.org`), so it could not be compiled or run
here. Every file was written carefully and cross-checked with static analysis
(package/import consistency, string-resource coverage across both languages,
duplicate-symbol scanning, XML well-formedness), but **you must open the project in
a current Android Studio and run a Gradle sync + build before trusting it fully.**
Treat the first build as the real verification step, and report back anything that
doesn't compile — most likely culprits are Supabase-kt / Ktor API surface drift
(pinned versions in `gradle/libs.versions.toml`) since that library evolves quickly.

## Getting started

1. **Android Studio**: use a current stable release (Ladybug/Meerkat or newer).
2. **Open the project** at the repository root (this is a single-module project;
   Android Studio will detect `settings.gradle.kts` automatically).
3. **Copy `local.properties.example` to `local.properties`** and fill in:
   - `sdk.dir` (Android Studio usually sets this for you)
   - `SUPABASE_URL` / `SUPABASE_ANON_KEY` (see "Backend setup" below)
   - `OFFICE_PHONE` / `OFFICE_EMAIL` / `OFFICE_ADDRESS` / `OFFICE_BOOKING_URL` —
     **do not ship the app with placeholder office info**
4. **Sync Gradle**, then **Run** on a physical device or emulator (`minSdk 26`).
5. **Run tests**: `./gradlew test` (unit tests) — see `app/src/test`.

Nothing sensitive is hard-coded: Supabase credentials and office contact info are
build-time values from `local.properties`, injected via `BuildConfig` fields (see
`app/build.gradle.kts`). `local.properties` is git-ignored.

## Renaming the package / rebranding

The spec asks for the package name to be configurable before release. To rename
away from `com.palmettodentalstudio.smile`:

1. In Android Studio, right-click the root Kotlin package under
   `app/src/main/java` → **Refactor → Rename** (choose "Rename package"), which
   moves every file and rewrites every `package`/import statement.
2. Update `namespace` and `applicationId` in `app/build.gradle.kts`.
3. Update the `authorities` values in `AndroidManifest.xml` if you changed
   `applicationId` (they use `${applicationId}` placeholders already, so this is
   usually automatic).
4. Replace the placeholder launcher icon
   (`app/src/main/res/drawable/ic_launcher_foreground.xml` /
   `ic_launcher_background.xml`) with the real Palmetto Smile Studio mark.

## Backend setup (Supabase)

1. Create a new project at [supabase.com](https://supabase.com).
2. In the SQL editor, run, in order:
   1. `supabase/schema.sql` — tables, indexes, and Row Level Security policies.
   2. `supabase/storage_policies.sql` — after creating a **private** Storage
      bucket named `smile-photos` (Storage → New bucket → uncheck "Public").
   3. `supabase/seed_content.sql` *(optional)* — sample service/education copy.
      Pricing and office info are intentionally **not** seeded; the app shows a
      "contact the office" message until you insert real rows (see the commented
      examples at the bottom of that file) — the product spec explicitly forbids
      inventing prices.
3. Create at least one staff account: **Authentication → Add user**, then insert
   a matching row into `staff_profiles` (`user_id`, `display_name`, `role`) so
   that account can pass the `is_staff()` check used by every staff-only RLS
   policy. Staff sign-in in the app uses Supabase email/password auth.
4. Copy the project's **Project URL** and **anon public key** (Settings → API)
   into `local.properties`.

The anon key is safe to ship because every table has Row Level Security enabled:
patients (the anon role) can only `INSERT` into `leads`, `assessment_submissions`,
`smile_preview_requests`, and `appointments`, and can only `SELECT` public content
tables (`pricing_items`, `services`, `education_articles`, `office_config`,
`financing_config`). Only authenticated accounts listed in `staff_profiles` can
read or update patient data — see `supabase/schema.sql` for the exact policies.

## Smile preview image generation

Product spec section 14 requires the app to be **provider-agnostic** about
cosmetic image generation and to never fabricate a "generated" result. This is
implemented as `ImagePreviewProvider` (`core/domain/preview/ImagePreviewProvider.kt`);
the default `NoOpImagePreviewProvider` always routes preview requests straight
into the staff review queue (`smile_preview_requests`, staff/previews screen).
To wire up a real generation provider:

1. Implement `ImagePreviewProvider` (or, better, call a Supabase Edge Function
   that talks to your chosen provider server-side, so no API key ships in the
   app).
2. Bind your implementation instead of `NoOpImagePreviewProvider` in
   `core/di/RepositoryModule.kt`.
3. Every generated image is still gated behind staff approval before it is ever
   shown to a patient (`PreviewRepository.approveAndSendPreview`) — do not
   remove that gate.

## Architecture

Single Gradle module, layered by package rather than by Gradle module (permitted
by the product spec when the code stays clearly separated):

```
core/
  model/        Plain Kotlin domain models (no Android deps)
  common/       DataState<T> and other cross-cutting types
  domain/
    repository/ Repository interfaces (what the presentation layer depends on)
    usecase/    Pure, unit-testable business rules (payment calculator, triage,
                educational-options rule engine)
    preview/    Provider-agnostic smile-preview abstraction
  data/
    remote/     Supabase DTOs + safeApiCall wrapper
    repository/ Repository implementations (Supabase + Room)
  database/     Room entities/DAOs, SQLCipher-encrypted AppDatabase
  security/     EncryptedSharedPreferences wrappers, DB passphrase management
  media/        CameraX/Photo Picker image processing (EXIF strip, compression)
  work/         WorkManager PhotoUploadWorker
  di/           Hilt modules
  ui/           Theme, shared composables, navigation graph, enum→string labels
  i18n/         Runtime English/Spanish switching

feature/
  splash, onboarding, home, assessment (the 10-step wizard), emergency,
  services (Explore/education), appointments, settings, staff
```

Screens depend only on ViewModels; ViewModels depend only on domain repository
interfaces and use cases; repository implementations are the only place that
know about Supabase or Room. Composables never touch the database or network
directly.

## Testing

`app/src/test` covers the logic the product spec calls out for testing plus the
local-persistence mapping layer:

- `CalculateMonthlyPaymentUseCaseTest` — zero-interest vs. interest-bearing
  math, down payments, edge cases (zero term, down payment exceeding cost).
- `GetEducationalOptionsUseCaseTest` — the non-diagnostic possibilities rule
  engine never returns a single deterministic "diagnosis."
- `EvaluateEmergencyTriageUseCaseTest` — every triage tier (immediate care /
  contact today / schedule soon / not likely) from the emergency questionnaire.
- `AssessmentDraftJsonTest` — the Room JSON-column round-trip for assessment
  drafts.

## What's here vs. what a real launch still needs

Implemented and functional: the full navigation graph from the spec, the
10-step assessment wizard with Room-backed draft persistence and resume, CameraX
+ Photo Picker capture with EXIF stripping/compression/consent gating, WorkManager
background photo uploads with retry, the emergency triage flow, pricing +
payment estimator, Explore/education content, appointments, staff console
(leads/tasks/previews/settings) gated behind Supabase Auth + RLS, and full
English/Spanish localization of every user-facing string.

Still needed before a real launch: real brand assets (logo, launcher icon,
possibly a licensed typeface) in place of the placeholder mark; populating
`office_config`/`pricing_items`/`financing_config` with Palmetto Dental Studio's
actual numbers; choosing and wiring an `ImagePreviewProvider` if automated smile
previews are desired (staff-review-only works fine without one); a release
signing config and Play Store listing; and a first real build/QA pass in Android
Studio, since this environment could not run one.
