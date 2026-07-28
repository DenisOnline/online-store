CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Таблица уведомлений заказов
CREATE TABLE orders
(
    id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id    UUID           NOT NULL,
    product_id  UUID           NOT NULL,
    quantity INTEGER        NOT NULL CHECK (orders.quantity > 0),
    price    DECIMAL(19, 2) NOT NULL CHECK (orders.price >= 0),
    sale     DECIMAL(5, 2)    DEFAULT 0 CHECK (orders.sale >= 0 AND orders.sale <= 100),
    total_price DECIMAL(19, 2) NOT NULL,
    user_id     UUID           NOT NULL,
    created_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE processed_event
(
    id UUID PRIMARY KEY
);

DROP TABLE orders;

CREATE TABLE retryable_task
(
    id               UUID PRIMARY KEY,
    type             VARCHAR(50)  NOT NULL,
    status           VARCHAR(30)  NOT NULL,
    payload          TEXT         NOT NULL,
    retry_count      INT          NOT NULL,
    max_retry_count  INT          NOT NULL,
    last_error       TEXT,
    created_at       TIMESTAMP    NOT NULL,
    updated_at       TIMESTAMP    NOT NULL
);