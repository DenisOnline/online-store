-- liquibase formatted sql

-- changeset shulzhenko:create-products-table

-- Создаём расширение для генерации UUID
CREATE
EXTENSION IF NOT EXISTS "pgcrypto";

-- Таблица товаров
CREATE TABLE products
(
    id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name     VARCHAR(255)     NOT NULL,
    quantity INTEGER          NOT NULL,
    reserved INTEGER CHECK (reserved >= 0) NOT NULL DEFAULT 0,
    price    DOUBLE PRECISION NOT NULL,
    sale     DOUBLE PRECISION NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE,
    updated_at  TIMESTAMP WITH TIME ZONE,
    version     BIGINT
);

-- Таблица событий
CREATE TABLE processed_event
(
    id UUID PRIMARY KEY
);

-- changeset shulzhenko:fix-products-version

UPDATE products SET version = 0 WHERE version IS NULL;

ALTER TABLE products
    ALTER COLUMN version SET DEFAULT 0;

ALTER TABLE products
    ALTER COLUMN version SET NOT NULL;