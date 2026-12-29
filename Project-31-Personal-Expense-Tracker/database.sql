CREATE DATABASE expense_tracker;

USE expense_tracker;

CREATE TABLE transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    type ENUM('Income','Expense') NOT NULL,
    category VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    transaction_date DATE NOT NULL
);

-- Sample records
INSERT INTO transactions
(title, amount, type, category, description, transaction_date)
VALUES
('Monthly Salary', 30000, 'Income', 'Salary',
 'December salary', '2026-12-01'),

('House Rent', 5000, 'Expense', 'Rent',
 'Monthly house rent', '2026-12-02'),

('Grocery Shopping', 2000, 'Expense', 'Food',
 'Monthly groceries', '2026-12-03'),

('Freelance Work', 5000, 'Income', 'Freelancing',
 'Website development', '2026-12-05');

SELECT * FROM transactions;