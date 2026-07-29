-- liquibase formatted sql

-- changeset shulzhenko:generating-data-for-table-users

INSERT INTO users (username, password, role)
VALUES
    ('denis.shulzhenko@gmail.com', '$2b$12$2jBqIQ0qkO6LOPB1RHbYLe1JLhXXSHSGUxQcfkiw.HKZ9YpJWi4Ti', 'ADMIN'),
    ('john.smith@gmail.com', '$2b$12$2jBqIQ0qkO6LOPB1RHbYLe1JLhXXSHSGUxQcfkiw.HKZ9YpJWi4Ti', 'USER'),
    ('jane.doe@gmail.com', '$2b$12$2jBqIQ0qkO6LOPB1RHbYLe1JLhXXSHSGUxQcfkiw.HKZ9YpJWi4Ti', 'USER'),
    ('michael.brown@gmail.com', '$2b$12$2jBqIQ0qkO6LOPB1RHbYLe1JLhXXSHSGUxQcfkiw.HKZ9YpJWi4Ti', 'USER'),
    ('emily.johnson@gmail.com', '$2b$12$2jBqIQ0qkO6LOPB1RHbYLe1JLhXXSHSGUxQcfkiw.HKZ9YpJWi4Ti', 'USER'),
    ('david.wilson@gmail.com', '$2b$12$2jBqIQ0qkO6LOPB1RHbYLe1JLhXXSHSGUxQcfkiw.HKZ9YpJWi4Ti', 'ADMIN')