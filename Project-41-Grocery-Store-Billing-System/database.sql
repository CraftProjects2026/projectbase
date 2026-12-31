CREATE DATABASE grocery_store_db;

USE grocery_store_db;

CREATE TABLE products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0
);

CREATE TABLE bills (
    bill_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100),
    total_amount DECIMAL(10,2) NOT NULL,
    bill_date DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE bill_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (bill_id) REFERENCES bills(bill_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

INSERT INTO products
(product_name, category, price, stock_quantity)
VALUES
('Rice 1kg', 'Grains', 60.00, 100),
('Wheat Flour 1kg', 'Grains', 45.00, 80),
('Sugar 1kg', 'Grocery', 50.00, 70),
('Milk 1L', 'Dairy', 30.00, 50),
('Cooking Oil 1L', 'Oil', 140.00, 40),
('Tea Powder 250g', 'Beverages', 90.00, 30),
('Salt 1kg', 'Grocery', 20.00, 60);