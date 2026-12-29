CREATE DATABASE inventory_db;

USE inventory_db;

-- Products table
CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_code VARCHAR(30) UNIQUE NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    category VARCHAR(100),
    supplier VARCHAR(100),
    purchase_price DECIMAL(10,2) NOT NULL,
    selling_price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    reorder_level INT NOT NULL DEFAULT 5,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sales table
CREATE TABLE sales (
    sale_id INT PRIMARY KEY AUTO_INCREMENT,
    product_id INT NOT NULL,
    quantity_sold INT NOT NULL,
    selling_price DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (product_id)
        REFERENCES products(product_id)
);

-- Sample products
INSERT INTO products
(product_code, product_name, category, supplier,
 purchase_price, selling_price, quantity, reorder_level)
VALUES
('PRD101', 'Laptop', 'Electronics', 'Dell Suppliers',
 40000, 45000, 10, 3),

('PRD102', 'Keyboard', 'Accessories', 'HP Suppliers',
 500, 800, 25, 5),

('PRD103', 'Mouse', 'Accessories', 'Logitech Suppliers',
 250, 450, 30, 5),

('PRD104', 'Monitor', 'Electronics', 'Samsung Suppliers',
 7000, 8500, 8, 2),

('PRD105', 'Printer', 'Electronics', 'Canon Suppliers',
 8000, 9500, 4, 5);

-- Verify products
SELECT * FROM products;

-- Verify sales
SELECT * FROM sales;