CREATE DATABASE digital_diary;

USE digital_diary;

CREATE TABLE diary_entries (
    entry_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    entry_date DATE NOT NULL,
    mood VARCHAR(50),
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO diary_entries
(title, entry_date, mood, content)
VALUES
('My First Day', '2026-12-01', 'Happy',
 'Today I started writing my digital diary.'),

('College Activities', '2026-12-02', 'Excited',
 'Today I conducted Python practical sessions.'),

('Project Work', '2026-12-03', 'Focused',
 'Worked on my mini project development.');

SELECT * FROM diary_entries;