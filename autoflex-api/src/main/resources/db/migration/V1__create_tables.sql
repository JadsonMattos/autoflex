-- V1: Create initial tables for Autoflex

CREATE TABLE product (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    value NUMERIC(15,2) NOT NULL CHECK (value >= 0)
);

CREATE TABLE raw_material (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    stock_quantity NUMERIC(15,4) NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0)
);

CREATE TABLE product_raw_material (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    raw_material_id BIGINT NOT NULL,
    quantity_needed NUMERIC(15,4) NOT NULL CHECK (quantity_needed > 0),

    CONSTRAINT fk_product
        FOREIGN KEY (product_id)
        REFERENCES product(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_raw_material
        FOREIGN KEY (raw_material_id)
        REFERENCES raw_material(id)
        ON DELETE CASCADE,

    CONSTRAINT uq_product_raw_material
        UNIQUE (product_id, raw_material_id)
);

CREATE INDEX idx_product_raw_material_product ON product_raw_material(product_id);
CREATE INDEX idx_product_raw_material_raw_material ON product_raw_material(raw_material_id);
