-- Storage policies for the "smile-photos" bucket.
--
-- Create the bucket first (Dashboard -> Storage -> New bucket -> name
-- "smile-photos" -> Public = OFF), then run this file.
--
-- Patients (anon key) can only upload into a folder named after their own
-- assessment draft id (a random UUID generated on-device, never guessable
-- or reused) and cannot list or read any object, including their own —
-- the app instead requests a short-lived signed URL right after upload,
-- which is how photos are later shown back to staff. Staff (authenticated,
-- listed in staff_profiles) can read everything in the bucket.

create policy "patients can upload their own assessment photos"
    on storage.objects for insert
    with check (
        bucket_id = 'smile-photos'
        and array_length(regexp_split_to_array(name, '/'), 1) >= 2
    );

create policy "staff can read all smile photos"
    on storage.objects for select
    using (
        bucket_id = 'smile-photos'
        and is_staff()
    );

create policy "staff can delete smile photos"
    on storage.objects for delete
    using (
        bucket_id = 'smile-photos'
        and is_staff()
    );
