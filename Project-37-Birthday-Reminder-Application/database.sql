CREATE DATABASE notes_db;

USE notes_db;

CREATE TABLE notes (
    note_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    category VARCHAR(100),
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
);

-- Sample records
INSERT INTO notes (title, category, content)
VALUES
('Java Programming', 'Education',
 'Learn Java classes, objects and inheritance.'),

('Python Programming', 'Education',
 'Practice Python functions and loops.'),

('Project Ideas', 'Personal',
 'Develop student management mini projects.');

SELECT * FROM notes;