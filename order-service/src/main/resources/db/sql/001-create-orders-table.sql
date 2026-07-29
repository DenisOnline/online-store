--changeset shulzhenko:1
-- Создаём расширение для генерации UUID
CREATE
    EXTENSION IF NOT EXISTS "pgcrypto";

-- Таблица заказов
CREATE TABLE orders
(
    id          UUID PRIMARY KEY        DEFAULT gen_random_uuid(),
    user_id     UUID           NOT NULL,
    description VARCHAR(500)   NOT NULL,
    status      VARCHAR(20)    NOT NULL DEFAULT 'CREATED',
    total_price DECIMAL(19, 2) NOT NULL,
    created_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- Таблица товаров в заказе
CREATE TABLE order_items
(
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id    UUID           NOT NULL,
    product_id  UUID           NOT NULL,
    name        VARCHAR(255)   NOT NULL,
    quantity    INTEGER        NOT NULL CHECK (quantity > 0),
    price       DECIMAL(19, 2) NOT NULL CHECK (price >= 0),
    sale        DECIMAL(5, 2)    DEFAULT 0 CHECK (sale >= 0 AND sale <= 100),
    total_price DECIMAL(19, 2) NOT NULL,

    CONSTRAINT fk_products_order
        FOREIGN KEY (order_id) REFERENCES orders (id)
            ON DELETE CASCADE
);

-- Таблица событий
CREATE TABLE processed_event
(
    id UUID PRIMARY KEY
);