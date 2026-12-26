CREATE TABLE products (
    barcode TEXT PRIMARY KEY CHECK (barcode ~ '^[0-9]{13}$'),
    name TEXT NOT NULL CHECK (btrim(name) <> ''),
    brand TEXT,
    category TEXT
);

CREATE TABLE price_list_formats (
    name TEXT PRIMARY KEY CHECK (btrim(name) <> '')
);

CREATE TABLE daily_prices (
    barcode TEXT NOT NULL REFERENCES products (barcode),
    format_name TEXT NOT NULL REFERENCES price_list_formats (name),
    price_date DATE NOT NULL,
    regular_price NUMERIC(12, 2) NOT NULL CHECK (regular_price > 0),
    package_price NUMERIC(12, 2) NOT NULL CHECK (package_price > 0 AND package_price <= regular_price),
    downloaded_on DATE NOT NULL,
    source_file TEXT NOT NULL,
    PRIMARY KEY (barcode, format_name, price_date)
);
