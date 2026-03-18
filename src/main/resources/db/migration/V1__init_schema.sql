-- V1__init_schema.sql
-- Booking Platform – Initial Schema
-- PostgreSQL 15+

-- ─── Movies ───────────────────────────────────────────────────────────────────
CREATE TABLE movies (
    id               BIGSERIAL PRIMARY KEY,
    title            VARCHAR(255) NOT NULL,
    genre            VARCHAR(100),
    language         VARCHAR(50),
    duration_minutes INT          NOT NULL,
    description      TEXT,
    poster_url       VARCHAR(512),
    status           VARCHAR(30)  NOT NULL DEFAULT 'NOW_SHOWING',
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ─── Theatres ─────────────────────────────────────────────────────────────────
CREATE TABLE theatres (
    id       BIGSERIAL PRIMARY KEY,
    name     VARCHAR(255) NOT NULL,
    city     VARCHAR(100) NOT NULL,
    address  TEXT,
    pincode  VARCHAR(10),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_theatre_city ON theatres(city);

-- ─── Screens ──────────────────────────────────────────────────────────────────
CREATE TABLE screens (
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    total_seats  INT          NOT NULL,
    theatre_id   BIGINT       NOT NULL REFERENCES theatres(id) ON DELETE CASCADE
);

-- ─── Seats ────────────────────────────────────────────────────────────────────
CREATE TABLE seats (
    id          BIGSERIAL PRIMARY KEY,
    row_label   VARCHAR(5)  NOT NULL,
    seat_number INT         NOT NULL,
    category    VARCHAR(20) NOT NULL DEFAULT 'REGULAR',   -- REGULAR | PREMIUM | RECLINER
    screen_id   BIGINT      NOT NULL REFERENCES screens(id) ON DELETE CASCADE,
    UNIQUE (screen_id, row_label, seat_number)
);

-- ─── Shows ────────────────────────────────────────────────────────────────────
CREATE TABLE shows (
    id               BIGSERIAL    PRIMARY KEY,
    movie_id         BIGINT       NOT NULL REFERENCES movies(id),
    screen_id        BIGINT       NOT NULL REFERENCES screens(id),
    show_date_time   TIMESTAMPTZ  NOT NULL,
    base_price       NUMERIC(10,2) NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'SCHEDULED',
    available_seats  INT          NOT NULL
);

CREATE INDEX idx_show_movie_date ON shows(movie_id, show_date_time);
CREATE INDEX idx_show_screen     ON shows(screen_id, show_date_time);

-- Prevent two shows in the same screen from overlapping
-- (application-level check + this exclusion constraint via btree_gist extension)
-- CREATE EXTENSION IF NOT EXISTS btree_gist;
-- ALTER TABLE shows ADD CONSTRAINT no_overlap
--   EXCLUDE USING GIST (screen_id WITH =, tstzrange(show_date_time, show_date_time + (duration_minutes || ' minutes')::INTERVAL) WITH &&);

-- ─── Show Seats ───────────────────────────────────────────────────────────────
CREATE TABLE show_seats (
    id         BIGSERIAL PRIMARY KEY,
    show_id    BIGINT      NOT NULL REFERENCES shows(id) ON DELETE CASCADE,
    seat_id    BIGINT      NOT NULL REFERENCES seats(id),
    status     VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',   -- AVAILABLE | LOCKED | BOOKED
    booking_id BIGINT,
    UNIQUE (show_id, seat_id)
);

CREATE INDEX idx_show_seat_show   ON show_seats(show_id, status);
CREATE INDEX idx_show_seat_booking ON show_seats(booking_id);

-- ─── Bookings ─────────────────────────────────────────────────────────────────
CREATE TABLE bookings (
    id                BIGSERIAL      PRIMARY KEY,
    booking_reference VARCHAR(40)    NOT NULL UNIQUE,
    user_id           BIGINT         NOT NULL,
    show_id           BIGINT         NOT NULL REFERENCES shows(id),
    total_amount      NUMERIC(10,2)  NOT NULL,
    discount_amount   NUMERIC(10,2)  NOT NULL DEFAULT 0,
    final_amount      NUMERIC(10,2)  NOT NULL,
    status            VARCHAR(20)    NOT NULL DEFAULT 'CONFIRMED',
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    confirmed_at      TIMESTAMPTZ,
    cancelled_at      TIMESTAMPTZ
);

CREATE INDEX idx_booking_user ON bookings(user_id);
CREATE INDEX idx_booking_show ON bookings(show_id);

-- Add FK from show_seats back to bookings (after bookings table exists)
ALTER TABLE show_seats
    ADD CONSTRAINT fk_show_seat_booking
    FOREIGN KEY (booking_id) REFERENCES bookings(id);

-- ─── Audit log (append-only) ─────────────────────────────────────────────────
CREATE TABLE booking_audit (
    id          BIGSERIAL   PRIMARY KEY,
    booking_id  BIGINT      NOT NULL,
    event_type  VARCHAR(50) NOT NULL,   -- CREATED | CONFIRMED | CANCELLED | REFUNDED
    payload     JSONB,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);