CREATE TABLE saved_baskets (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id BIGINT NOT NULL REFERENCES accounts(id),
    name VARCHAR(80) NOT NULL CHECK (btrim(name) <> '')
);

CREATE INDEX saved_baskets_by_owner ON saved_baskets(owner_id);

CREATE TABLE saved_items (
    basket_id BIGINT NOT NULL REFERENCES saved_baskets(id) ON DELETE CASCADE,
    position INTEGER NOT NULL,
    barcode TEXT NOT NULL REFERENCES products(barcode),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (basket_id, position)
);

CREATE TABLE favorites (
    owner_id BIGINT NOT NULL REFERENCES accounts(id),
    barcode TEXT NOT NULL REFERENCES products(barcode),
    PRIMARY KEY (owner_id, barcode)
);
