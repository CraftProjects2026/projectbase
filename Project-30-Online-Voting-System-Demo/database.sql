CREATE DATABASE voting_db;

USE voting_db;

-- Candidates table
CREATE TABLE candidates (
    candidate_id INT PRIMARY KEY AUTO_INCREMENT,
    candidate_name VARCHAR(100) NOT NULL,
    party_name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    status ENUM('Active', 'Inactive') DEFAULT 'Active'
);

-- Votes table
CREATE TABLE votes (
    vote_id INT PRIMARY KEY AUTO_INCREMENT,
    voter_name VARCHAR(100) NOT NULL,
    voter_id VARCHAR(50) NOT NULL UNIQUE,
    candidate_id INT NOT NULL,
    voted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (candidate_id)
    REFERENCES candidates(candidate_id)
);

-- Insert sample candidates
INSERT INTO candidates
(candidate_name, party_name, description)
VALUES
('Rahul Kumar', 'Team Alpha', 'Development and Innovation'),
('Priya Sharma', 'Team Beta', 'Education and Student Welfare'),
('Amit Kumar', 'Team Gamma', 'Sports and Cultural Activities');

-- View candidates
SELECT * FROM candidates;

-- View votes
SELECT * FROM votes;