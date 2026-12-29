CREATE DATABASE online_quiz_db;

USE online_quiz_db;

-- Questions Table
CREATE TABLE questions (
    question_id INT PRIMARY KEY AUTO_INCREMENT,
    question_text VARCHAR(500) NOT NULL,
    option_a VARCHAR(255) NOT NULL,
    option_b VARCHAR(255) NOT NULL,
    option_c VARCHAR(255) NOT NULL,
    option_d VARCHAR(255) NOT NULL,
    correct_option CHAR(1) NOT NULL,
    marks INT DEFAULT 1,
    CHECK (correct_option IN ('A', 'B', 'C', 'D'))
);

-- Quiz Attempts Table
CREATE TABLE quiz_attempts (
    attempt_id INT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    total_questions INT NOT NULL,
    correct_answers INT NOT NULL,
    wrong_answers INT NOT NULL,
    total_marks INT NOT NULL,
    obtained_marks INT NOT NULL,
    attempted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Student Answers Table
CREATE TABLE student_answers (
    answer_id INT PRIMARY KEY AUTO_INCREMENT,
    attempt_id INT NOT NULL,
    question_id INT NOT NULL,
    selected_option CHAR(1),
    correct_option CHAR(1) NOT NULL,
    is_correct BOOLEAN NOT NULL,

    FOREIGN KEY (attempt_id)
        REFERENCES quiz_attempts(attempt_id),

    FOREIGN KEY (question_id)
        REFERENCES questions(question_id),

    CHECK (
        selected_option IS NULL
        OR selected_option IN ('A', 'B', 'C', 'D')
    )
);

-- Sample Questions
INSERT INTO questions
(question_text, option_a, option_b, option_c, option_d,
 correct_option, marks)
VALUES

('Which language is used for Android development?',
 'Java', 'HTML', 'CSS', 'SQL', 'A', 1),

('Which keyword is used to create a class in Java?',
 'create', 'class', 'object', 'define', 'B', 1),

('Which method is the entry point of a Java application?',
 'start()', 'run()', 'main()', 'execute()', 'C', 1),

('Which database language is used to retrieve data?',
 'HTML', 'CSS', 'SQL', 'JavaScript', 'C', 1),

('Which HTML tag is used to create a hyperlink?',
 '<link>', '<a>', '<href>', '<url>', 'B', 1),

('Which CSS property changes text color?',
 'font-style', 'background', 'color', 'text-size', 'C', 1),

('Which keyword is used to inherit a class in Java?',
 'implements', 'extends', 'inherits', 'super', 'B', 1),

('Which JavaScript keyword declares a block-scoped variable?',
 'var', 'let', 'static', 'class', 'B', 1),

('Which JDBC interface is used to execute parameterized SQL queries?',
 'Statement', 'ResultSet', 'PreparedStatement', 'Driver', 'C', 1),

('Which SQL command is used to remove a table?',
 'DELETE', 'REMOVE', 'DROP', 'CLEAR', 'C', 1);