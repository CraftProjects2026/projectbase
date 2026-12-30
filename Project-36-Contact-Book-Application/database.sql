CREATE DATABASE contact_book_db;

USE contact_book_db;

CREATE TABLE contacts (
    contact_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100),
    address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sample records
INSERT INTO contacts (name, phone, email, address)
VALUES
('Rahul Kumar', '9876543210', 'rahul@gmail.com', 'Bengaluru'),
('Priya Sharma', '9876543211', 'priya@gmail.com', 'Mysuru'),
('Amit Kumar', '9876543212', 'amit@gmail.com', 'Gadag');

SELECT * FROM contacts;