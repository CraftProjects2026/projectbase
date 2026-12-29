CREATE DATABASE examination_db;

USE examination_db;

-- Student Table
CREATE TABLE students (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    register_number VARCHAR(30) UNIQUE NOT NULL,
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Examination Questions Table
CREATE TABLE exam_questions (
    question_id INT PRIMARY KEY AUTO_INCREMENT,
    question_text VARCHAR(500) NOT NULL,
    option_a VARCHAR(255) NOT NULL,
    option_b VARCHAR(255) NOT NULL,
    option_c VARCHAR(255) NOT NULL,
    option_d VARCHAR(255) NOT NULL,
    correct_option CHAR(1) NOT NULL,
    marks INT NOT NULL DEFAULT 1,
    CHECK (correct_option IN ('A', 'B', 'C', 'D'))
);

-- Examination Attempts Table
CREATE TABLE exam_attempts (
    attempt_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    total_questions INT NOT NULL,
    attempted_questions INT NOT NULL,
    correct_answers INT NOT NULL,
    wrong_answers INT NOT NULL,
    total_marks INT NOT NULL,
    obtained_marks INT NOT NULL,
    exam_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (student_id)
    REFERENCES students(student_id)
);

-- Student Answers Table
CREATE TABLE exam_answers (
    answer_id INT PRIMARY KEY AUTO_INCREMENT,
    attempt_id INT NOT NULL,
    question_id INT NOT NULL,
    selected_option CHAR(1),
    correct_option CHAR(1) NOT NULL,
    is_correct BOOLEAN NOT NULL,

    FOREIGN KEY (attempt_id)
    REFERENCES exam_attempts(attempt_id),

    FOREIGN KEY (question_id)
    REFERENCES exam_questions(question_id),

    CHECK (
        selected_option IS NULL
        OR selected_option IN ('A', 'B', 'C', 'D')
    )
);

-- Sample Examination Questions

INSERT INTO exam_questions
(question_text, option_a, option_b, option_c, option_d,
correct_option, marks)
VALUES

('Which language is platform independent?',
 'C', 'Java', 'Assembly', 'Machine Language', 'B', 1),

('Which keyword is used to inherit a class in Java?',
 'implements', 'extends', 'inherits', 'super', 'B', 1),

('Which method is the starting point of Java execution?',
 'start()', 'run()', 'main()', 'execute()', 'C', 1),

('Which of the following is not a Java primitive data type?',
 'int', 'float', 'String', 'char', 'C', 1),

('Which SQL command retrieves records from a table?',
 'INSERT', 'UPDATE', 'SELECT', 'DELETE', 'C', 1),

('Which HTML tag is used to create a hyperlink?',
 '<link>', '<a>', '<href>', '<url>', 'B', 1),

('Which CSS property changes the background color?',
 'font-size', 'background-color', 'text-align', 'font-style', 'B', 1),

('Which Java collection allows duplicate elements?',
 'Set', 'List', 'Map', 'None', 'B', 1),

('Which JDBC interface is used for parameterized SQL queries?',
 'Statement', 'Connection', 'PreparedStatement', 'Driver', 'C', 1),

('Which keyword is used to create an object in Java?',
 'class', 'new', 'this', 'static', 'B', 1);