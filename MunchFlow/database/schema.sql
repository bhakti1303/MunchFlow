-- MunchFlow database script (MySQL / MariaDB)
-- Run:  mysql -u root -p < database/schema.sql
-- NOTE: the table/column names below are exactly the ones used by the DAO classes.

CREATE DATABASE IF NOT EXISTS munchflow_db;
USE munchflow_db;

CREATE TABLE IF NOT EXISTS users (
    user_id  INT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(64)  NOT NULL,          -- SHA-256 hash (see PasswordUtil)
    role     VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER'
);

CREATE TABLE IF NOT EXISTS restaurants (
    restaurant_id   INT AUTO_INCREMENT PRIMARY KEY,
    restaurant_name VARCHAR(100) NOT NULL,
    cuisine         VARCHAR(50),
    rating          DOUBLE DEFAULT 0,
    delivery_time   VARCHAR(30),
    emoji           VARCHAR(10)
);

CREATE TABLE IF NOT EXISTS food_items (
    food_id       INT AUTO_INCREMENT PRIMARY KEY,
    restaurant_id INT NOT NULL,
    food_name     VARCHAR(100) NOT NULL,
    category      VARCHAR(50),
    price         DOUBLE NOT NULL,
    vegetarian    BOOLEAN NOT NULL DEFAULT TRUE,
    emoji         VARCHAR(10),
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(restaurant_id)
);

CREATE TABLE IF NOT EXISTS delivery_partners (
    partner_id   INT AUTO_INCREMENT PRIMARY KEY,
    partner_name VARCHAR(100) NOT NULL,
    available    BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS orders (
    order_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    partner_id   INT NULL,
    total_amount DOUBLE NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'PLACED',
    order_date   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)    REFERENCES users(user_id),
    FOREIGN KEY (partner_id) REFERENCES delivery_partners(partner_id)
);

CREATE TABLE IF NOT EXISTS order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id      INT NOT NULL,
    food_id       INT NOT NULL,
    quantity      INT NOT NULL,
    price         DOUBLE NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (food_id)  REFERENCES food_items(food_id)
);

-- ---------- Sample data (only inserted when the tables are empty) ----------
INSERT INTO restaurants (restaurant_name, cuisine, rating, delivery_time, emoji)
SELECT * FROM (
    SELECT 'Spice Garden'  AS n, 'North Indian' AS c, 4.5 AS r, '30 min' AS d, '🍛' AS e UNION ALL
    SELECT 'Pizza Palace',        'Italian',          4.2,      '25 min',      '🍕'      UNION ALL
    SELECT 'Dragon Wok',          'Chinese',          3.9,      '35 min',      '🥡'      UNION ALL
    SELECT 'South Spice',         'South Indian',     4.7,      '20 min',      '🥘'
) AS t WHERE NOT EXISTS (SELECT 1 FROM restaurants);

INSERT INTO food_items (restaurant_id, food_name, category, price, vegetarian, emoji)
SELECT * FROM (
    SELECT 1 AS r, 'Paneer Tikka'    AS n, 'Starter' AS c, 220.0 AS p, TRUE  AS v, '🧀' AS e UNION ALL
    SELECT 1, 'Butter Chicken', 'Main',    320.0, FALSE, '🍗' UNION ALL
    SELECT 1, 'Butter Naan',    'Bread',    45.0, TRUE,  '🫓' UNION ALL
    SELECT 1, 'Chicken Biryani','Main',    280.0, FALSE, '🍚' UNION ALL
    SELECT 2, 'Margherita',     'Pizza',   250.0, TRUE,  '🍕' UNION ALL
    SELECT 2, 'Pepperoni',      'Pizza',   350.0, FALSE, '🍕' UNION ALL
    SELECT 2, 'Garlic Bread',   'Side',    120.0, TRUE,  '🥖' UNION ALL
    SELECT 3, 'Veg Noodles',    'Main',    160.0, TRUE,  '🍜' UNION ALL
    SELECT 3, 'Chilli Chicken', 'Starter', 240.0, FALSE, '🌶️' UNION ALL
    SELECT 3, 'Veg Manchurian', 'Starter', 150.0, TRUE,  '🥟' UNION ALL
    SELECT 4, 'Masala Dosa',    'Main',    110.0, TRUE,  '🥞' UNION ALL
    SELECT 4, 'Idli Sambar',    'Main',     80.0, TRUE,  '🍚' UNION ALL
    SELECT 4, 'Filter Coffee',  'Drink',    40.0, TRUE,  '☕'
) AS t WHERE NOT EXISTS (SELECT 1 FROM food_items);

INSERT INTO delivery_partners (partner_name, available)
SELECT * FROM (
    SELECT 'Ravi' AS n, TRUE AS a UNION ALL
    SELECT 'Amit', TRUE UNION ALL
    SELECT 'Sneha', TRUE
) AS t WHERE NOT EXISTS (SELECT 1 FROM delivery_partners);
