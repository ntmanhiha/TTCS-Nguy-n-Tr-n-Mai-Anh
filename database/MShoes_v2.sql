IF DB_ID(N'MShoes_v2') IS NULL CREATE DATABASE MShoes_v2;
GO
USE MShoes_v2;
GO

IF OBJECT_ID('order_detail','U') IS NOT NULL DROP TABLE order_detail;
IF OBJECT_ID('orders','U') IS NOT NULL DROP TABLE orders;
IF OBJECT_ID('product_stock','U') IS NOT NULL DROP TABLE product_stock;
IF OBJECT_ID('product','U') IS NOT NULL DROP TABLE product;
IF OBJECT_ID('category','U') IS NOT NULL DROP TABLE category;
IF OBJECT_ID('account','U') IS NOT NULL DROP TABLE account;
GO

CREATE TABLE account (
    id INT IDENTITY(1,1) PRIMARY KEY,
    username VARCHAR(40) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name NVARCHAR(100) NOT NULL,
    email VARCHAR(120),
    role VARCHAR(10) NOT NULL CHECK(role IN ('USER','ADMIN'))
);

CREATE TABLE category (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE product (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(120) NOT NULL,
    image NVARCHAR(200) NOT NULL,
    price DECIMAL(18,2) NOT NULL CHECK(price >= 0),
    title NVARCHAR(180) NOT NULL,
    description NVARCHAR(800) NOT NULL,
    category_id INT NOT NULL FOREIGN KEY REFERENCES category(id),
    active BIT NOT NULL DEFAULT 1
);

CREATE TABLE product_stock (
    id INT IDENTITY(1,1) PRIMARY KEY,
    product_id INT NOT NULL FOREIGN KEY REFERENCES product(id),
    size VARCHAR(10) NOT NULL,
    stock INT NOT NULL CHECK(stock >= 0),
    CONSTRAINT UQ_product_stock_product_size UNIQUE(product_id, size)
);

CREATE TABLE orders (
    id INT IDENTITY(1,1) PRIMARY KEY,
    account_id INT NOT NULL FOREIGN KEY REFERENCES account(id),
    total_amount DECIMAL(18,2) NOT NULL CHECK(total_amount >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);

CREATE TABLE order_detail (
    id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL FOREIGN KEY REFERENCES orders(id),
    product_id INT NOT NULL FOREIGN KEY REFERENCES product(id),
    product_stock_id INT NOT NULL FOREIGN KEY REFERENCES product_stock(id),
    size VARCHAR(10) NOT NULL,
    quantity INT NOT NULL CHECK(quantity > 0),
    unit_price DECIMAL(18,2) NOT NULL CHECK(unit_price >= 0)
);
GO

INSERT account(username,password,full_name,email,role) VALUES
('admin','admin123',N'Quản trị viên','admin@mshoes.vn','ADMIN'),
('user','user123',N'Khách hàng Demo','user@mshoes.vn','USER');

INSERT category(name) VALUES
(N'Adidas'),(N'Nike'),(N'Converse'),(N'Biti''s');

INSERT product(name,image,price,title,description,category_id) VALUES
(N'Adidas Falcon Red',N'Adidas Falcon Red.jpg',1400000,N'Adidas Energy Falcon Red Edition',N'Phiên bản màu đỏ nổi bật, đế cao su chống trượt bền bỉ.',1),
(N'Adidas Energy Falcon',N'Adidas Energy Falcon.jpg',1650000,N'Giày chạy bộ năng động',N'Thiết kế nhẹ và thoáng khí cho hoạt động hằng ngày.',1),
(N'Adidas Adilette Boost',N'Adidas Adilette Boost.jpg',990000,N'Dép thể thao êm ái',N'Đế Boost đàn hồi, phù hợp đi chơi và thư giãn.',1),
(N'Nike Air Zoom',N'Nike Air Zoom EE9266.jpg',2250000,N'Tốc độ và phản hồi lực',N'Công nghệ Zoom hỗ trợ bước chạy linh hoạt.',2),
(N'Nike Copa Tango',N'Nike Copa Tango 18.3.jpg',1790000,N'Phong cách sân cỏ',N'Thân giày ôm chân, kiểm soát bóng tốt.',2),
(N'Converse Athletic Men',N'Converse Athletic Men.jpg',1150000,N'Classic streetwear',N'Mẫu sneaker đơn giản, dễ phối đồ.',3),
(N'Converse Winter Boots',N'Converse Winter Boots.jpg',1900000,N'Boots mùa đông',N'Cổ cao thời trang với lớp lót ấm áp.',3),
(N'Biti Hunter Mountain',N'Biti Hunter Mountain.jpg',980000,N'Tự hào thương hiệu Việt',N'Bền nhẹ, phù hợp cho hành trình khám phá.',4);

INSERT product_stock(product_id, size, stock) VALUES
(1,'38',6),(1,'39',8),(1,'40',5),(1,'41',3),(1,'42',0),
(2,'38',4),(2,'39',7),(2,'40',9),(2,'41',4),(2,'42',2),
(3,'39',5),(3,'40',5),(3,'41',2),(3,'42',1),
(4,'39',6),(4,'40',8),(4,'41',4),(4,'42',2),(4,'43',1),
(5,'39',3),(5,'40',6),(5,'41',3),(5,'42',0),
(6,'38',5),(6,'39',5),(6,'40',4),(6,'41',4),(6,'42',2),
(7,'39',2),(7,'40',3),(7,'41',3),(7,'42',1),
(8,'38',7),(8,'39',6),(8,'40',5),(8,'41',2),(8,'42',1);
GO

-- Tài khoản demo:
-- admin / admin123
-- user / user123

-- Kiểm tra nhanh tồn kho theo từng mẫu giày
SELECT p.id, p.name, v.size, v.stock
FROM product p
JOIN product_stock v ON v.product_id = p.id
ORDER BY p.id, TRY_CONVERT(INT, v.size), v.size;
GO
