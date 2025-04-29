DROP DATABASE IF EXISTS integrated;


CREATE DATABASE integrated
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE integrated;

SET GLOBAL time_zone = '+00:00';
SET time_zone = '+00:00';


CREATE TABLE brand (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    websiteUrl VARCHAR(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    isActive BOOLEAN NOT NULL DEFAULT TRUE,
    countryOfOrigin VARCHAR(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    createdOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updatedOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;


CREATE TABLE saleitem (
    id INT PRIMARY KEY AUTO_INCREMENT,
    model VARCHAR(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    brand_id INT NOT NULL,
    description TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    price INT NOT NULL,
    ramGb INT,
    screenSizeInch DECIMAL(3,1),
    storageGb INT,
    color VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    quantity INT NOT NULL DEFAULT 1,
    createdOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updatedOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_brand FOREIGN KEY (brand_id) REFERENCES brand(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- Create trigger for saleitem table to trim whitespaces
DELIMITER //
CREATE TRIGGER trim_saleitem_before_insert
BEFORE INSERT ON saleitem
FOR EACH ROW
BEGIN
    SET NEW.model = TRIM(NEW.model);
    SET NEW.description = TRIM(NEW.description);
END//

CREATE TRIGGER trim_saleitem_before_update
BEFORE UPDATE ON saleitem
FOR EACH ROW
BEGIN
    SET NEW.model = TRIM(NEW.model);
    SET NEW.description = TRIM(NEW.description);
END//

-- Create trigger for brand table to trim whitespaces
CREATE TRIGGER trim_brand_before_insert
BEFORE INSERT ON brand
FOR EACH ROW
BEGIN
    SET NEW.name = TRIM(NEW.name);
END//

CREATE TRIGGER trim_brand_before_update
BEFORE UPDATE ON brand
FOR EACH ROW
BEGIN
    SET NEW.name = TRIM(NEW.name);
END//
DELIMITER ;

INSERT INTO brand (id, name, websiteUrl, isActive, countryOfOrigin, createdOn, updatedOn)
VALUES
(1, 'Samsung', 'https://www.samsung.com', 1, 'South Korea', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Apple', 'https://www.apple.com', 1, 'United States', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Xiaomi', 'https://www.mi.com', 1, 'China', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Huawei', 'https://www.huawei.com', 1, 'China', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'OnePlus', 'https://www.oneplus.com', 1, 'China', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'Sony', 'https://www.sony.com', 1, 'Japan', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 'LG', 'https://www.lg.com', 1, 'South Korea', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8, 'Nokia', 'https://www.nokia.com', 0, 'Finland', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(9, 'Motorola', 'https://www.motorola.com', 0, 'United States', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 'OPPO', 'https://www.oppo.com', 1, 'China', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(11, 'Vivo', 'https://www.vivo.com', 1, 'China', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(12, 'ASUS', 'https://www.asus.com', 1, 'Taiwan', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(13, 'Google', 'https://store.google.com', 1, 'United States', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(14, 'Realme', 'https://www.realme.com', 1, 'China', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(15, 'BlackBerry', 'https://www.blackberry.com', 1, 'Canada', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(16, 'HTC', 'https://www.htc.com', 1, 'Taiwan', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(17, 'ZTE', 'https://www.zte.com', 1, 'China', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(18, 'Lenovo', 'https://www.lenovo.com', 1, 'China', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(19, 'Honor', 'https://www.hihonor.com', 1, 'China', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(20, 'Nothing', 'https://nothing.tech', 1, 'United Kingdom', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);


INSERT INTO saleitem (id, model, brand_id, description, price, ramGb, screenSizeInch, storageGb, color, quantity, createdOn, updatedOn)
VALUES
(1, 'iPhone 14 Pro Max', 2, 'ไอโฟนเรือธงรุ่นล่าสุด มาพร้อม Dynamic Island จอใหญ่สุดในตระกูล กล้องระดับโปร', 42900, 6, 6.7, 512, 'Space Black', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'iPhone 14', 2, 'ไอโฟนรุ่นใหม่ล่าสุด รองรับ 5G เร็วแรง ถ่ายภาพสวยทุกสภาพแสง', 29700, 6, 6.1, 256, 'Midnight', 8, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'iPhone 13 Pro', 2, 'ไอโฟนรุ่นโปร จอ ProMotion 120Hz กล้องระดับมืออาชีพ', 33000, 6, 6.1, 256, 'Sierra Blue', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'iPhone SE 2022', 2, 'Budget-friendly model', 14190, 4, 4.7, 64, 'Starlight', 15, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'iPhone 14 Plus', 2, 'iPhone 14 Plus 128GB สี Starlight เครื่องศูนย์ไทย โมเดล TH แบต 100% มีกล่องครบ ประกันศูนย์ถึง พ.ย. 68 ส่งฟรี', 29700, 6, 6.7, 256, 'Blue', 7, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'Galaxy S23 Ultra', 1, 'Samsung Galaxy S23 Ultra 512GB สีดำปีศาจ สภาพนางฟ้า 99% ไร้รอย แถมเคสแท้ แบตอึดสุดๆ รองรับปากกา S-Pen', 32900, NULL, 7.6, 512, NULL, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);


