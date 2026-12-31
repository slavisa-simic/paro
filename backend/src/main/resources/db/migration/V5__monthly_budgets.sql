CREATE TABLE monthly_budgets (
    owner_id BIGINT NOT NULL REFERENCES accounts(id),
    month_start DATE NOT NULL CHECK (EXTRACT(DAY FROM month_start) = 1),
    amount NUMERIC(14, 2) NOT NULL CHECK (amount > 0),
    PRIMARY KEY (owner_id, month_start)
);

CREATE TABLE confirmed_purchases (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id BIGINT NOT NULL REFERENCES accounts(id),
    confirmation_id UUID NOT NULL,
    purchased_on DATE NOT NULL,
    markets TEXT NOT NULL,
    item_count INTEGER NOT NULL CHECK (item_count > 0),
    estimated_amount NUMERIC(24, 2) NOT NULL CHECK (estimated_amount > 0),
    actual_amount NUMERIC(14, 2) CHECK (actual_amount > 0),
    UNIQUE (owner_id, confirmation_id)
);

CREATE INDEX purchases_by_month ON confirmed_purchases (owner_id, purchased_on);
