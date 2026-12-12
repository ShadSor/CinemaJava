CREATE TABLE movies (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    duration_minutes INTEGER NOT NULL CHECK (duration_minutes > 0),
    genre VARCHAR(100) NOT NULL,
    age_limit INTEGER NOT NULL CHECK (age_limit >= 0),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE halls (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    row_count INTEGER NOT NULL CHECK (row_count > 0),
    seats_per_row INTEGER NOT NULL CHECK (seats_per_row > 0),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE UNIQUE INDEX uq_halls_name ON halls (lower(name));

CREATE TABLE screenings (
    id UUID PRIMARY KEY,
    movie_id UUID NOT NULL REFERENCES movies (id),
    hall_id UUID NOT NULL REFERENCES halls (id),
    start_time TIMESTAMP NOT NULL,
    price NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_screenings_movie_id ON screenings (movie_id);
CREATE INDEX idx_screenings_hall_id ON screenings (hall_id);

CREATE TABLE tickets (
    id UUID PRIMARY KEY,
    screening_id UUID NOT NULL REFERENCES screenings (id),
    seat_row INTEGER NOT NULL CHECK (seat_row > 0),
    seat_number INTEGER NOT NULL CHECK (seat_number > 0),
    customer_name VARCHAR(255) NOT NULL,
    price NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT uq_tickets_seat UNIQUE (screening_id, seat_row, seat_number)
);

CREATE INDEX idx_tickets_screening_id ON tickets (screening_id);
