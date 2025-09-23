DROP DATABASE IF EXISTS integrated;


CREATE DATABASE integrated
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE integrated;

SET GLOBAL time_zone = '+00:00';
SET time_zone = '+00:00';


CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nickname VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL UNIQUE,
    email VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL UNIQUE,
    password VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    fullname VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    account_type ENUM('BUYER', 'SELLER') NOT NULL,
    mobile_number VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    bank_account_number VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    bank_name VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    national_id_number VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    national_id_front_photo VARCHAR(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    national_id_back_photo VARCHAR(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    is_active BOOLEAN NOT NULL DEFAULT false,
    createdOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updatedOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE brand (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    websiteUrl VARCHAR(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    isActive BOOLEAN NOT NULL DEFAULT TRUE,
    countryOfOrigin VARCHAR(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    createdOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updatedOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;


-- CREATE TABLE saleitem (
--     id INT PRIMARY KEY AUTO_INCREMENT,
--     model VARCHAR(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
--     brand_id INT NOT NULL,
--     description TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
--     price INT NOT NULL,
--     ramGb INT,
--     screenSizeInch DECIMAL(4,2),
--     storageGb INT,
--     color VARCHAR(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
--     quantity INT NOT NULL DEFAULT 1,
--     createdOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--     updatedOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--     CONSTRAINT fk_brand FOREIGN KEY (brand_id) REFERENCES brand(id)
--         ON DELETE CASCADE ON UPDATE CASCADE
-- ) ENGINE=InnoDB;

CREATE TABLE saleitem (
    id INT PRIMARY KEY AUTO_INCREMENT,
    model VARCHAR(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    brand_id INT NOT NULL,
    description TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    price INT NOT NULL,
    ramGb INT,
    screenSizeInch DECIMAL(4,2),
    storageGb INT,
    color VARCHAR(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    quantity INT NOT NULL DEFAULT 1,
    seller_id INT NOT NULL,
    createdOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updatedOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_brand FOREIGN KEY (brand_id) REFERENCES brand(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_seller FOREIGN KEY (seller_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- Create table for saleitem images
CREATE TABLE saleitem_image (
    id INT PRIMARY KEY AUTO_INCREMENT,
    saleitem_id INT NOT NULL,
    image_url VARCHAR(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    image_key VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    file_name VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    file_size BIGINT NOT NULL,
    mime_type VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    sort_order INT NOT NULL DEFAULT 0,
    status VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'new',
    createdOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updatedOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_saleitem_image FOREIGN KEY (saleitem_id) REFERENCES saleitem(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;



-- Create table for user photos (national ID photos)
-- CREATE TABLE user_photo (
--     id INT PRIMARY KEY AUTO_INCREMENT,
--     user_id INT NOT NULL,
--     photo_url VARCHAR(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
--     photo_key VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
--     file_name VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
--     file_size BIGINT NOT NULL,
--     mime_type VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
--     photo_type ENUM('NATIONAL_ID_FRONT', 'NATIONAL_ID_BACK') NOT NULL,
--     createdOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--     updatedOn DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--     CONSTRAINT fk_user_photo FOREIGN KEY (user_id) REFERENCES users(id)
--         ON DELETE CASCADE ON UPDATE CASCADE
-- ) ENGINE=InnoDB;




-- Create trigger for saleitem table to trim whitespaces
DELIMITER //
CREATE TRIGGER trim_saleitem_before_insert
BEFORE INSERT ON saleitem
FOR EACH ROW
BEGIN
    SET NEW.model = TRIM(NEW.model);
    SET NEW.description = TRIM(NEW.description);
    SET NEW.color = TRIM(NEW.color);
END//

CREATE TRIGGER trim_saleitem_before_update
BEFORE UPDATE ON saleitem
FOR EACH ROW
BEGIN
    SET NEW.model = TRIM(NEW.model);
    SET NEW.description = TRIM(NEW.description);
    SET NEW.color = TRIM(NEW.color);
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

-- Create trigger for users table to trim whitespaces
CREATE TRIGGER trim_users_before_insert
BEFORE INSERT ON users
FOR EACH ROW
BEGIN
    SET NEW.nickname = TRIM(NEW.nickname);
    SET NEW.email = TRIM(NEW.email);
    SET NEW.fullname = TRIM(NEW.fullname);
    SET NEW.mobile_number = TRIM(NEW.mobile_number);
    SET NEW.bank_account_number = TRIM(NEW.bank_account_number);
    SET NEW.bank_name = TRIM(NEW.bank_name);
    SET NEW.national_id_number = TRIM(NEW.national_id_number);
END//

CREATE TRIGGER trim_users_before_update
BEFORE UPDATE ON users
FOR EACH ROW
BEGIN
    SET NEW.nickname = TRIM(NEW.nickname);
    SET NEW.email = TRIM(NEW.email);
    SET NEW.fullname = TRIM(NEW.fullname);
    SET NEW.mobile_number = TRIM(NEW.mobile_number);
    SET NEW.bank_account_number = TRIM(NEW.bank_account_number);
    SET NEW.bank_name = TRIM(NEW.bank_name);
    SET NEW.national_id_number = TRIM(NEW.national_id_number);
END//
DELIMITER ;

INSERT INTO users (id, nickname, email, password, fullname, account_type, mobile_number, bank_account_number, bank_name, national_id_number, national_id_front_photo, national_id_back_photo, is_active, createdOn, updatedOn)
VALUES
(1, 'Somchai', 'itbkk.somchai@ad.sit.kmutt.ac.th', '$argon2id$v=19$m=65536,t=3,p=4$VQB261NrftTiN9KAgLt8cw==$cqjk58ScnnkP6LTA5aMDoDSza+esVimcil6EweOc560=', 'Somchai Jaidee', 'BUYER', NULL, NULL, NULL, NULL, NULL, NULL, 1, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(2, 'Somkiat', 'itbkk.somkiat@ad.sit.kmutt.ac.th', '$argon2id$v=19$m=65536,t=3,p=4$VQB261NrftTiN9KAgLt8cw==$cqjk58ScnnkP6LTA5aMDoDSza+esVimcil6EweOc560=', 'Somkiat  Luckchart', 'BUYER', NULL, NULL, NULL, NULL, NULL, NULL, 1, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(3, 'Somsuan', 'itbkk.somsuan@ad.sit.kmutt.ac.th', '$argon2id$v=19$m=65536,t=3,p=4$VQB261NrftTiN9KAgLt8cw==$cqjk58ScnnkP6LTA5aMDoDSza+esVimcil6EweOc560=', 'Somsuan Hundee', 'SELLER', '0834567890', '0371234567', 'Bangkok Bank', '1000111100222', '1000111100222_front.png', '1000111100222_back.png', 1, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(4, 'Somsuk', 'itbkk.somsuk@ad.sit.kmutt.ac.th', '$argon2id$v=19$m=65536,t=3,p=4$VQB261NrftTiN9KAgLt8cw==$cqjk58ScnnkP6LTA5aMDoDSza+esVimcil6EweOc560=', 'Somsuk  Fundee', 'SELLER', '0845678901', '2371234567', 'Siam Commercial Bank', '1000111100333', '1000111100333_front.png', '1000111100333_back.png', 1, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(5, 'Somsak', 'itbkk.somsak@ad.sit.kmutt.ac.th', '$argon2id$v=19$m=65536,t=3,p=4$VQB261NrftTiN9KAgLt8cw==$cqjk58ScnnkP6LTA5aMDoDSza+esVimcil6EweOc560=', 'Somsak  Saksit', 'SELLER', '0856789012', '0373456789', 'Bangkok Bank', '1000111100444', '1000111100444_front.png', '1000111100444_back.png', 1, '2024-01-01 08:00:00', '2024-01-01 08:00:00');


INSERT INTO brand (id, name, websiteUrl, isActive, countryOfOrigin, createdOn, updatedOn)
VALUES
(1, 'Samsung', 'https://www.samsung.com', 1, 'South Korea', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(2, 'Apple', 'https://www.apple.com', 1, 'United States', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(3, 'Xiaomi', 'https://www.mi.com', 1, 'China', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(4, 'Huawei', 'https://www.huawei.com', 1, 'China', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(5, 'OnePlus', 'https://www.oneplus.com', 1, 'China', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(6, 'Sony', 'https://www.sony.com', 1, 'Japan', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(7, 'LG', 'https://www.lg.com', 1, 'South Korea', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(8, 'Nokia', 'https://www.nokia.com', 0, 'Finland', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(9, 'Motorola', 'https://www.motorola.com', 0, 'United States', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(10, 'OPPO', 'https://www.oppo.com', 1, 'China', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(11, 'Vivo', 'https://www.vivo.com', 1, 'China', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(12, 'ASUS', 'https://www.asus.com', 1, 'Taiwan', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(13, 'Google', 'https://store.google.com', 1, 'United States', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(14, 'Realme', 'https://www.realme.com', 1, 'China', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(15, 'BlackBerry', 'https://www.blackberry.com', 1, 'Canada', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(16, 'HTC', 'https://www.htc.com', 1, 'Taiwan', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(17, 'ZTE', 'https://www.zte.com', 1, 'China', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(18, 'Lenovo', 'https://www.lenovo.com', 1, 'China', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(19, 'Honor', 'https://www.hihonor.com', 1, 'China', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(20, 'Nothing', 'https://nothing.tech', 1, 'United Kingdom', '2024-01-01 08:00:00', '2024-01-01 08:00:00');

INSERT INTO saleitem 
    (id, seller_id, model, brand_id, description, price, ramGb, screenSizeInch, storageGb, color, quantity, createdOn, updatedOn) VALUES
(1, 3, 'iPhone 14 Pro Max', 2, 'ไอโฟนเรือธงรุ่นล่าสุด มาพร้อม Dynamic Island จอใหญ่สุดในตระกูล กล้องระดับโปร', 42900, 6, 6.7, 512, 'Space Black', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(2, 4, 'iPhone 14', 2, 'ไอโฟนรุ่นใหม่ล่าสุด รองรับ 5G เร็วแรง ถ่ายภาพสวยทุกสภาพแสง', 29700, 6, 6.1, 256, 'Midnight', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(3, 3, 'iPhone 13 Pro', 2, 'ไอโฟนรุ่นโปร จอ ProMotion 120Hz กล้องระดับมืออาชีพ', 33000, 6, 6.1, 256, 'Sierra Blue', 3, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(4, 4, 'iPhone 13', 2, 'Previous gen base model', 23100, 4, 6.1, 128, 'Pink', 10, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(5, 3, 'iPhone 12 Pro Max', 2, '2020 flagship model', 29700, 6, 6.7, 256, 'Pacific Blue', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(6, 4, 'iPhone 12', 2, '2020 base model', 19800, 4, 6.1, 128, 'Purple', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(7, 3, 'iPhone SE 2022', 2, 'Budget-friendly model', 14190, 4, 4.7, 64, 'Starlight', 15, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(8, 4, 'iPhone 14 Plus', 2, 'iPhone 14 Plus 128GB สี Starlightเครื่องศูนย์ไทย โมเดล THแบต 100% มีกล่องครบ ประกันศูนย์ถึง พ.ย. 68 ส่งฟรี', 29700, 6, 6.7, 256, 'Blue', 7, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(9, 3, 'iPhone 13 mini', 2, 'Compact previous gen', 19800, 4, 5.4, 128, 'Green', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(10, 4, 'iPhone 12 mini', 2, 'Compact 2020 model', 16500, 4, 5.4, 64, 'Red', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(16, 3, 'Galaxy S23 Ultra', 1, 'Samsung Galaxy S23 Ultra 512GB สีดำปีศาจสภาพนางฟ้า 99% ไร้รอย แถมเคสแท้ แบตอึดสุดๆ รองรับปากกา S-Penอุปกรณ์ครบกล่อง ประกันศูนย์เหลือ 6 เดือนส่งฟรี', 39600, NULL, 6.8, 512, NULL, 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(17, 4, 'Galaxy S23+', 1, 'Premium flagship model', 33000, 8, 6.6, 256, 'Cream', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(18, 3, 'Galaxy Z Fold4', 1, 'สมาร์ทโฟนพับได้สุดล้ำ จอใหญ่เท่าแท็บเล็ต ทำงานได้หลากหลาย', 59400, 12, 7.6, 256, 'Phantom Green', 3, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(19, 4, 'Galaxy Z Flip4', 1, 'Compact foldable', 33000, 8, 6.7, 128, 'Bora Purple', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(20, 3, 'Galaxy A53 5G', 1, 'มือถือ 5G สเปคดี กล้องเทพ แบตอึด คุ้มค่าน่าใช้', 14850, 6, 6.5, 128, 'Awesome Blue', 12, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(21, 4, 'Galaxy A33 5G', 1, 'Budget 5G phone', 11550, 6, 6.4, 128, 'Awesome White', 15, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(22, 3, 'Galaxy S22', 1, 'เรือธงตัวท็อปจาก Samsung พร้อม S Pen ในตัว กล้อง 200MP ซูมไกลสุด 100x', 26400, 8, 6.1, 128, 'Pink Gold', 7, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(23, 4, 'Galaxy M53', 1, 'Mid-range performance', 14850, 6, 6.7, 128, 'Green', 9, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(24, 3, 'Galaxy A73 5G', 1, 'Premium mid-range', 16500, 8, 6.7, 256, 'Gray', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(25, 4, 'Galaxy S21 FE', 1, 'Fan Edition model', 19800, 6, 6.4, 128, 'Olive', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(31, 3, '13 Pro', 3, 'เรือธงสเปคแรงจาก Xiaomi กล้องไลก้า ชาร์จไว 120W', 33000, 12, 6.73, 256, 'Black', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(32, 4, '13T Pro', 3, 'Xiaomi 13T Pro 12/512GB สี Meadow Greenชิป Dimensity 9200+ เร็วแรงกล้อง Leica ถ่ายรูปสวยขั้นเทพมีที่ชาร์จ 120W ครบกล่องจัดส่งฟรีทั่วประเทศ', 23100, 12, NULL, NULL, 'Alpine Blue', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(33, 3, 'POCO F5', 3, 'มือถือสเปคเทพ เน้นเล่นเกม จอ 120Hz ราคาคุ้มค่า', 13200, 8, 6.67, 256, 'Carbon Black', 10, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(34, 4, 'Redmi Note 12 Pro', 3, 'กล้องคมชัด 108MP แบตอึด ชาร์จเร็ว ราคาโดนใจ', 9900, 8, 6.67, 128, 'Sky Blue', 15, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(35, 3, '12T Pro', 3, 'Previous flagship', 21450, 8, 6.67, 256, 'Cosmic Black', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(36, 4, 'POCO X5 Pro', 3, 'Mid-range performer', 9900, 8, 6.67, 128, 'Yellow', 12, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(37, 3, 'Redmi 12C', 3, 'Budget friendly', 5940, 4, 6.71, 64, 'Ocean Blue', 20, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(38, 4, '12 Lite', 3, 'Slim mid-range', 13200, 8, 6.55, 128, 'Lite Pink', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(39, 3, 'POCO M5', 3, 'Budget gaming', 7590, 6, 6.58, 128, 'Power Black', 14, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(40, 4, 'Redmi Note 11', 3, 'Previous gen mid-range', 8250, 6, 6.43, 128, 'Star Blue', 10, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(46, 3, 'P60 Pro', 4, 'กล้องเรือธงระดับเทพ เซ็นเซอร์ใหญ่พิเศษ ถ่ายภาพกลางคืนสวยเยี่ยม', 36300, 12, 6.67, 256, 'Rococo Pearl', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(47, 4, 'Mate 50 Pro', 4, 'เรือธงตระกูล Mate จอ OLED คมชัด ดีไซน์พรีเมียม', 42900, 8, 6.74, 256, 'Silver Black', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(48, 3, 'nova 11 Pro', 4, 'สมาร์ทโฟนดีไซน์สวย กล้องหน้าคู่ เน้นเซลฟี่ ชาร์จไว', 19800, 8, 6.78, 256, 'Green', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(49, 4, 'P50 Pro', 4, 'Previous flagship', 29700, 8, 6.6, 256, 'Cocoa Gold', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(50, 3, 'nova 10', 4, 'Stylish mid-range', 16500, 8, 6.67, 128, 'Starry Silver', 10, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(51, 4, 'Mate X3', 4, 'Premium foldable', 66000, 12, 7.85, 512, 'Feather Gold', 3, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(52, 3, 'nova 9', 4, 'Previous mid-range', 13200, 8, 6.57, 128, 'Starry Blue', 12, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(53, 4, 'P50 Pocket', 4, 'Foldable fashion', 46200, 8, 6.9, 256, 'Premium Gold', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(54, 3, 'nova Y70', 4, 'Budget friendly', 9900, 4, 6.75, 128, 'Crystal Blue', 15, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(55, 4, 'Mate 40 Pro', 4, 'Classic flagship', 26400, 8, 6.76, 256, 'Mystic Silver', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(61, 3, 'ROG Phone 7', 12, 'สมาร์ทโฟนเกมมิ่งสเปคโหด จอ 165Hz เสียงสเตอริโอคู่ แบตอึด', 33000, 16, 6.78, 512, 'Phantom Black', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(62, 4, 'ROG Phone 6D', 12, 'เกมมิ่งโฟนพลังแรง CPU Dimensity ระบายความร้อนเยี่ยม', 29700, 16, 6.78, 256, 'Space Gray', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(63, 3, 'Zenfone 9', 12, 'มือถือกะทัดรัด สเปคแรง กล้องกันสั่น ใช้ง่ายมือเดียว', 23100, 8, 5.9, 128, 'Midnight Black', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(64, 4, 'ROG Phone 6', 12, 'Previous gaming flagship', 29700, 12, 6.78, 256, 'Storm White', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(65, 3, 'Zenfone 8', 12, 'Previous compact flagship', 19800, 8, 5.9, 128, 'Obsidian Black', 7, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(66, 4, 'ROG Phone 5s', 12, 'Gaming performance', 26400, 12, 6.78, 256, 'Phantom Black', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(67, 3, 'Zenfone 8 Flip', 12, 'Flip camera flagship', 26400, 8, 6.67, 256, 'Galactic Black', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(68, 4, 'ROG Phone 5', 12, 'Classic gaming phone', 23100, 12, 6.78, 256, 'Storm White', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(69, 3, 'Zenfone 7', 12, 'Flip camera classic', 19800, 8, 6.67, 128, 'Aurora Black', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(70, 4, 'ROG Phone 3', 12, 'Legacy gaming phone', 16500, 12, 6.59, 256, 'Black Glare', 3, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(76, 3, 'Find X6 Pro', 10, 'กล้องเทพระดับมืออาชีพ ชิป Snapdragon 8 Gen 2 ชาร์จไว 100W', 33000, 12, 6.82, 256, 'Cosmos Black', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(77, 4, 'Reno9 Pro+', 10, 'OPPO Reno9 Pro+ 5G 256GB สี Glossy Purpleสวยสะดุดตา ใช้งานลื่นสุดๆแบต 4700 mAh รองรับชาร์จไวครบกล่อง + ใบเสร็จศูนย์ส่งฟรี Flash Express', 23100, 12, 6.7, 256, 'Eternal Gold', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(78, 3, 'Find N2 Flip', 10, 'สมาร์ทโฟนพับได้สุดหรู จอนอกใหญ่พิเศษ กล้องคู่คมชัด', 33000, 8, 6.8, 256, 'Astral Black', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(79, 4, 'Reno8 Pro', 10, 'ดีไซน์บางเบา กล้องคมชัด ชาร์จเร็วสุด ระบบเสียงดี', 19800, 8, 6.7, 256, 'Glazed Green', 10, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(80, 3, 'Find X5 Pro', 10, 'Previous flagship', 29700, 12, 6.7, 256, 'Ceramic White', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(81, 4, 'A78', 10, 'Mid-range performer', 9900, 8, 6.56, 128, 'Glowing Black', 15, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(82, 3, 'Reno7', 10, 'Style focused mid-range', 13200, 8, 6.43, 128, 'Startrails Blue', 12, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(83, 4, 'Find X5 Lite', 10, 'Previous gen lite', 14850, 8, 6.43, 128, 'Starry Black', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(84, 3, 'A77', 10, 'Budget friendly', 8250, 6, 6.56, 128, 'Ocean Blue', 20, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
(85, 4, 'Reno6 Pro', 10, 'Classic premium', 16500, 12, 6.55, 256, 'Arctic Blue', 7, '2024-01-01 08:00:00', '2024-01-01 08:00:00');

-- INSERT INTO saleitem (id, model, brand_id, description, price, ramGb, screenSizeInch, storageGb, color, quantity, createdOn, updatedOn)
-- VALUES
-- (1, 'iPhone 14 Pro Max', 2, 'ไอโฟนเรือธงรุ่นล่าสุด มาพร้อม Dynamic Island จอใหญ่สุดในตระกูล กล้องระดับโปร', 42900, 6, 6.7, 512, 'Space Black', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (2, 'iPhone 14', 2, 'ไอโฟนรุ่นใหม่ล่าสุด รองรับ 5G เร็วแรง ถ่ายภาพสวยทุกสภาพแสง', 29700, 6, 6.1, 256, 'Midnight', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (3, 'iPhone 13 Pro', 2, 'ไอโฟนรุ่นโปร จอ ProMotion 120Hz กล้องระดับมืออาชีพ', 33000, 6, 6.1, 256, 'Sierra Blue', 3, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (4, 'iPhone 13', 2, 'Previous gen base model', 23100, 4, 6.1, 128, 'Pink', 10, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (5, 'iPhone 12 Pro Max', 2, '2020 flagship model', 29700, 6, 6.7, 256, 'Pacific Blue', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (6, 'iPhone 12', 2, '2020 base model', 19800, 4, 6.1, 128, 'Purple', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (7, 'iPhone SE 2022', 2, 'Budget-friendly model', 14190, 4, 4.7, 64, 'Starlight', 15, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (8, 'iPhone 14 Plus', 2, 'iPhone 14 Plus 128GB สี Starlight เครื่องศูนย์ไทย โมเดล TH แบต 100% มีกล่องครบ ประกันศูนย์ถึง พ.ย. 68 ส่งฟรี', 29700, 6, 6.7, 256, 'Blue', 7, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (9, 'iPhone 13 mini', 2, 'Compact previous gen', 19800, 4, 5.4, 128, 'Green', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (10, 'iPhone 12 mini', 2, 'Compact 2020 model', 16500, 4, 5.4, 64, 'Red', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (16, 'Galaxy S23 Ultra', 1, 'Samsung Galaxy S23 Ultra 512GB สีดำปีศาจ สภาพนางฟ้า 99% ไร้รอย แถมเคสแท้ แบตอึดสุดๆ รองรับปากกา S-Pen อุปกรณ์ครบกล่อง ประกันศูนย์เหลือ 6 เดือน ส่งฟรี', 39600, NULL, 6.8, 512, NULL, 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (17, 'Galaxy S23+', 1, 'Premium flagship model', 33000, 8, 6.6, 256, 'Cream', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (18, 'Galaxy Z Fold4', 1, 'สมาร์ทโฟนพับได้สุดล้ำ จอใหญ่เท่าแท็บเล็ต ทำงานได้หลากหลาย', 59400, 12, 7.6, 256, 'Phantom Green', 3, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (19, 'Galaxy Z Flip4', 1, 'Compact foldable', 33000, 8, 6.7, 128, 'Bora Purple', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (20, 'Galaxy A53 5G', 1, 'มือถือ 5G สเปคดี กล้องเทพ แบตอึด คุ้มค่าน่าใช้', 14850, 6, 6.5, 128, 'Awesome Blue', 12, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (21, 'Galaxy A33 5G', 1, 'Budget 5G phone', 11550, 6, 6.4, 128, 'Awesome White', 15, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (22, 'Galaxy S22', 1, 'เรือธงตัวท็อปจาก Samsung พร้อม S Pen ในตัว กล้อง 200MP ซูมไกลสุด 100x', 26400, 8, 6.1, 128, 'Pink Gold', 7, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (23, 'Galaxy M53', 1, 'Mid-range performance', 14850, 6, 6.7, 128, 'Green', 9, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (24, 'Galaxy A73 5G', 1, 'Premium mid-range', 16500, 8, 6.7, 256, 'Gray', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (25, 'Galaxy S21 FE', 1, 'Fan Edition model', 19800, 6, 6.4, 128, 'Olive', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (31, '13 Pro', 3, 'เรือธงสเปคแรงจาก Xiaomi กล้องไลก้า ชาร์จไว 120W', 33000, 12, 6.73, 256, 'Black', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (32, '13T Pro', 3, 'Xiaomi 13T Pro 12/512GB สี Meadow Green ชิป Dimensity 9200+ เร็วแรง กล้อง Leica ถ่ายรูปสวยขั้นเทพ มีที่ชาร์จ 120W ครบกล่อง จัดส่งฟรีทั่วประเทศ', 23100, 12, NULL, NULL, 'Alpine Blue', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (33, 'POCO F5', 3, 'มือถือสเปคเทพ เน้นเล่นเกม จอ 120Hz ราคาคุ้มค่า', 13200, 8, 6.67, 256, 'Carbon Black', 10, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (34, 'Redmi Note 12 Pro', 3, 'กล้องคมชัด 108MP แบตอึด ชาร์จเร็ว ราคาโดนใจ', 9900, 8, 6.67, 128, 'Sky Blue', 15, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (35, '12T Pro', 3, 'Previous flagship', 21450, 8, 6.67, 256, 'Cosmic Black', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (36, 'POCO X5 Pro', 3, 'Mid-range performer', 9900, 8, 6.67, 128, 'Yellow', 12, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (37, 'Redmi 12C', 3, 'Budget friendly', 5940, 4, 6.71, 64, 'Ocean Blue', 20, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (38, '12 Lite', 3, 'Slim mid-range', 13200, 8, 6.55, 128, 'Lite Pink', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (39, 'POCO M5', 3, 'Budget gaming', 7590, 6, 6.58, 128, 'Power Black', 14, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (40, 'Redmi Note 11', 3, 'Previous gen mid-range', 8250, 6, 6.43, 128, 'Star Blue', 10, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (46, 'P60 Pro', 4, 'กล้องเรือธงระดับเทพ เซ็นเซอร์ใหญ่พิเศษ ถ่ายภาพกลางคืนสวยเยี่ยม', 36300, 12, 6.67, 256, 'Rococo Pearl', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (47, 'Mate 50 Pro', 4, 'เรือธงตระกูล Mate จอ OLED คมชัด ดีไซน์พรีเมียม', 42900, 8, 6.74, 256, 'Silver Black', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (48, 'nova 11 Pro', 4, 'สมาร์ทโฟนดีไซน์สวย กล้องหน้าคู่ เน้นเซลฟี่ ชาร์จไว', 19800, 8, 6.78, 256, 'Green', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (49, 'P50 Pro', 4, 'Previous flagship', 29700, 8, 6.6, 256, 'Cocoa Gold', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (50, 'nova 10', 4, 'Stylish mid-range', 16500, 8, 6.67, 128, 'Starry Silver', 10, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (51, 'Mate X3', 4, 'Premium foldable', 66000, 12, 7.85, 512, 'Feather Gold', 3, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (52, 'nova 9', 4, 'Previous mid-range', 13200, 8, 6.57, 128, 'Starry Blue', 12, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (53, 'P50 Pocket', 4, 'Foldable fashion', 46200, 8, 6.9, 256, 'Premium Gold', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (54, 'nova Y70', 4, 'Budget friendly', 9900, 4, 6.75, 128, 'Crystal Blue', 15, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (55, 'Mate 40 Pro', 4, 'Classic flagship', 26400, 8, 6.76, 256, 'Mystic Silver', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (61, 'ROG Phone 7', 12, 'สมาร์ทโฟนเกมมิ่งสเปคโหด จอ 165Hz เสียงสเตอริโอคู่ แบตอึด', 33000, 16, 6.78, 512, 'Phantom Black', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (62, 'ROG Phone 6D', 12, 'เกมมิ่งโฟนพลังแรง CPU Dimensity ระบายความร้อนเยี่ยม', 29700, 16, 6.78, 256, 'Space Gray', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (63, 'Zenfone 9', 12, 'มือถือกะทัดรัด สเปคแรง กล้องกันสั่น ใช้ง่ายมือเดียว', 23100, 8, 5.9, 128, 'Midnight Black', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (64, 'ROG Phone 6', 12, 'Previous gaming flagship', 29700, 12, 6.78, 256, 'Storm White', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (65, 'Zenfone 8', 12, 'Previous compact flagship', 19800, 8, 5.9, 128, 'Obsidian Black', 7, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (66, 'ROG Phone 5s', 12, 'Gaming performance', 26400, 12, 6.78, 256, 'Phantom Black', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (67, 'Zenfone 8 Flip', 12, 'Flip camera flagship', 26400, 8, 6.67, 256, 'Galactic Black', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (68, 'ROG Phone 5', 12, 'Classic gaming phone', 23100, 12, 6.78, 256, 'Storm White', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (69, 'Zenfone 7', 12, 'Flip camera classic', 19800, 8, 6.67, 128, 'Aurora Black', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (70, 'ROG Phone 3', 12, 'Legacy gaming phone', 16500, 12, 6.59, 256, 'Black Glare', 3, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (76, 'Find X6 Pro', 10, 'กล้องเทพระดับมืออาชีพ ชิป Snapdragon 8 Gen 2 ชาร์จไว 100W', 33000, 12, 6.82, 256, 'Cosmos Black', 5, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (77, 'Reno9 Pro+', 10, 'OPPO Reno9 Pro+ 5G 256GB สี Glossy Purple สวยสะดุดตา ใช้งานลื่นสุดๆ แบต 4700 mAh รองรับชาร์จไว ครบกล่อง + ใบเสร็จศูนย์ ส่งฟรี Flash Express', 23100, 12, 6.7, 256, 'Eternal Gold', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (78, 'Find N2 Flip', 10, 'สมาร์ทโฟนพับได้สุดหรู จอนอกใหญ่พิเศษ กล้องคู่คมชัด', 33000, 8, 6.8, 256, 'Astral Black', 4, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (79, 'Reno8 Pro', 10, 'ดีไซน์บางเบา กล้องคมชัด ชาร์จเร็วสุด ระบบเสียงดี', 19800, 8, 6.7, 256, 'Glazed Green', 10, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (80, 'Find X5 Pro', 10, 'Previous flagship', 29700, 12, 6.7, 256, 'Ceramic White', 6, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (81, 'A78', 10, 'Mid-range performer', 9900, 8, 6.56, 128, 'Glowing Black', 15, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (82, 'Reno7', 10, 'Style focused mid-range', 13200, 8, 6.43, 128, 'Startrails Blue', 12, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (83, 'Find X5 Lite', 10, 'Previous gen lite', 14850, 8, 6.43, 128, 'Starry Black', 8, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (84, 'A77', 10, 'Budget friendly', 8250, 6, 6.56, 128, 'Ocean Blue', 20, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (85, 'Reno6 Pro', 10, 'Classic premium', 16500, 12, 6.55, 256, 'Arctic Blue', 7, '2024-01-01 08:00:00', '2024-01-01 08:00:00');

-- Insert sample data for PBI 19: User Registration (Buyer and Seller)
-- INSERT INTO users (id, nickname, email, password, fullname, account_type, mobile_number, bank_account_number, bank_name, national_id_number, national_id_front_photo, national_id_back_photo, is_active, createdOn, updatedOn)
-- VALUES
-- -- Buyer accounts (isActive = false as per specification)
-- (1, 'john_doe', 'john.doe@email.com', 'JohnPass123!', 'John Doe', 'BUYER', NULL, NULL, NULL, NULL, NULL, NULL, 0, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (2, 'jane_smith', 'jane.smith@email.com', 'JanePass123!', 'Jane Smith', 'BUYER', NULL, NULL, NULL, NULL, NULL, NULL, 0, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (3, 'bob_wilson', 'bob.wilson@email.com', 'BobPass123!', 'Bob Wilson', 'BUYER', NULL, NULL, NULL, NULL, NULL, NULL, 0, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),

-- -- Seller accounts (isActive = false as per specification)
-- (4, 'tech_store', 'tech.store@email.com', 'TechPass123!', 'Tech Store Co., Ltd.', 'SELLER', '0812345678', '1234567890', 'Bangkok Bank', '1234567890123', 'id_front_tech.jpg', 'id_back_tech.jpg', 0, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (5, 'mobile_shop', 'mobile.shop@email.com', 'MobilePass123!', 'Mobile Shop Enterprise', 'SELLER', '0898765432', '0987654321', 'Siam Commercial Bank', '9876543210987', 'id_front_mobile.jpg', 'id_back_mobile.jpg', 0, '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (6, 'phone_center', 'phone.center@email.com', 'PhonePass123!', 'Phone Center Co., Ltd.', 'SELLER', '0855555555', '5555555555', 'Kasikorn Bank', '5555555555555', 'id_front_phone.jpg', 'id_back_phone.jpg', 0, '2024-01-01 08:00:00', '2024-01-01 08:00:00');

-- -- Insert sample data for user photos (national ID photos)
-- INSERT INTO user_photo (id, user_id, photo_url, photo_key, file_name, file_size, mime_type, photo_type, createdOn, updatedOn)
-- VALUES
-- -- Photos for tech_store (user_id = 4)
-- (1, 4, 'https://example.com/id-front-1.jpg', 'national_id_front_tech_store', 'front_id_tech_store.jpg', 2048576, 'image/jpeg', 'NATIONAL_ID_FRONT', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (2, 4, 'https://example.com/id-back-1.jpg', 'national_id_back_tech_store', 'back_id_tech_store.jpg', 1987456, 'image/jpeg', 'NATIONAL_ID_BACK', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),

-- -- Photos for mobile_shop (user_id = 5)
-- (3, 5, 'https://example.com/id-front-2.jpg', 'national_id_front_mobile_shop', 'front_id_mobile_shop.jpg', 2156544, 'image/jpeg', 'NATIONAL_ID_FRONT', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (4, 5, 'https://example.com/id-back-2.jpg', 'national_id_back_mobile_shop', 'back_id_mobile_shop.jpg', 2018560, 'image/jpeg', 'NATIONAL_ID_BACK', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),

-- -- Photos for phone_center (user_id = 6)
-- (5, 6, 'https://example.com/id-front-3.jpg', 'national_id_front_phone_center', 'front_id_phone_center.jpg', 1895424, 'image/jpeg', 'NATIONAL_ID_FRONT', '2024-01-01 08:00:00', '2024-01-01 08:00:00'),
-- (6, 6, 'https://example.com/id-back-3.jpg', 'national_id_back_phone_center', 'back_id_phone_center.jpg', 1953280, 'image/jpeg', 'NATIONAL_ID_BACK', '2024-01-01 08:00:00', '2024-01-01 08:00:00');
