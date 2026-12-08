CREATE DATABASE IF NOT EXISTS shop_mvc CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE shop_mvc;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER'
);

CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    price DECIMAL(15, 2) NOT NULL DEFAULT 0,
    stock INT NOT NULL DEFAULT 0
);

INSERT IGNORE INTO users (id, username, password, full_name, role) VALUES
(1, 'admin', '123456', 'Quản trị viên', 'ADMIN'),
(2, 'customer', '123456', 'Khách hàng mẫu', 'CUSTOMER');

INSERT INTO products (name, price, stock)
SELECT * FROM (
    SELECT 'Laptop Dell Inspiron 15' AS name, 15990000 AS price, 10 AS stock
    UNION ALL SELECT 'Chuột Logitech G102', 450000, 35
    UNION ALL SELECT 'Bàn phím cơ Keychron K2', 1850000, 15
    UNION ALL SELECT 'Màn hình LG 24 inch IPS', 3290000, 8
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM products LIMIT 1);
