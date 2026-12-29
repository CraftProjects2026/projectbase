CREATE DATABASE stationery_db;

USE stationery_db;

CREATE TABLE stationery_items (
    item_id INT PRIMARY KEY AUTO_INCREMENT,
    item_code VARCHAR(20) UNIQUE NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    brand VARCHAR(50),
    purchase_price DECIMAL(10,2) NOT NULL,
    selling_price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    reorder_level INT NOT NULL DEFAULT 10,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE stationery_sales (
    sale_id INT PRIMARY KEY AUTO_INCREMENT,
    item_id INT NOT NULL,
    quantity_sold INT NOT NULL,
    selling_price DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (item_id)
    REFERENCES stationery_items(item_id)
);

INSERT INTO stationery_items
(item_code, item_name, category, brand, purchase_price,
selling_price, quantity, reorder_level)
VALUES
('ST101', 'Notebook', 'Books', 'Classmate', 40, 50, 100, 20),
('ST102', 'Blue Pen', 'Writing', 'Reynolds', 5, 10, 200, 30),
('ST103', 'Pencil', 'Writing', 'Nataraj', 3, 5, 150, 25),
('ST104', 'Eraser', 'Accessories', 'Camlin', 3, 5, 100, 20),
('ST105', 'Geometry Box', 'Instruments', 'Camlin', 60, 80, 50, 10),
('ST106', 'A4 Paper Pack', 'Paper', 'JK Copier', 180, 220, 40, 10);