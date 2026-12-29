CREATE DATABASE college_announcement;

USE college_announcement;

CREATE TABLE admin (
    admin_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(100) NOT NULL
);

CREATE TABLE announcements (
    announcement_id INT PRIMARY KEY AUTO_INCREMENT,

    title VARCHAR(200) NOT NULL,

    description TEXT NOT NULL,

    category VARCHAR(50) NOT NULL,

    posted_by VARCHAR(100),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    expiry_date DATE,

    status VARCHAR(20) DEFAULT 'Active'
);