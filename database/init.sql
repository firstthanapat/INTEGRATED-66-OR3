-- ลบฐานข้อมูลเดิมหากมี
DROP DATABASE IF EXISTS integrated;

-- สร้างฐานข้อมูลใหม่
CREATE DATABASE integrated
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE integrated;

-- สร้างตาราง brand
CREATE TABLE brand (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    countryOfOrigin VARCHAR(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    websiteUrl VARCHAR(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    isActive BOOLEAN NOT NULL DEFAULT TRUE,
    createdOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updatedOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- สร้างตาราง sale_item
CREATE TABLE sale_item (
    id INT PRIMARY KEY AUTO_INCREMENT,
    brand_id INT NOT NULL,
    model VARCHAR(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    description TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    price INT NOT NULL,
    screenSizeInch DECIMAL(3,1),
    ramGb INT,
    storageGb INT,
    color VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    createdOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updatedOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_brand FOREIGN KEY (brand_id) REFERENCES brand(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- เพิ่มข้อมูลลงตาราง brand
INSERT INTO brand (id, name, countryOfOrigin, websiteUrl, isActive, createdOn, updatedOn)
VALUES
(1, 'Samsung', 'South Korea', 'https://www.samsung.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Apple', 'United States', 'https://www.apple.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Xiaomi', 'China', 'https://www.mi.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Huawei', 'China', 'https://www.huawei.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'OnePlus', 'China', 'https://www.oneplus.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'Sony', 'Japan', 'https://www.sony.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 'LG', 'South Korea', 'https://www.lg.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8, 'Nokia', 'Finland', 'https://www.nokia.com', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(9, 'Motorola', 'United States', 'https://www.motorola.com', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 'OPPO', 'China', 'https://www.oppo.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(11, 'Vivo', 'China', 'https://www.vivo.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(12, 'ASUS', 'Taiwan', 'https://www.asus.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(13, 'Google', 'United States', 'https://store.google.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(14, 'Realme', 'China', 'https://www.realme.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(15, 'BlackBerry', 'Canada', 'https://www.blackberry.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(16, 'HTC', 'Taiwan', 'https://www.htc.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(17, 'ZTE', 'China', 'https://www.zte.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(18, 'Lenovo', 'China', 'https://www.lenovo.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(19, 'Honor', 'China', 'https://www.hihonor.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(20, 'Nothing', 'United Kingdom', 'https://nothing.tech', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

เพิ่มข้อมูลลงตาราง sale_item
INSERT INTO sale_item (id, brand_id, model, description, quantity, price, screenSizeInch, ramGb, storageGb, color, createdOn, updatedOn)
VALUES
(1, 2, 'iPhone 14 Pro Max', 'ไอโฟนเรือธงรุ่นล่าสุด มาพร้อม Dynamic Island จอใหญ่สุดในตระกูล กล้องระดับโปร', 5, 42900, 6.7, 6, 512, 'Space Black', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 2, 'iPhone 14', 'ไอโฟนรุ่นใหม่ล่าสุด รองรับ 5G เร็วแรง ถ่ายภาพสวยทุกสภาพแสง', 8, 29700, 6.1, 6, 256, 'Midnight', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 2, 'iPhone 13 Pro', 'ไอโฟนรุ่นโปร จอ ProMotion 120Hz กล้องระดับมืออาชีพ', 3, 33000, 6.1, 6, 256, 'Sierra Blue', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 2, 'iPhone SE 2022', 'Budget-friendly model', 15, 14190, 4.7, 4, 64, 'Starlight', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 2, 'iPhone 14 Plus', 'iPhone 14 Plus 128GB สี Starlight เครื่องศูนย์ไทย โมเดล TH แบต 100% มีกล่องครบ ประกันศูนย์ถึง พ.ย. 68 ส่งฟรี', 7, 29700, 6.7, 6, 256, 'Blue', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 1, 'Galaxy S23 Ultra', 'Samsung Galaxy S23 Ultra 512GB สีดำปีศาจ สภาพนางฟ้า 99% ไร้รอย แถมเคสแท้ แบตอึดสุดๆ รองรับปากกา S-Pen', 1, 32900, 7.6, NULL, 512, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
