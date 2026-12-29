
CREATE DATABASE book_issue_db;

USE book_issue_db;



CREATE TABLE books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    book_name VARCHAR(150) NOT NULL,
    author VARCHAR(100) NOT NULL,
    category VARCHAR(100),
    total_copies INT NOT NULL,
    available_copies INT NOT NULL
);



CREATE TABLE book_issues (
    issue_id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    register_number VARCHAR(30) NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    actual_return_date DATE,
    status VARCHAR(20) DEFAULT 'ISSUED',

    FOREIGN KEY (book_id)
    REFERENCES books(book_id)
);



INSERT INTO books
(book_name, author, actual_return_date, category, total_copies, available_copies)
VALUES
('Java Programming', 'Herbert Schildt', '2026-12-25', 'Programming', 5, 5),
('Python Programming', 'Reema Thareja', '2026-12-15', 'Programming', 4, 4),
('Database Management System', 'Raghu Ramakrishnan', '2026-12-28', 'Database', 3, 3),
('Computer Networks', 'Andrew Tanenbaum', '2026-12-30', 'Networking', 4, 4),
('C Programming', 'E Balagurusamy', '2026-12-19', 'Programming', 5, 5);