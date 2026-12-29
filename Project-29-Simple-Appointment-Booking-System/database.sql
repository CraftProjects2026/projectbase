CREATE DATABASE appointment_db;

USE appointment_db;

CREATE TABLE appointments (
    appointment_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    purpose VARCHAR(255) NOT NULL,
    status ENUM('Booked', 'Cancelled')
        DEFAULT 'Booked',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY unique_appointment_slot
    (appointment_date, appointment_time)
);

-- Sample appointments

INSERT INTO appointments
(customer_name, email, phone, appointment_date,
 appointment_time, purpose)
VALUES
('Rahul Kumar', 'rahul@gmail.com', '9876543210',
 '2027-01-05', '10:00:00', 'General Consultation'),

('Priya Sharma', 'priya@gmail.com', '9876543211',
 '2027-01-05', '11:00:00', 'Project Discussion');

SELECT * FROM appointments;