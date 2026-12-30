CREATE TABLE reservation
(
    id         UUID PRIMARY KEY,
    listing_id UUID        NOT NULL REFERENCES inventory (listing_id),
    order_id   UUID        NOT NULL,
    quantity   INT         NOT NULL CHECK (quantity > 0),
    status     VARCHAR(50) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reservation_listing_status ON reservation (listing_id, status);
CREATE INDEX idx_reservation_active_expires_at ON reservation (expires_at) WHERE status = 'ACTIVE';
CREATE INDEX idx_reservation_order_id ON reservation (order_id);
