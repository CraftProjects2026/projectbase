CREATE DATABASE complaint_db;

USE complaint_db;

-- Users Table
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Complaints Table
CREATE TABLE complaints (
    complaint_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    category VARCHAR(100) NOT NULL,
    subject VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    status ENUM(
        'Pending',
        'In Progress',
        'Resolved',
        'Rejected'
    ) DEFAULT 'Pending',
    admin_remarks TEXT,
    complaint_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE RESTRICT
);

-- Admin Table
CREATE TABLE admin (
    admin_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

-- Default Admin Account (Academic Demo)
INSERT INTO admin (username, password)
VALUES ('admin', 'admin123');

-- Sample User
INSERT INTO users (full_name, email, phone)
VALUES ('Rahul Kumar', 'rahul@gmail.com', '9876543210');

-- Sample Complaint
INSERT INTO complaints (
    user_id,
    category,
    subject,
    description
)
VALUES (
    1,
    'Infrastructure',
    'Classroom Fan Not Working',
    'The fan in classroom number 101 is not working.'
);

-- View Users
SELECT * FROM users;

-- View Complaints
SELECT * FROM complaints;

-- View Admin
SELECT * FROM admin;