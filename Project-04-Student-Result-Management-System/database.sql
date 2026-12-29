CREATE DATABASE student_result_db;

USE student_result_db;

-- Admin Table
CREATE TABLE admin (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL
);

-- Student Table
CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    register_number VARCHAR(30) UNIQUE NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    course VARCHAR(50) NOT NULL,
    semester INT NOT NULL
);

-- Subject Table
CREATE TABLE subjects (
    subject_id INT AUTO_INCREMENT PRIMARY KEY,
    subject_code VARCHAR(20) UNIQUE NOT NULL,
    subject_name VARCHAR(100) NOT NULL,
    max_marks INT NOT NULL DEFAULT 100
);

-- Marks Table
CREATE TABLE marks (
    mark_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    subject_id INT NOT NULL,
    marks_obtained DECIMAL(5,2) NOT NULL,

    UNIQUE KEY uq_student_subject
    (student_id, subject_id),

    FOREIGN KEY (student_id)
    REFERENCES students(student_id)
    ON DELETE CASCADE,

    FOREIGN KEY (subject_id)
    REFERENCES subjects(subject_id)
    ON DELETE CASCADE
);

-- Default Admin
INSERT INTO admin(username, password)
VALUES ('admin', 'admin123');

-- Sample Subjects
INSERT INTO subjects
(subject_code, subject_name, max_marks)
VALUES
('JAVA101', 'Java Programming', 100),
('DBMS101', 'Database Management Systems', 100),
('WEB101', 'Web Technology', 100);