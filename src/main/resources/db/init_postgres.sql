-- Единый скрипт инициализации PostgreSQL
SET client_encoding = 'UTF8';

-- Удаление существующих таблиц для чистой установки схемы
DROP TABLE IF EXISTS apartment_amenities CASCADE;
DROP TABLE IF EXISTS amenities CASCADE;
DROP TABLE IF EXISTS payments CASCADE;
DROP TABLE IF EXISTS bookings CASCADE;
DROP TABLE IF EXISTS apartments CASCADE;
DROP TABLE IF EXISTS owners CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- 1. Таблица users - пользователи
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

-- 2. Таблица owners - владельцы квартир
CREATE TABLE owners (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE
);

-- 3. Таблица apartments - квартиры
CREATE TABLE apartments (
    id SERIAL PRIMARY KEY,
    owner_id INTEGER NOT NULL REFERENCES owners(id) ON DELETE CASCADE,
    address VARCHAR(255) NOT NULL,
    plan_image VARCHAR(255),
    price_per_day INTEGER NOT NULL CHECK (price_per_day > 0),
    area DECIMAL(10, 2) NOT NULL CHECK (area > 0),
    rooms INTEGER NOT NULL CHECK (rooms > 0),
    floor INTEGER NOT NULL,
    description TEXT
);

-- 4. Таблица bookings - бронирования
CREATE TABLE bookings (
    id SERIAL PRIMARY KEY,
    apartment_id INTEGER NOT NULL REFERENCES apartments(id) ON DELETE CASCADE,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_price INTEGER NOT NULL CHECK (total_price >= 0),
    CONSTRAINT check_dates CHECK (end_date > start_date)
);

-- 5. Таблица payments - платежи
CREATE TABLE payments (
    id SERIAL PRIMARY KEY,
    booking_id INTEGER NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    amount INTEGER NOT NULL CHECK (amount > 0),
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) NOT NULL DEFAULT 'COMPLETED'
);

-- 6. Таблица amenities - удобства в квартирах
CREATE TABLE amenities (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
);

-- 7. Таблица apartment_amenities - связь квартир и удобств (многие-ко-многим)
CREATE TABLE apartment_amenities (
    apartment_id INTEGER NOT NULL REFERENCES apartments(id) ON DELETE CASCADE,
    amenity_id INTEGER NOT NULL REFERENCES amenities(id) ON DELETE CASCADE,
    PRIMARY KEY (apartment_id, amenity_id)
);

-- Вставка тестовых данных

-- Пользователи
INSERT INTO users (name, phone, email, password) VALUES
('Иван Иванов', '79001234567', 'ivan@example.com', 'ivan12345'),
('Анна Петрова', '79002345678', 'anna@example.com', 'anna12345'),
('Сергей Сидоров', '79003456789', 'sergey@example.com', 'sergey12345'),
('Елена Кузнецова', '79004567890', 'elena@example.com', 'elena12345'),
('Дмитрий Соколов', '79005678901', 'dmitry@example.com', 'dmitry12345');

-- Владельцы
INSERT INTO owners (name, phone, email) VALUES
('Александр Владелец', '79991234567', 'alex_owner@example.com'),
('Мария Хозяйка', '79992345678', 'maria_owner@example.com'),
('Виктор Рантье', '79993456789', 'viktor_owner@example.com'),
('Наталья Аренда', '79994567890', 'natalya_owner@example.com'),
('Олег Инвестор', '79995678901', 'oleg_owner@example.com');

-- Квартиры
INSERT INTO apartments (owner_id, address, plan_image, price_per_day, area, rooms, floor, description) VALUES
(1, 'ул. Ленина, д. 10, кв. 25', 'plan1.jpg', 3500, 45.5, 2, 5, 'Уютная двухкомнатная квартира в центре города. Современный ремонт, вся необходимая техника. Рядом метро и магазины.'),
(2, 'пр. Мира, д. 15, кв. 12', 'plan2.jpg', 5200, 68.0, 3, 3, 'Просторная трехкомнатная квартира с балконом. Идеально подходит для семьи. Тихий двор, парковка.'),
(3, 'ул. Пушкина, д. 8, кв. 7', 'plan3.jpg', 2800, 38.0, 1, 1, 'Компактная однокомнатная квартира для одного или пары. Свежий ремонт, меблирована.'),
(4, 'ул. Гагарина, д. 22, кв. 45', 'plan4.jpg', 6800, 85.0, 4, 10, 'Роскошная четырехкомнатная квартира с панорамными окнами. Премиум ремонт, консьерж.'),
(5, 'пр. Победы, д. 5, кв. 18', 'plan5.jpg', 4200, 55.0, 2, 7, 'Светлая двухкомнатная квартира с видом на парк. Уютная обстановка, все удобства.');

-- Удобства
INSERT INTO amenities (name, description) VALUES
('Wi-Fi', 'Высокоскоростной интернет'),
('Кондиционер', 'Сплит-система'),
('Телевизор', 'Smart TV'),
('Стиральная машина', 'Автомат'),
('Парковка', 'Бесплатное место во дворе');

-- Связь квартир и удобств
INSERT INTO apartment_amenities (apartment_id, amenity_id) VALUES
(1, 1), (1, 3), (1, 4),
(2, 1), (2, 2), (2, 5),
(3, 1), (3, 3),
(4, 1), (4, 2), (4, 3), (4, 4), (4, 5),
(5, 1), (5, 4);

-- Бронирования
INSERT INTO bookings (apartment_id, user_id, start_date, end_date, total_price) VALUES
(1, 1, CURRENT_DATE + INTERVAL '1 day', CURRENT_DATE + INTERVAL '5 days', 14000),
(2, 2, CURRENT_DATE + INTERVAL '10 days', CURRENT_DATE + INTERVAL '12 days', 10400),
(3, 3, CURRENT_DATE + INTERVAL '2 days', CURRENT_DATE + INTERVAL '4 days', 5600),
(4, 4, CURRENT_DATE + INTERVAL '15 days', CURRENT_DATE + INTERVAL '20 days', 34000),
(5, 5, CURRENT_DATE + INTERVAL '5 days', CURRENT_DATE + INTERVAL '7 days', 8400);

-- Платежи
INSERT INTO payments (booking_id, amount, status) VALUES
(1, 14000, 'COMPLETED'),
(2, 10400, 'PENDING'),
(3, 5600, 'COMPLETED'),
(4, 34000, 'COMPLETED'),
(5, 8400, 'PENDING');
