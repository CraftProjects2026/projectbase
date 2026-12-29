CREATE DATABASE contact_db;

USE contact_db;

CREATE TABLE contacts (
    contact_id INT PRIMARY KEY AUTO_INCREMENT,
    contact_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100),
    address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO contacts
(contact_name, phone, email, address)
VALUES
('Kavi', '9876543210', 'kaviz@gmail.com', 'Almora'),
('Priya Sharma', '9876543211', 'priya@gmail.com', 'Mysuru'),
('Guru', '9876543212', 'guru@gmail.com', 'Karnataka');

SELECT * FROM contacts;