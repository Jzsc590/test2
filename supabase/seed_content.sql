-- Optional starter content. Safe to run after schema.sql: it seeds general
-- educational service descriptions and articles (no prices, no office
-- contact info — those must be filled in for real before release, see the
-- office_config / pricing_items template at the bottom of this file).

insert into services (category, name, short_description, long_description, related_concerns) values
    ('PREVENTIVE', 'Cleaning & Checkup', 'Routine cleaning, exam, and a plan tailored to you.', 'Regular cleanings and checkups help catch small concerns before they become bigger ones. Your visit typically includes a professional cleaning, an exam, and time to talk through any questions you have — no pressure, no judgment.', '{}'),
    ('COSMETIC', 'Teeth Whitening', 'Brighten your smile with in-office or take-home options.', 'Professional whitening can lift years of staining safely and evenly, under a dentist''s guidance. We offer both in-office and dentist-supervised take-home options depending on what fits your life.', '{WHITEN_TEETH,REDUCE_VISIBLE_STAINING}'),
    ('COSMETIC', 'Dental Bonding', 'A conservative way to reshape or repair a tooth in one visit.', 'Bonding uses a tooth-colored resin to repair chips, close small gaps, or improve a tooth''s shape — often completed in a single visit with minimal removal of healthy tooth structure.', '{REPAIR_CHIPPED_TOOTH,CLOSE_GAPS,IMPROVE_TOOTH_SHAPE}'),
    ('COSMETIC', 'Porcelain Veneers', 'Thin, custom shells that can transform how your smile looks.', 'Veneers are thin porcelain shells bonded to the front of your teeth. They''re a popular option for people looking for a more complete, natural-looking change — your dentist will discuss whether they''re a fit for you after an exam.', '{IMPROVE_ENTIRE_SMILE,IMPROVE_TOOTH_SHAPE,CLOSE_GAPS}'),
    ('ORTHODONTIC', 'Clear Aligners', 'A discreet way to gradually straighten teeth.', 'Clear aligners gradually shift teeth into place with a series of custom, removable trays. Many patients like that they''re far less noticeable than traditional braces.', '{STRAIGHTEN_TEETH,CLOSE_GAPS}'),
    ('IMPLANTS', 'Dental Implants', 'A long-term option for replacing one or more missing teeth.', 'An implant replaces a tooth root with a small titanium post, topped with a custom crown. It''s one of several ways to replace a missing tooth — your dentist will help you compare it with bridges and partial dentures.', '{REPLACE_MISSING_TOOTH}'),
    ('RESTORATIVE', 'Crowns & Bridges', 'Restoring strength and function to damaged or missing teeth.', 'A crown covers and protects a damaged tooth; a bridge replaces one or more missing teeth using the neighboring teeth for support. Both are common, well-established ways to restore a healthy bite.', '{REPAIR_BROKEN_TOOTH,REPLACE_MISSING_TOOTH,IMPROVE_OLD_DENTAL_WORK}'),
    ('EMERGENCY', 'Emergency Dentistry', 'Same-day attention for pain, trauma, or a dental emergency.', 'Tooth pain, a knocked-out tooth, or a broken restoration can''t always wait. We prioritize emergency requests so you can be seen quickly and get relief.', '{ADDRESS_TOOTH_PAIN}'),
    ('COSMETIC', 'Smile Makeover Consultation', 'A no-pressure conversation about your whole smile.', 'If you''re not sure where to start, a smile makeover consultation brings several options together into one conversation — cosmetic, restorative, or both — based on what matters most to you.', '{IMPROVE_ENTIRE_SMILE,IMPROVE_SEVERAL_TEETH,NOT_SURE}')
on conflict do nothing;

insert into education_articles (title, summary, body, category) values
    ('What to expect at your first visit', 'A calm walkthrough of a new-patient exam.', 'Your first visit usually includes a conversation about your goals and concerns, a gentle exam, and any needed X-rays. There is no obligation to begin treatment the same day — you will always have time to think things over.', 'PREVENTIVE'),
    ('Understanding whitening options', 'In-office vs. take-home whitening, explained simply.', 'In-office whitening is supervised and typically faster; take-home trays let you whiten gradually on your own schedule. Both are guided by a dentist to help protect your teeth and gums.', 'COSMETIC'),
    ('Missing a tooth? Here are your options', 'Implants, bridges, and partial dentures compared.', 'Implants, bridges, and removable partial dentures each replace a missing tooth differently, with different costs, timelines, and maintenance. An exam helps determine which fits your bite and budget.', 'IMPLANTS'),
    ('Dental anxiety is common — here is how we help', 'You are never judged here, and you are always in control.', 'Many patients feel some nervousness about dental visits, and that is completely normal. Tell us what specifically concerns you — pain, needles, sounds, or something else — so we can adjust your visit to help you feel more comfortable.', null)
on conflict do nothing;

-- ---------------------------------------------------------------------
-- office_config / pricing_items / financing_config are intentionally left
-- empty here. The app shows "Contact Palmetto Dental Studio for current
-- pricing information" whenever pricing_items is empty, and falls back to
-- the BuildConfig office values (from local.properties) when office_config
-- has no row — so nothing breaks with this file alone. Fill in real values
-- with statements like the examples below when ready:
--
-- insert into office_config (practice_name, phone_number, email, address, booking_url)
-- values ('Palmetto Dental Studio', '+1-555-555-5555', 'info@palmettodentalstudio.com',
--         '123 Main Street, Suite 100, Yourtown, SC 29000', 'https://palmettodentalstudio.com/book');
--
-- insert into pricing_items (category, display_name, starting_price, estimated_min, estimated_max, unit, examination_required, notes)
-- values ('PROFESSIONAL_WHITENING', 'Professional Whitening', 299.00, 299.00, 599.00, 'FLAT', true, 'In-office or take-home, price varies by method.');
