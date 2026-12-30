CREATE TABLE inventory
(
    listing_id         UUID PRIMARY KEY,
    available_quantity INT         NOT NULL CHECK (available_quantity >= 0),
    reserved_quantity  INT         NOT NULL DEFAULT 0 CHECK (reserved_quantity >= 0),
    status             VARCHAR(50) NOT NULL,
    expires_at         TIMESTAMPTZ NOT NULL,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
