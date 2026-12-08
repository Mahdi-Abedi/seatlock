-- V2__seed_catalog_data.sql
-- Seed data for local development and demo purposes.

INSERT INTO events (name, venue, starts_at)
VALUES ('Spring Symphony 2026', 'Tehran Vahdat Hall', '2026-03-15 19:00:00+03:30');

INSERT INTO seats (event_id, seat_number, seat_section)
SELECT id, num, 'A'
FROM events,
     (VALUES ('A1'), ('A2'), ('A3')) AS t(num)
WHERE events.name = 'Spring Symphony 2026';

INSERT INTO seats (event_id, seat_number, seat_section)
SELECT id, num, 'B'
FROM events,
     (VALUES ('B1'), ('B2'), ('B3')) AS t(num)
WHERE events.name = 'Spring Symphony 2026';