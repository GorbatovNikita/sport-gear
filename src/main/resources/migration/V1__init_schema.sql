CREATE TABLE equipment (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(50) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE bookings (
    id UUID PRIMARY KEY,

    equipment_id VARCHAR(50) NOT NULL,

    user_email VARCHAR(255) NOT NULL,

    status VARCHAR(20) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    cancelled_at TIMESTAMPTZ,

    idempotency_key VARCHAR(255) NOT NULL,

    request_fingerprint VARCHAR(64) NOT NULL,

    CONSTRAINT fk_bookings_equipment
        FOREIGN KEY (equipment_id)
        REFERENCES equipment(id),

    CONSTRAINT uq_bookings_idempotency_key
        UNIQUE (idempotency_key),

    CONSTRAINT chk_bookings_status
        CHECK (status IN ('ACTIVE', 'CANCELLED')),

    CONSTRAINT chk_bookings_cancellation
        CHECK (
            (status = 'ACTIVE' AND cancelled_at IS NULL)
            OR
            (status = 'CANCELLED' AND cancelled_at IS NOT NULL)
        )
);

CREATE UNIQUE INDEX uq_bookings_active_equipment
ON bookings (equipment_id)
WHERE status = 'ACTIVE';

CREATE INDEX idx_bookings_created_at_id
ON bookings (created_at DESC, id DESC);

CREATE INDEX idx_bookings_status_created_at
ON bookings (status, created_at DESC, id DESC);

INSERT INTO equipment (id, name, category)
VALUES
    ('BIKE-001', 'Mountain Bike', 'BICYCLE'),
    ('TENNIS-001', 'Tennis Racket', 'TENNIS'),
    ('BALL-001', 'Football Ball', 'BALL');