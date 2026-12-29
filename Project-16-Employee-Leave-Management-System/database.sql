CREATE DATABASE employee_leave_db;

USE employee_leave_db;

-- Employee table
CREATE TABLE employees (
    employee_id INT PRIMARY KEY AUTO_INCREMENT,
    employee_code VARCHAR(20) UNIQUE NOT NULL,
    employee_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    department VARCHAR(100),
    designation VARCHAR(100)
);

-- Leave applications table
CREATE TABLE leave_applications (
    leave_id INT PRIMARY KEY AUTO_INCREMENT,
    employee_id INT NOT NULL,
    leave_type VARCHAR(50) NOT NULL,
    from_date DATE NOT NULL,
    to_date DATE NOT NULL,
    reason TEXT NOT NULL,
    status ENUM('Pending', 'Approved', 'Rejected')
        DEFAULT 'Pending',
    applied_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    admin_remark VARCHAR(255),

    FOREIGN KEY (employee_id)
        REFERENCES employees(employee_id)
);

-- Sample employees
INSERT INTO employees
(employee_code, employee_name, email, department, designation)
VALUES
('EMP101', 'Rahul Kumar', 'rahul@gmail.com', 'IT', 'Developer'),
('EMP102', 'Priya Sharma', 'priya@gmail.com', 'HR', 'HR Executive'),
('EMP103', 'Arun Kumar', 'arun@gmail.com', 'Finance', 'Accountant'),
('EMP104', 'Sneha Patil', 'sneha@gmail.com', 'IT', 'Tester'),
('EMP105', 'Kiran Rao', 'kiran@gmail.com', 'Sales', 'Sales Executive');

-- Admin table
CREATE TABLE admin (
    admin_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);

INSERT INTO admin (username, password)
VALUES ('admin', 'admin123');

-- Check tables
SELECT * FROM employees;
SELECT * FROM leave_applications;
SELECT * FROM admin;