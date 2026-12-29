CREATE DATABASE employee_db;

USE employee_db;

CREATE TABLE employees (
    employee_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(10) NOT NULL,
    gender VARCHAR(10),
    department VARCHAR(100),
    designation VARCHAR(100),
    joining_date DATE,
    salary DECIMAL(10,2)
);

INSERT INTO employees
(employee_name, email, phone, gender, department,
 designation, joining_date, salary)
VALUES
('Rahul Kumar', 'rahul@gmail.com', '9876543210',
 'Male', 'IT', 'Software Developer', '2025-01-10', 35000),

('Priya Sharma', 'priya@gmail.com', '9876543211',
 'Female', 'HR', 'HR Executive', '2024-06-15', 28000),

('Arun Kumar', 'arun@gmail.com', '9876543212',
 'Male', 'Finance', 'Accountant', '2023-08-20', 30000),
('Sneha Patil', 'sneha@gmail.com', '9876543213',
 'Female', 'IT', 'Java Developer', '2025-03-01', 40000);