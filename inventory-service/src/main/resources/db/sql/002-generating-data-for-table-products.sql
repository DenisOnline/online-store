-- liquibase formatted sql

-- changeset shulzhenko:generating-data-for-table-products


INSERT INTO products (name, quantity, reserved, price, sale)
VALUES ('Ноутбук ASUS ROG Strix G15', 15, 0, 129999.99, 5.00),
       ('Смартфон Samsung Galaxy S25', 32, 0, 89999.99, 10.00),
       ('Планшет Apple iPad Pro 13"', 8, 0, 119999.99, 0.00),
       ('Наушники Sony WH-1000XM5', 23, 0, 24999.99, 15.00),
       ('Монитор LG UltraGear 27"', 12, 0, 32999.99, 7.50),
       ('Клавиатура Logitech MX Mechanical', 31, 0, 12499.99, 20.00),
       ('Мышь Razer DeathAdder V3 Pro', 45, 0, 8499.99, 12.00),
       ('Внешний SSD Samsung T7 1TB', 19, 0, 11499.99, 25.00),
       ('Видеокарта NVIDIA RTX 4080', 5, 0, 159999.99, 0.00),
       ('Процессор Intel Core i9-14900K', 7, 0, 54999.99, 10.00),
       ('Материнская плата ASUS ROG Maximus Z790', 6, 0, 35999.99, 5.00),
       ('Оперативная память Kingston Fury 32GB', 22, 0, 9999.99, 30.00),
       ('Блок питания Corsair RM1000x', 14, 0, 15999.99, 15.00),
       ('Корпус NZXT H7 Flow', 11, 0, 12999.99, 20.00),
       ('Кулер для CPU Noctua NH-D15', 9, 0, 8999.99, 0.00),
       ('Принтер HP LaserJet Pro', 4, 0, 18999.99, 25.00),
       ('Веб-камера Logitech StreamCam', 17, 0, 8499.99, 10.00),
       ('Микрофон Blue Yeti', 13, 0, 11999.99, 5.00),
       ('Акустическая система Edifier S350DB', 6, 0, 23999.99, 15.00),
       ('Роутер TP-Link Archer AX11000', 8, 0, 27999.99, 30.00),
       ('Умные часы Apple Watch Series 9', 21, 0, 42999.99, 0.00),
       ('Фитнес-браслет Xiaomi Mi Band 8', 54, 0, 3499.99, 40.00),
       ('Электронная книга Amazon Kindle Paperwhite', 16, 0, 15999.99, 25.00),
       ('Игровой контроллер Xbox Elite', 12, 0, 12999.99, 35.00),
       ('VR-шлем Oculus Quest 3', 3, 0, 57999.99, 0.00);