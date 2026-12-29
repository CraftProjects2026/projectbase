CREATE DATABASE college_notice_db;

USE college_notice_db;

CREATE TABLE admin (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL
);

CREATE TABLE categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL
);

CREATE TABLE notices (
    notice_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    category_id INT,
    published_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expiry_date DATE,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    FOREIGN KEY (category_id)
        REFERENCES categories(category_id)
);

INSERT INTO admin(username, password)
VALUES ('admin', 'admin123');

INSERT INTO categories(category_name)
VALUES
('Examination'),
('Events'),
('Holidays'),
('General'),
('Placement'),
('Circular');

INSERT INTO notices
(title, description, category_id, expiry_date)
VALUES
(
    'Internal Examination Notice',
    'Internal examinations will begin next Monday. Students are requested to prepare accordingly.',
    1,
    '2027-01-31'
),
(
    'Annual Day Celebration',
    'The college annual day celebration will be conducted in the college auditorium.',
    2,
    '2027-02-15'
);