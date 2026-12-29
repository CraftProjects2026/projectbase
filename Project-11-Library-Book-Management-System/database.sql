CREATE DATABASE library_db;

USE library_db;

CREATE TABLE books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    author VARCHAR(100) NOT NULL,
    category VARCHAR(100),
    publisher VARCHAR(100),
    total_copies INT NOT NULL,
    available_copies INT NOT NULL
);

CREATE TABLE issue_records (
    issue_id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    register_number VARCHAR(30) NOT NULL,
    issue_date DATE NOT NULL,
    return_date DATE,
    status VARCHAR(20) DEFAULT 'ISSUED',

    FOREIGN KEY (book_id)
    REFERENCES books(book_id)
);

INSERT INTO books
(title, author, category, publisher, total_copies, available_copies)
VALUES
('Java Programming', 'Herbert Schildt', 'Programming', 'McGraw Hill', 5, 5),
('Python Programming', 'Reema Thareja', 'Programming', 'Oxford', 4, 4),
('Database Management Systems', 'Raghu Ramakrishnan', 'Database', 'McGraw Hill', 3, 3),
('Computer Networks', 'Andrew Tanenbaum', 'Networking', 'Pearson', 4, 4);