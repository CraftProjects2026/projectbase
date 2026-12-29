CREATE DATABASE feedback_db;

USE feedback_db;

CREATE TABLE feedback (
    feedback_id INT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    register_number VARCHAR(30) NOT NULL,
    email VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    faculty_name VARCHAR(100),
    rating INT NOT NULL,
    comments TEXT,
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_rating CHECK (rating BETWEEN 1 AND 5)
);

INSERT INTO feedback
(student_name, register_number, email, category,
 faculty_name, rating, comments)
VALUES
('Rahul Kumar', 'BCA001', 'rahul@gmail.com',
 'Faculty', 'Mr. Kumar', 5, 'Excellent teaching.');

INSERT INTO feedback
(student_name, register_number, email, category,
 faculty_name, rating, comments)
VALUES
('Priya Sharma', 'BCA002', 'priya@gmail.com',
 'Course', 'N/A', 4, 'The course content is useful.');

SELECT * FROM feedback;