CREATE DATABASE budget_planner_db;

USE budget_planner_db;

CREATE TABLE budgets (
    budget_id INT AUTO_INCREMENT PRIMARY KEY,
    budget_month INT NOT NULL,
    budget_year INT NOT NULL,
    budget_amount DECIMAL(12,2) NOT NULL,
    UNIQUE (budget_month, budget_year)
);

CREATE TABLE transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    transaction_type ENUM('Income','Expense') NOT NULL,
    category VARCHAR(100),
    transaction_date DATE NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sample budget
INSERT INTO budgets
(budget_month, budget_year, budget_amount)
VALUES
(12, 2026, 25000);

-- Sample transactions
INSERT INTO transactions
(title, amount, transaction_type, category,
 transaction_date, description)
VALUES
('Monthly Salary', 40000, 'Income', 'Salary',
 '2026-12-01', 'December salary'),

('House Rent', 8000, 'Expense', 'Rent',
 '2026-12-02', 'Monthly rent'),

('Grocery Shopping', 3000, 'Expense', 'Food',
 '2026-12-05', 'Monthly groceries'),

('Transportation', 1500, 'Expense', 'Travel',
 '2026-12-07', 'Travel expenses');

SELECT * FROM budgets;
SELECT * FROM transactions;