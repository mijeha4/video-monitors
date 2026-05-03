DROP TABLE IF EXISTS reviews CASCADE;
DROP TABLE IF EXISTS warehouses CASCADE;
DROP TABLE IF EXISTS monitors CASCADE;
DROP TABLE IF EXISTS matrix_types CASCADE;
DROP TABLE IF EXISTS manufacturers CASCADE;

CREATE TABLE manufacturers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    country VARCHAR(255)
);

CREATE TABLE matrix_types (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    description VARCHAR(255)
);

CREATE TABLE monitors (
    id BIGSERIAL PRIMARY KEY,
    model_name VARCHAR(255),
    diagonal DOUBLE PRECISION,
    resolution VARCHAR(255),
    refresh_rate INTEGER,
    price NUMERIC(19, 2),
    manufacturer_id BIGINT REFERENCES manufacturers(id),
    matrix_type_id BIGINT REFERENCES matrix_types(id)
);

CREATE TABLE warehouses (
    id BIGSERIAL PRIMARY KEY,
    quantity INTEGER,
    last_delivery_date DATE,
    monitor_id BIGINT REFERENCES monitors(id)
);

CREATE TABLE reviews (
    id BIGSERIAL PRIMARY KEY,
    rating INTEGER,
    comment VARCHAR(255),
    monitor_id BIGINT REFERENCES monitors(id)
);