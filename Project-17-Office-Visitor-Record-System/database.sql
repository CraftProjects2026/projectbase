CREATE DATABASE office_visitor_db;

USE office_visitor_db;

CREATE TABLE visitors (
    visitor_id INT PRIMARY KEY AUTO_INCREMENT,
    visitor_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    email VARCHAR(100),
    address VARCHAR(255),
    purpose VARCHAR(255) NOT NULL,
    employee_to_meet VARCHAR(100) NOT NULL,
    department VARCHAR(100),
    check_in DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    check_out DATETIME NULL,
    status ENUM('IN', 'OUT') DEFAULT 'IN'
);

-- Sample visitor records
INSERT INTO visitors
(visitor_name, phone, email, address, purpose,
 employee_to_meet, department, check_in, status)
VALUES
('Rahul Kumar', '9876543210', 'rahul@gmail.com',
 'Bengaluru', 'Project Discussion', 'Arun Kumar',
 'IT', NOW(), 'IN'),

('Priya Sharma', '9876543211', 'priya@gmail.com',
 'Mysuru', 'Interview', 'HR Manager',
 'HR', NOW(), 'IN'),

('Kiran Rao', '9876543212', 'kiran@gmail.com',
 'Hubballi', 'Business Meeting', 'Manager',
 'Sales', NOW(), 'OUT');

-- Display all visitors
SELECT * FROM visitors;

-- Display currently checked-in visitors
SELECT * FROM visitors WHERE status = 'IN';