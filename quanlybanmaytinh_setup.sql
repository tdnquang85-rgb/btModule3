USE quanlybanmaytinh;

-- Mở rộng bảng products để có tên sản phẩm, giá bán và mô tả thông số dài hơn
ALTER TABLE products
    ADD COLUMN productName VARCHAR(150) NULL AFTER categoryID,
    ADD COLUMN price DECIMAL(15, 2) NOT NULL DEFAULT 0 AFTER parameters,
    MODIFY COLUMN parameters VARCHAR(255) NULL;

ALTER TABLE customers
    MODIFY COLUMN address VARCHAR(200) NULL;

ALTER TABLE warranty
    MODIFY COLUMN warrantyDescription VARCHAR(255) NULL,
    MODIFY COLUMN warrantyStatus VARCHAR(30) NULL;

-- Bảng tài khoản đăng nhập liên kết với staff / customers
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    staffID INT NULL,
    customerID INT NULL,
    CONSTRAINT fk_users_staff FOREIGN KEY (staffID) REFERENCES staff(staffID) ON DELETE SET NULL,
    CONSTRAINT fk_users_customer FOREIGN KEY (customerID) REFERENCES customers(customerID) ON DELETE SET NULL
);

-- Bảng chi tiết từng sản phẩm trong đơn hàng (khắc phục giới hạn PK của ordersdetail)
CREATE TABLE IF NOT EXISTS order_items (
    orderItemID INT AUTO_INCREMENT PRIMARY KEY,
    orderID INT NOT NULL,
    productID INT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(15, 2) NOT NULL,
    CONSTRAINT fk_order_items_order FOREIGN KEY (orderID) REFERENCES orders(orderID) ON DELETE CASCADE,
    CONSTRAINT fk_order_items_product FOREIGN KEY (productID) REFERENCES products(productID)
);

-- Bảng lưu các serial cụ thể đã xuất cho từng đơn hàng
CREATE TABLE IF NOT EXISTS order_serials (
    orderID INT NOT NULL,
    serialID INT NOT NULL,
    PRIMARY KEY (orderID, serialID),
    CONSTRAINT fk_order_serials_order FOREIGN KEY (orderID) REFERENCES orders(orderID) ON DELETE CASCADE,
    CONSTRAINT fk_order_serials_serial FOREIGN KEY (serialID) REFERENCES serials(serialID)
);

-- Dữ liệu mẫu (chỉ thêm khi bảng còn trống)
INSERT INTO categories (categoryName, discription)
SELECT * FROM (
    SELECT 'Laptop Văn Phòng' AS categoryName, 'Laptop mỏng nhẹ cho học tập và làm việc' AS discription
    UNION ALL SELECT 'Laptop Gaming', 'Laptop cấu hình cao chuyên game và đồ họa'
    UNION ALL SELECT 'PC Để Bàn', 'Máy tính để bàn lắp ráp và đồng bộ'
    UNION ALL SELECT 'Màn Hình', 'Màn hình máy tính IPS, tần số quét cao'
    UNION ALL SELECT 'Linh Kiện & Phụ Kiện', 'RAM, SSD, bàn phím, chuột máy tính'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM categories LIMIT 1);

INSERT INTO staff (staffName, position, phoneNumber, email)
SELECT * FROM (
    SELECT 'Nguyễn Văn Quản Lý', 'Quản trị', '0901000001', 'admin@pcshop.vn'
    UNION ALL SELECT 'Trần Thị Kỹ Thuật', 'Kỹ thuật', '0901000002', 'kythuat@pcshop.vn'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM staff LIMIT 1);

INSERT INTO customers (customerName, phoneNumber, email, address)
SELECT * FROM (
    SELECT 'Lê Minh Khách', '0912345678', 'khach1@gmail.com', '123 Cầu Giấy, Hà Nội'
    UNION ALL SELECT 'Phạm Thu Hà', '0987654321', 'thuha@gmail.com', '45 Lê Lợi, TP.HCM'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM customers LIMIT 1);

INSERT INTO users (username, password, full_name, role, staffID, customerID)
SELECT 'admin', '123456', 'Nguyễn Văn Quản Lý', 'ADMIN',
       (SELECT staffID FROM staff ORDER BY staffID LIMIT 1), NULL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (username, password, full_name, role, staffID, customerID)
SELECT 'khach1', '123456', 'Lê Minh Khách', 'CUSTOMER', NULL,
       (SELECT customerID FROM customers ORDER BY customerID LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'khach1');

INSERT INTO supplier (supplierName, phone, email, address)
SELECT * FROM (
    SELECT 'Công ty TNHH Phân Phối Synnex FPT', '02473008888', 'contact@synnexfpt.com', 'Hà Nội'
    UNION ALL SELECT 'Nhà phân phối Digiworld', '02839290059', 'sales@digiworld.com.vn', 'TP.HCM'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM supplier LIMIT 1);

INSERT INTO products (categoryID, productName, manufacturer, parameters, price, warrantyPriod)
SELECT * FROM (
    SELECT 1, 'Dell Inspiron 15 3530', 'Dell', 'Core i5-1335U / RAM 16GB / SSD 512GB / 15.6 FHD', 16490000, 12
    UNION ALL SELECT 1, 'ASUS Zenbook 14 OLED', 'ASUS', 'Core Ultra 5 125H / RAM 16GB / SSD 512GB / OLED', 22990000, 24
    UNION ALL SELECT 2, 'Lenovo LOQ 15IRX9', 'Lenovo', 'Core i7-13650HX / RAM 16GB / RTX 4060 / 144Hz', 28990000, 24
    UNION ALL SELECT 3, 'PC Gaming RTX 4060', 'Custom PC', 'Core i5-13400F / RAM 16GB / SSD 512GB / RTX 4060', 19500000, 36
    UNION ALL SELECT 4, 'LG UltraGear 24GS60F', 'LG', '24 inch FHD / Tấm nền IPS / 180Hz / 1ms', 3490000, 24
    UNION ALL SELECT 5, 'SSD Samsung 980 NVMe 1TB', 'Samsung', 'M.2 PCIe Gen 3x4 / Đọc 3500MB/s', 1990000, 60
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM products LIMIT 1);

-- Tạo phiếu nhập mẫu và serial tồn kho nếu chưa có phiếu nhập nào
INSERT INTO grn (supplierID, staffID, GRNDate, sum)
SELECT 1, 1, CURDATE(), 0
WHERE NOT EXISTS (SELECT 1 FROM grn LIMIT 1);

INSERT INTO inputdetail (productID, quantity, inputPrice)
SELECT p.productID, 3, ROUND(p.price * 0.85, 0)
FROM products p
WHERE NOT EXISTS (SELECT 1 FROM inputdetail LIMIT 1);

INSERT INTO serials (productID, GRNID, productStatus)
SELECT p.productID, (SELECT GRNID FROM grn ORDER BY GRNID LIMIT 1), 'Còn hàng'
FROM products p
CROSS JOIN (SELECT 1 AS n UNION ALL SELECT 2 UNION ALL SELECT 3) nums
WHERE NOT EXISTS (SELECT 1 FROM serials LIMIT 1);

UPDATE grn g
SET sum = (SELECT COALESCE(SUM(quantity * inputPrice), 0) FROM inputdetail)
WHERE g.GRNID = (SELECT min_id FROM (SELECT MIN(GRNID) AS min_id FROM grn) t);
