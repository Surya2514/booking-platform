-- V2__seed_data.sql
-- Seed data for local development and testing
-- Covers: 4 movies · 2 cities · 2 theatres · 4 screens · seats · shows · sample bookings

-- ─── Movies ───────────────────────────────────────────────────────────────────

INSERT INTO movies (title, genre, language, duration_minutes, description, poster_url, status) VALUES
('Interstellar Reborn',   'Sci-Fi',   'English', 169, 'A crew of astronauts travel through a wormhole in search of a new home for humanity.',        'https://cdn.xyz.com/posters/interstellar-reborn.jpg',   'NOW_SHOWING'),
('Kalki 3.0',             'Action',   'Hindi',   152, 'The divine avatar returns to restore cosmic order in a dystopian future India.',              'https://cdn.xyz.com/posters/kalki-3.jpg',               'NOW_SHOWING'),
('The Silent Algorithm',  'Thriller', 'English', 118, 'A rogue AI begins manipulating global financial markets. One analyst notices the pattern.',   'https://cdn.xyz.com/posters/silent-algo.jpg',           'NOW_SHOWING'),
('Yaar Anmulle Returns',  'Comedy',   'Punjabi', 134, 'Three friends reunite after a decade for one last road trip across Punjab.',                  'https://cdn.xyz.com/posters/yaar-anmulle.jpg',          'COMING_SOON');

-- ─── Theatres ─────────────────────────────────────────────────────────────────

INSERT INTO theatres (name, city, address, pincode) VALUES
('PVR Cinemas - Phoenix Mall',  'Mumbai',  'Phoenix Mills, Lower Parel, Mumbai',           '400013'),
('INOX - Forum Mall',           'Mumbai',  'Forum Shopping Mall, Koregaon Park, Mumbai',   '400001'),
('PVR - Ambience Mall',         'Delhi',   'Ambience Mall, Vasant Kunj, New Delhi',        '110070'),
('Cinepolis - DLF Avenue',      'Delhi',   'DLF Avenue, Saket, New Delhi',                 '110017');

-- ─── Screens ──────────────────────────────────────────────────────────────────
-- theatre 1 (PVR Phoenix Mumbai): 2 screens
-- theatre 2 (INOX Forum Mumbai): 1 screen
-- theatre 3 (PVR Ambience Delhi): 2 screens
-- theatre 4 (Cinepolis DLF Delhi): 1 screen

INSERT INTO screens (name, total_seats, theatre_id) VALUES
('Audi 1',   120, 1),   -- screen_id 1
('Audi 2',    80, 1),   -- screen_id 2
('Screen 1',  60, 2),   -- screen_id 3
('Audi A',   140, 3),   -- screen_id 4
('Audi B',    90, 3),   -- screen_id 5
('Screen 1', 100, 4);   -- screen_id 6

-- ─── Seats ────────────────────────────────────────────────────────────────────
-- Layout per screen:
--   Audi 1 (120 seats): Rows A–D = REGULAR (10 each), Rows E–H = PREMIUM (10 each), Rows I–L = RECLINER (10 each)
--   Audi 2 (80 seats):  Rows A–D = REGULAR (10 each), Rows E–F = PREMIUM (10 each), Rows G–H = RECLINER (10 each) [80 total but we use 8 rows × 10]
--   Screen 1 INOX (60): Rows A–C = REGULAR (10 each), Rows D–F = PREMIUM (10 each)
--   Audi A (140 seats): Rows A–E = REGULAR (10 each), Rows F–I = PREMIUM (10 each), Rows J–N = RECLINER (10 each)
--   Audi B (90 seats):  Rows A–E = REGULAR (10 each), Rows F–H = PREMIUM (10 each), Row I = RECLINER (10)
--   Screen 1 Cinepolis: Rows A–E = REGULAR (10 each), Rows F–J = PREMIUM (10 each)

-- Helper: generate seats for a screen as a bulk insert

-- Screen 1: Audi 1 — 120 seats (rows A–L, 10 seats each)
INSERT INTO seats (row_label, seat_number, category, screen_id)
SELECT row_label, s, category, 1
FROM (
    SELECT unnest(ARRAY['A','B','C','D']) AS row_label, 'REGULAR'  AS category
    UNION ALL
    SELECT unnest(ARRAY['E','F','G','H']),               'PREMIUM'
    UNION ALL
    SELECT unnest(ARRAY['I','J','K','L']),               'RECLINER'
) rows,
generate_series(1, 10) AS s;

-- Screen 2: Audi 2 — 80 seats (rows A–H, 10 seats each)
INSERT INTO seats (row_label, seat_number, category, screen_id)
SELECT row_label, s, category, 2
FROM (
    SELECT unnest(ARRAY['A','B','C','D']) AS row_label, 'REGULAR'  AS category
    UNION ALL
    SELECT unnest(ARRAY['E','F']),                       'PREMIUM'
    UNION ALL
    SELECT unnest(ARRAY['G','H']),                       'RECLINER'
) rows,
generate_series(1, 10) AS s;

-- Screen 3: INOX Screen 1 — 60 seats (rows A–F, 10 seats each)
INSERT INTO seats (row_label, seat_number, category, screen_id)
SELECT row_label, s, category, 3
FROM (
    SELECT unnest(ARRAY['A','B','C']) AS row_label, 'REGULAR' AS category
    UNION ALL
    SELECT unnest(ARRAY['D','E','F']),              'PREMIUM'
) rows,
generate_series(1, 10) AS s;

-- Screen 4: Audi A Delhi — 140 seats (rows A–N, 10 seats each)
INSERT INTO seats (row_label, seat_number, category, screen_id)
SELECT row_label, s, category, 4
FROM (
    SELECT unnest(ARRAY['A','B','C','D','E'])       AS row_label, 'REGULAR'  AS category
    UNION ALL
    SELECT unnest(ARRAY['F','G','H','I']),                         'PREMIUM'
    UNION ALL
    SELECT unnest(ARRAY['J','K','L','M','N']),                     'RECLINER'
) rows,
generate_series(1, 10) AS s;

-- Screen 5: Audi B Delhi — 90 seats (rows A–I, 10 seats each)
INSERT INTO seats (row_label, seat_number, category, screen_id)
SELECT row_label, s, category, 5
FROM (
    SELECT unnest(ARRAY['A','B','C','D','E']) AS row_label, 'REGULAR'  AS category
    UNION ALL
    SELECT unnest(ARRAY['F','G','H']),                      'PREMIUM'
    UNION ALL
    SELECT unnest(ARRAY['I']),                              'RECLINER'
) rows,
generate_series(1, 10) AS s;

-- Screen 6: Cinepolis Screen 1 — 100 seats (rows A–J, 10 seats each)
INSERT INTO seats (row_label, seat_number, category, screen_id)
SELECT row_label, s, category, 6
FROM (
    SELECT unnest(ARRAY['A','B','C','D','E']) AS row_label, 'REGULAR' AS category
    UNION ALL
    SELECT unnest(ARRAY['F','G','H','I','J']),              'PREMIUM'
) rows,
generate_series(1, 10) AS s;

-- ─── Shows ────────────────────────────────────────────────────────────────────
-- Using CURRENT_DATE so shows are always "today/tomorrow" relative to when seed runs.
-- Mix of: morning / afternoon (eligible for 20% discount) / evening shows
-- Movies:  1=Interstellar Reborn  2=Kalki 3.0  3=The Silent Algorithm  4=Yaar Anmulle (coming soon — no shows)

INSERT INTO shows (movie_id, screen_id, show_date_time, base_price, status, available_seats) VALUES

-- PVR Phoenix Mumbai — Audi 1 (screen 1, 120 seats)
(1, 1, CURRENT_DATE + TIME '09:30:00', 250.00, 'SCHEDULED', 120),   -- show 1  morning
(1, 1, CURRENT_DATE + TIME '13:00:00', 250.00, 'SCHEDULED', 120),   -- show 2  afternoon (20% off eligible)
(1, 1, CURRENT_DATE + TIME '17:00:00', 250.00, 'SCHEDULED', 120),   -- show 3  afternoon (17:00 — still eligible)
(1, 1, CURRENT_DATE + TIME '20:30:00', 250.00, 'SCHEDULED', 120),   -- show 4  evening
(2, 1, CURRENT_DATE + TIME '10:00:00', 200.00, 'SCHEDULED', 120),   -- show 5  Kalki morning
(2, 1, CURRENT_DATE + TIME '14:00:00', 200.00, 'SCHEDULED', 120),   -- show 6  Kalki afternoon

-- PVR Phoenix Mumbai — Audi 2 (screen 2, 80 seats)
(3, 2, CURRENT_DATE + TIME '11:00:00', 180.00, 'SCHEDULED', 80),    -- show 7  Silent Algo morning
(3, 2, CURRENT_DATE + TIME '15:30:00', 180.00, 'SCHEDULED', 80),    -- show 8  Silent Algo afternoon
(3, 2, CURRENT_DATE + TIME '19:00:00', 180.00, 'SCHEDULED', 80),    -- show 9  Silent Algo evening

-- INOX Forum Mumbai — Screen 1 (screen 3, 60 seats)
(1, 3, CURRENT_DATE + TIME '12:30:00', 220.00, 'SCHEDULED', 60),    -- show 10 Interstellar afternoon
(2, 3, CURRENT_DATE + TIME '16:00:00', 190.00, 'SCHEDULED', 60),    -- show 11 Kalki afternoon
(2, 3, CURRENT_DATE + TIME '20:00:00', 190.00, 'SCHEDULED', 60),    -- show 12 Kalki evening

-- PVR Ambience Delhi — Audi A (screen 4, 140 seats)
(1, 4, CURRENT_DATE + TIME '09:00:00', 300.00, 'SCHEDULED', 140),   -- show 13 morning
(1, 4, CURRENT_DATE + TIME '13:30:00', 300.00, 'SCHEDULED', 140),   -- show 14 afternoon
(1, 4, CURRENT_DATE + TIME '21:00:00', 300.00, 'SCHEDULED', 140),   -- show 15 evening
(2, 4, CURRENT_DATE + TIME '16:30:00', 280.00, 'SCHEDULED', 140),   -- show 16 Kalki afternoon

-- PVR Ambience Delhi — Audi B (screen 5, 90 seats)
(3, 5, CURRENT_DATE + TIME '11:30:00', 260.00, 'SCHEDULED', 90),    -- show 17 Silent Algo morning
(3, 5, CURRENT_DATE + TIME '14:30:00', 260.00, 'SCHEDULED', 90),    -- show 18 Silent Algo afternoon
(3, 5, CURRENT_DATE + TIME '18:30:00', 260.00, 'SCHEDULED', 90),    -- show 19 Silent Algo evening

-- Cinepolis DLF Delhi — Screen 1 (screen 6, 100 seats)
(2, 6, CURRENT_DATE + TIME '10:30:00', 240.00, 'SCHEDULED', 100),   -- show 20 Kalki morning
(2, 6, CURRENT_DATE + TIME '15:00:00', 240.00, 'SCHEDULED', 100),   -- show 21 Kalki afternoon
(1, 6, CURRENT_DATE + TIME '19:30:00', 270.00, 'SCHEDULED', 100);   -- show 22 Interstellar evening

-- Tomorrow's shows (for "browse by date" testing)
INSERT INTO shows (movie_id, screen_id, show_date_time, base_price, status, available_seats) VALUES
(1, 1, CURRENT_DATE + INTERVAL '1 day' + TIME '13:00:00', 250.00, 'SCHEDULED', 120),
(2, 3, CURRENT_DATE + INTERVAL '1 day' + TIME '16:00:00', 190.00, 'SCHEDULED',  60),
(3, 4, CURRENT_DATE + INTERVAL '1 day' + TIME '20:30:00', 300.00, 'SCHEDULED', 140);

-- ─── Show Seats ───────────────────────────────────────────────────────────────
-- Provision show_seats for every (show, seat) combination.
-- All start as AVAILABLE.

INSERT INTO show_seats (show_id, seat_id, status)
SELECT s.id, se.id, 'AVAILABLE'
FROM shows s
JOIN screens sc  ON sc.id = s.screen_id
JOIN seats  se   ON se.screen_id = sc.id;

-- ─── Sample Bookings ─────────────────────────────────────────────────────────
-- Simulate a few already-booked seats so the seat map is not fully empty.
-- Booking 1: user 101 books 3 seats (A1, A2, A3) for show 2 (afternoon → 20% off + 3rd ticket 50% off)
-- Booking 2: user 102 books 2 seats (B1, B2) for show 4 (evening, no offers)

-- Insert bookings first (no seats FK yet, booking_id on show_seats added after)
INSERT INTO bookings (booking_reference, user_id, show_id, total_amount, discount_amount, final_amount, status, confirmed_at)
VALUES
('BMS-SEED-0001', 101, 2, 750.00, 220.00, 530.00, 'CONFIRMED', NOW()),
('BMS-SEED-0002', 102, 4, 500.00,   0.00, 500.00, 'CONFIRMED', NOW()),
('BMS-SEED-0003', 103, 14, 900.00, 270.00, 630.00, 'CONFIRMED', NOW());

-- Mark specific show_seats as BOOKED and link to bookings
-- Booking 1 → show 2, screen 1, seats A1 / A2 / A3
UPDATE show_seats
SET status = 'BOOKED', booking_id = (SELECT id FROM bookings WHERE booking_reference = 'BMS-SEED-0001')
WHERE show_id = 2
  AND seat_id IN (
      SELECT se.id FROM seats se
      JOIN screens sc ON sc.id = se.screen_id
      WHERE sc.id = 1 AND se.row_label = 'A' AND se.seat_number IN (1, 2, 3)
  );

-- Booking 2 → show 4, screen 1, seats B1 / B2
UPDATE show_seats
SET status = 'BOOKED', booking_id = (SELECT id FROM bookings WHERE booking_reference = 'BMS-SEED-0002')
WHERE show_id = 4
  AND seat_id IN (
      SELECT se.id FROM seats se
      JOIN screens sc ON sc.id = se.screen_id
      WHERE sc.id = 1 AND se.row_label = 'B' AND se.seat_number IN (1, 2)
  );

-- Booking 3 → show 14 (Delhi, afternoon), screen 4, seats A1 / A2 / A3
UPDATE show_seats
SET status = 'BOOKED', booking_id = (SELECT id FROM bookings WHERE booking_reference = 'BMS-SEED-0003')
WHERE show_id = 14
  AND seat_id IN (
      SELECT se.id FROM seats se
      JOIN screens sc ON sc.id = se.screen_id
      WHERE sc.id = 4 AND se.row_label = 'A' AND se.seat_number IN (1, 2, 3)
  );

-- Sync available_seats counter for shows that have bookings
UPDATE shows SET available_seats = 117 WHERE id = 2;   -- 120 - 3
UPDATE shows SET available_seats = 118 WHERE id = 4;   -- 120 - 2
UPDATE shows SET available_seats = 137 WHERE id = 14;  -- 140 - 3

-- ─── Audit log entries for seed bookings ──────────────────────────────────────
INSERT INTO booking_audit (booking_id, event_type, payload, created_at)
SELECT id, 'CREATED', jsonb_build_object('source', 'seed', 'ref', booking_reference), NOW()
FROM bookings WHERE booking_reference LIKE 'BMS-SEED-%';

INSERT INTO booking_audit (booking_id, event_type, payload, created_at)
SELECT id, 'CONFIRMED', jsonb_build_object('source', 'seed', 'ref', booking_reference), NOW()
FROM bookings WHERE booking_reference LIKE 'BMS-SEED-%';