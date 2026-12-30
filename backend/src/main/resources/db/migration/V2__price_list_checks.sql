CREATE TABLE price_list_checks (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    format_name TEXT NOT NULL,
    checked_on DATE NOT NULL,
    price_date DATE,
    outcome TEXT NOT NULL CHECK (outcome IN ('CURRENT', 'STALE', 'FAILED')),
    error_message TEXT
);

CREATE INDEX daily_prices_by_format ON daily_prices (format_name, price_date);
