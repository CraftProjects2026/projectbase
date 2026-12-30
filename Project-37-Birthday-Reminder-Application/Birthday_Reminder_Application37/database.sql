CREATE DATABASE birthday_db;

USE birthday_db;

CREATE TABLE birthdays (
    birthday_id INT AUTO_INCREMENT PRIMARY KEY,
    person_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15),
    email VARCHAR(100),
    birth_date DATE NOT NULL,
    relation VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sample records
INSERT INTO birthdays
(person_name, phone, email, birth_date, relation)
VALUES
('Rahul Kumar', '9876543210', 'rahul@gmail.com', '1998-12-30', 'Friend'),
('Priya Sharma', '9876543211', 'priya@gmail.com', '2000-05-15', 'Friend'),
('Amit Kumar', '9876543212', 'amit@gmail.com', '1999-08-20', 'Colleague');

SELECT * FROM birthdays;