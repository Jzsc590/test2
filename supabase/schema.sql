-- Palmetto Smile Studio — Supabase schema
--
-- Run this against a fresh Supabase project (SQL Editor, or `supabase db push`
-- with this file as a migration). It creates every table the app talks to,
-- enables Row Level Security everywhere, and defines policies so that:
--   * the anonymous (public) role used by the app's anon key can only
--     INSERT into patient-submission tables (leads, assessment_submissions,
--     smile_preview_requests, appointments) and SELECT public content
--     tables (pricing_items, services, education_articles, office_config,
--     financing_config) — never read other patients' data;
--   * only authenticated users listed in `staff_profiles` can read/update
--     leads, previews, appointments, and staff_tasks.
--
-- After running this, create the "smile-photos" Storage bucket (private)
-- and apply storage/photo_bucket_policies.sql.

-- ---------------------------------------------------------------------
-- Staff identity
-- ---------------------------------------------------------------------

create table if not exists staff_profiles (
    user_id uuid primary key references auth.users (id) on delete cascade,
    display_name text not null,
    role text not null default 'FRONT_DESK' check (role in ('ADMIN', 'FRONT_DESK', 'CLINICAL')),
    created_at timestamptz not null default now()
);

alter table staff_profiles enable row level security;

create policy "staff can read own profile"
    on staff_profiles for select
    using (auth.uid() = user_id);

-- Convenience function used by every staff-only policy below.
create or replace function is_staff()
    returns boolean
    language sql
    stable
    security definer
    set search_path = public
as $$
    select exists (select 1 from staff_profiles where user_id = auth.uid());
$$;

-- ---------------------------------------------------------------------
-- Public, administrator-configured content
-- (readable by anyone with the anon key; writable only by staff)
-- ---------------------------------------------------------------------

create table if not exists office_config (
    id uuid primary key default gen_random_uuid(),
    practice_name text not null default 'Palmetto Dental Studio',
    phone_number text not null,
    email text not null,
    address text not null,
    booking_url text,
    maps_query text
);

create table if not exists pricing_items (
    id uuid primary key default gen_random_uuid(),
    category text not null check (category in (
        'PROFESSIONAL_WHITENING', 'DENTAL_BONDING', 'PORCELAIN_VENEERS', 'CLEAR_ALIGNERS',
        'DENTAL_IMPLANT', 'CROWN', 'BRIDGE', 'EMERGENCY_EXAMINATION', 'NEW_PATIENT_EXAMINATION', 'CLEANING'
    )),
    display_name text not null,
    starting_price numeric(10, 2),
    estimated_min numeric(10, 2),
    estimated_max numeric(10, 2),
    unit text not null default 'FLAT' check (unit in ('FLAT', 'PER_TOOTH', 'PER_ARCH', 'PER_VISIT')),
    examination_required boolean not null default true,
    financing_available boolean not null default true,
    last_updated timestamptz not null default now(),
    notes text
);

create table if not exists financing_config (
    id uuid primary key default gen_random_uuid(),
    available_terms_months int[] not null default '{6,12,18,24,36,48,60}',
    zero_interest_terms_months int[] not null default '{6,12}',
    example_apr numeric(5, 2) not null default 15.9,
    third_party_provider_name text
);

create table if not exists services (
    id uuid primary key default gen_random_uuid(),
    locale text not null default 'en' check (locale in ('en', 'es')),
    category text not null check (category in ('COSMETIC', 'RESTORATIVE', 'PREVENTIVE', 'IMPLANTS', 'EMERGENCY', 'ORTHODONTIC')),
    name text not null,
    short_description text not null,
    long_description text not null,
    hero_image_url text,
    related_concerns text[] not null default '{}',
    related_pricing_id uuid references pricing_items (id) on delete set null
);

create table if not exists education_articles (
    id uuid primary key default gen_random_uuid(),
    locale text not null default 'en' check (locale in ('en', 'es')),
    title text not null,
    summary text not null,
    body text not null,
    category text,
    hero_image_url text
);

alter table office_config enable row level security;
alter table pricing_items enable row level security;
alter table financing_config enable row level security;
alter table services enable row level security;
alter table education_articles enable row level security;

create policy "anyone can read office_config" on office_config for select using (true);
create policy "staff can write office_config" on office_config for all using (is_staff()) with check (is_staff());

create policy "anyone can read pricing_items" on pricing_items for select using (true);
create policy "staff can write pricing_items" on pricing_items for all using (is_staff()) with check (is_staff());

create policy "anyone can read financing_config" on financing_config for select using (true);
create policy "staff can write financing_config" on financing_config for all using (is_staff()) with check (is_staff());

create policy "anyone can read services" on services for select using (true);
create policy "staff can write services" on services for all using (is_staff()) with check (is_staff());

create policy "anyone can read education_articles" on education_articles for select using (true);
create policy "staff can write education_articles" on education_articles for all using (is_staff()) with check (is_staff());

-- ---------------------------------------------------------------------
-- Patient-submitted data (write-only for anon, read/write for staff)
-- ---------------------------------------------------------------------

create table if not exists leads (
    id uuid primary key default gen_random_uuid(),
    source text not null check (source in ('SMILE_ASSESSMENT', 'EMERGENCY_TRIAGE', 'ASK_A_QUESTION', 'APPOINTMENT_REQUEST')),
    status text not null default 'NEW' check (status in ('NEW', 'CONTACTED', 'SCHEDULED', 'COMPLETED', 'NOT_INTERESTED')),
    first_name text not null default '',
    last_name text not null default '',
    email text not null default '',
    mobile_phone text not null default '',
    preferred_contact_method text,
    preferred_language text not null default 'en',
    patient_status text,
    concerns text[] not null default '{}',
    concern_notes text not null default '',
    is_emergency boolean not null default false,
    emergency_urgency text,
    marketing_source text,
    assessment_draft_id text,
    created_at timestamptz not null default now()
);

create table if not exists assessment_submissions (
    id uuid primary key default gen_random_uuid(),
    lead_id uuid not null references leads (id) on delete cascade,
    payload jsonb not null,
    created_at timestamptz not null default now()
);

create table if not exists smile_preview_requests (
    id uuid primary key default gen_random_uuid(),
    assessment_draft_id text not null,
    lead_id uuid references leads (id) on delete set null,
    interests text[] not null default '{}',
    source_photo_url text,
    status text not null default 'QUEUED_FOR_STAFF' check (status in (
        'QUEUED_FOR_STAFF', 'GENERATING', 'PENDING_STAFF_APPROVAL', 'APPROVED_AND_SENT', 'DECLINED'
    )),
    generated_image_url text,
    generation_provider_id text,
    staff_approved boolean not null default false,
    created_at timestamptz not null default now()
);

create table if not exists appointments (
    id uuid primary key default gen_random_uuid(),
    lead_id uuid references leads (id) on delete set null,
    status text not null default 'REQUESTED' check (status in ('REQUESTED', 'CONFIRMED', 'RESCHEDULED', 'CANCELLED', 'COMPLETED')),
    requested_date date,
    confirmed_date date,
    time_of_day_preference text,
    reason_summary text not null default '',
    is_emergency boolean not null default false,
    created_at timestamptz not null default now()
);

create table if not exists staff_tasks (
    id uuid primary key default gen_random_uuid(),
    title text not null,
    related_lead_id uuid references leads (id) on delete set null,
    is_complete boolean not null default false,
    due_at timestamptz
);

alter table leads enable row level security;
alter table assessment_submissions enable row level security;
alter table smile_preview_requests enable row level security;
alter table appointments enable row level security;
alter table staff_tasks enable row level security;

create policy "anyone can submit a lead" on leads for insert with check (true);
create policy "staff can read leads" on leads for select using (is_staff());
create policy "staff can update leads" on leads for update using (is_staff()) with check (is_staff());

create policy "anyone can submit an assessment" on assessment_submissions for insert with check (true);
create policy "staff can read assessment submissions" on assessment_submissions for select using (is_staff());

create policy "anyone can request a preview" on smile_preview_requests for insert with check (true);
create policy "staff can read preview requests" on smile_preview_requests for select using (is_staff());
create policy "staff can update preview requests" on smile_preview_requests for update using (is_staff()) with check (is_staff());

create policy "anyone can request an appointment" on appointments for insert with check (true);
create policy "staff can read appointments" on appointments for select using (is_staff());
create policy "staff can update appointments" on appointments for update using (is_staff()) with check (is_staff());

create policy "staff can manage tasks" on staff_tasks for all using (is_staff()) with check (is_staff());

-- ---------------------------------------------------------------------
-- Helpful indexes
-- ---------------------------------------------------------------------

create index if not exists idx_leads_created_at on leads (created_at desc);
create index if not exists idx_leads_status on leads (status);
create index if not exists idx_appointments_status on appointments (status);
create index if not exists idx_preview_requests_pending on smile_preview_requests (staff_approved) where staff_approved = false;
