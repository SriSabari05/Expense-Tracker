CREATE DATABASE IF NOT EXISTS `expense_tracker`;
USE `expense_tracker`;

-- Users table
CREATE TABLE IF NOT EXISTS `users` (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    monthly_budget DECIMAL(10,2) DEFAULT 0
);

-- Categories table
CREATE TABLE IF NOT EXISTS `categories` (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL
);

-- Expenses table
CREATE TABLE IF NOT EXISTS `expenses` (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    category_id INT,
    amount DECIMAL(10,2),
    expense_date DATE,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- Sample categories
INSERT INTO `categories` (name) VALUES ('Food'), ('Transport'), ('Entertainment'), ('Bills'), ('Other');
