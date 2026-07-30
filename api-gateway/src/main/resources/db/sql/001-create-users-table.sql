-- liquibase formatted sql

-- changeset shulzhenko:create-users-table

-- Создаём расширение для генерации UUID
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Таблица пользователей
CREATE TABLE users
(
    id         UUID PRIMARY KEY                  DEFAULT gen_random_uuid(),
    username   VARCHAR(255)             NOT NULL UNIQUE,
    password   VARCHAR(255)             NOT NULL,
    email      VARCHAR(255) UNIQUE,
    role       VARCHAR(20)              NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE,
    version    BIGINT
);

-- Таблица jwt токенов

-- changeset shulzhenko:fix-users-version

UPDATE users SET version = 0 WHERE version IS NULL;

ALTER TABLE users
    ALTER COLUMN version SET DEFAULT 0;

ALTER TABLE users
    ALTER COLUMN version SET NOT NULL;

-- changeset shulzhenko:add-table-refresh_token

-- Таблица jwt токенов
CREATE TABLE refresh_token
(
    user_id       UUID PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    refresh_token VARCHAR(512) NOT NULL,
    expires_at    TIMESTAMP    NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT now()
);