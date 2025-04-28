DROP DATABASE IF EXISTS integrated;
CREATE DATABASE integrated CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE integrated;

SET GLOBAL time_zone = '+00:00';
SET time_zone = '+00:00';

CREATE TABLE products (
    productId INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    description VARCHAR(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    stock INT(10) NOT NULL,
    price INT(10) NOT NULL,
    brand VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    createdOn DATETIME NOT NULL,
    updatedOn DATETIME NOT NULL,
    CONSTRAINT CHK_product_name_not_empty CHECK (TRIM(name) <> ''),
    CONSTRAINT CHK_product_description_not_empty CHECK (TRIM(description) <> '')
) ENGINE=InnoDB;

INSERT INTO products (name, description, stock, price, brand, createdOn, updatedOn) 
VALUES 
('iPhone 16 Pro Max', 'iPhone 16 Pro Max ดีไซน์ไทเทเนียมที่ทนทาน ตัวควบคุมกล้อง Dolby Vision ระดับ 4K ที่ 120 fps ชิป A18 Pro และสร้างมาเพื่อ Apple Intelligence.', 2, 34900, 'Apple', '2024-04-19 01:00:00', '2024-04-19 01:00:00');
