CREATE DATABASE habit_tracker_db;

USE habit_tracker_db;

CREATE TABLE habits (
    habit_id INT AUTO_INCREMENT PRIMARY KEY,
    habit_name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE habit_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    habit_id INT NOT NULL,
    habit_date DATE NOT NULL,
    status ENUM('Completed', 'Pending') DEFAULT 'Pending',
    FOREIGN KEY (habit_id) REFERENCES habits(habit_id)
        ON DELETE CASCADE,
    UNIQUE (habit_id, habit_date)
);

-- Sample habits
INSERT INTO habits (habit_name, description)
VALUES
('Morning Exercise', 'Exercise for 30 minutes'),
('Reading', 'Read books for 20 minutes'),
('Programming Practice', 'Practice Python daily');

-- Sample completion records
INSERT INTO habit_logs (habit_id, habit_date, status)
VALUES
(1, CURDATE(), 'Completed'),
(2, CURDATE(), 'Pending');

SELECT * FROM habits;
SELECT * FROM habit_logs;