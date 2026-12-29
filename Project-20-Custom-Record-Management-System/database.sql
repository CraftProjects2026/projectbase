CREATE DATABASE customer_db;

USE customer_db;

CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_code VARCHAR(20) UNIQUE NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(15) NOT NULL,
    gender VARCHAR(10),
    address VARCHAR(255),
    city VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO customers
(customer_code, customer_name, email, phone, gender, address, city)
VALUES
('CUS101', 'Rahul Kumar', 'rahul@gmail.com',
 '9876543210', 'Male', 'MG Road', 'Bengaluru'),

('CUS102', 'Priya Sharma', 'priya@gmail.com',
 '9876543211', 'Female', 'Station Road', 'Gadag'),

('CUS103', 'Kiran Rao', 'kiran@gmail.com',
 '9876543212', 'Male', 'Market Road', 'Hubli'),

('CUS104', 'Sneha Patil', 'sneha@gmail.com',
 '9876543213', 'Female', 'College Road', 'Dharwad'),

('CUS105', 'Amit Kumar', 'amit@gmail.com',
 '9876543214', 'Male', 'Main Road', 'Belgaum');