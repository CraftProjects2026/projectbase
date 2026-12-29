CREATE DATABASE employee_attendance_db;

USE employee_attendance_db;

CREATE TABLE employees (
    employee_id INT PRIMARY KEY AUTO_INCREMENT,
    employee_code VARCHAR(20) UNIQUE NOT NULL,
    employee_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    department VARCHAR(100),
    designation VARCHAR(100)
);

CREATE TABLE attendance (
    attendance_id INT PRIMARY KEY AUTO_INCREMENT,
    employee_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    status ENUM('Present', 'Absent', 'Leave') NOT NULL,
    remarks VARCHAR(255),

    FOREIGN KEY (employee_id)
    REFERENCES employees(employee_id),

    UNIQUE (employee_id, attendance_date)
);

INSERT INTO employees
(employee_code, employee_name, email, department, designation)
VALUES
('EMP101', 'Rahul Kumar', 'rahul@gmail.com', 'IT', 'Developer'),
('EMP102', 'Priya Sharma', 'priya@gmail.com', 'HR', 'HR Executive'),
('EMP103', 'Arun Kumar', 'arun@gmail.com', 'Finance', 'Accountant'),
('EMP104', 'Sneha Patil', 'sneha@gmail.com', 'IT', 'Tester'),
('EMP105', 'Kiran Rao', 'kiran@gmail.com', 'Sales', 'Sales Executive');

SELECT * FROM employees;

SELECT * FROM attendance;