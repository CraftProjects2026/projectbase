CREATE DATABASE college_event_db;

USE college_event_db;

CREATE TABLE events (
    event_id INT AUTO_INCREMENT PRIMARY KEY,
    event_name VARCHAR(150) NOT NULL,
    event_date DATE NOT NULL,
    venue VARCHAR(150) NOT NULL,
    description TEXT
);

CREATE TABLE registrations (
    registration_id INT AUTO_INCREMENT PRIMARY KEY,
    event_id INT NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    register_number VARCHAR(30) NOT NULL,
    email VARCHAR(120) NOT NULL,
    phone VARCHAR(20),
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (event_id)
    REFERENCES events(event_id)
    ON DELETE CASCADE,

    UNIQUE (event_id, register_number)
);

INSERT INTO events
(event_name, event_date, venue, description)
VALUES
('Annual Day Celebration', '2027-01-20',
 'College Auditorium',
 'Cultural programmes and student performances.'),

('Technical Fest', '2027-02-10',
 'Computer Science Block',
 'Coding competitions and technical events.'),

('Sports Day', '2027-02-20',
 'College Ground',
 'Annual sports competitions.');