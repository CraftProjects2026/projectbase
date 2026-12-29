CREATE DATABASE student_feedback_db;

USE student_feedback_db;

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
    course VARCHAR(50) NOT NULL,
    semester INT NOT NULL,
    email VARCHAR(100)
);

-- Subject Table
CREATE TABLE subjects (
    subject_id INT AUTO_INCREMENT PRIMARY KEY,
    subject_code VARCHAR(20) UNIQUE NOT NULL,
    subject_name VARCHAR(100) NOT NULL
);

-- Feedback Table
CREATE TABLE feedback (
    feedback_id INT AUTO_INCREMENT PRIMARY KEY,

    student_id INT NOT NULL,
    subject_id INT NOT NULL,

    rating INT NOT NULL,
    comments VARCHAR(1000),

    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uq_student_subject
    (student_id, subject_id),

    FOREIGN KEY (student_id)
    REFERENCES students(student_id)
    ON DELETE CASCADE,

    FOREIGN KEY (subject_id)
    REFERENCES subjects(subject_id)
    ON DELETE CASCADE,

    CHECK (rating BETWEEN 1 AND 5)
);

-- Admin Login
INSERT INTO admin(username, password)
VALUES ('admin', 'admin123');

-- Sample Subjects
INSERT INTO subjects(subject_code, subject_name)
VALUES
('JAVA101', 'Java Programming'),
('DBMS101', 'Database Management Systems'),
('WEB101', 'Web Technology');

-- Sample Student
INSERT INTO students
(register_number, student_name, course, semester, email)
VALUES
('BCA001', 'Demo Student', 'BCA', 5, 'demo@example.com');