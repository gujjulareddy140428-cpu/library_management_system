-- Library desk
-- Import from phpMyAdmin: choose this file on the Import tab.
-- It builds the database library_db on the MySQL server XAMPP is already running.
-- Librarian login: admin / admin123
-- Passwords are plain text so you can read them in phpMyAdmin. Fine for this local project.

CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

DROP TABLE IF EXISTS issues;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS members;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    full_name VARCHAR(100) NOT NULL
);

CREATE TABLE books (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(150) NOT NULL,
    isbn VARCHAR(30) DEFAULT NULL,
    category VARCHAR(80) DEFAULT NULL,
    publisher VARCHAR(120) DEFAULT NULL,
    total_copies INT NOT NULL DEFAULT 1,
    available_copies INT NOT NULL DEFAULT 1,
    added_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE members (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) DEFAULT NULL,
    phone VARCHAR(20) DEFAULT NULL,
    address VARCHAR(255) DEFAULT NULL,
    joined_on DATE NOT NULL
);

CREATE TABLE issues (
    id INT PRIMARY KEY AUTO_INCREMENT,
    book_id INT NOT NULL,
    member_id INT NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE DEFAULT NULL,
    fine INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'issued',
    CONSTRAINT fk_issue_book FOREIGN KEY (book_id) REFERENCES books(id),
    CONSTRAINT fk_issue_member FOREIGN KEY (member_id) REFERENCES members(id)
);

INSERT INTO users (username, password, full_name) VALUES
('admin', 'admin123', 'Library Admin');

INSERT INTO books (title, author, isbn, category, publisher, total_copies, available_copies) VALUES
('Wings of Fire', 'A.P.J. Abdul Kalam', '9788173711466', 'Autobiography', 'Universities Press', 4, 3),
('The Guide', 'R.K. Narayan', '9780143039648', 'Fiction', 'Penguin', 2, 2),
('Java: The Complete Reference', 'Herbert Schildt', '9781260463415', 'Textbook', 'McGraw Hill', 5, 4),
('Sapiens', 'Yuval Noah Harari', '9780062316097', 'History', 'Harper', 3, 3),
('The God of Small Things', 'Arundhati Roy', '9780812979657', 'Fiction', 'Random House', 2, 2),
('Data Structures Using C', 'Reema Thareja', '9780198099307', 'Textbook', 'Oxford', 6, 6),
('Atomic Habits', 'James Clear', '9780735211292', 'Self help', 'Random House', 3, 3),
('Midnight''s Children', 'Salman Rushdie', '9780812976533', 'Fiction', 'Random House', 2, 2);

INSERT INTO members (name, email, phone, address, joined_on) VALUES
('Ananya Iyer', 'ananya.iyer@example.com', '9876543210', 'Kothrud, Pune', DATE_SUB(CURDATE(), INTERVAL 80 DAY)),
('Rohan Deshmukh', 'rohan.deshmukh@example.com', '9123456780', 'Sitabuldi, Nagpur', DATE_SUB(CURDATE(), INTERVAL 40 DAY)),
('Sara Qureshi', 'sara.qureshi@example.com', '9988776655', 'College Road, Nashik', DATE_SUB(CURDATE(), INTERVAL 15 DAY)),
('Kabir Joshi', 'kabir.joshi@example.com', '9012345678', 'Andheri, Mumbai', CURDATE());

-- One open loan, one overdue loan, one already returned.
INSERT INTO issues (book_id, member_id, issue_date, due_date, status) VALUES
(1, 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'issued'),
(3, 2, DATE_SUB(CURDATE(), INTERVAL 21 DAY), DATE_SUB(CURDATE(), INTERVAL 7 DAY), 'issued');

INSERT INTO issues (book_id, member_id, issue_date, due_date, return_date, fine, status) VALUES
(5, 3, DATE_SUB(CURDATE(), INTERVAL 40 DAY), DATE_SUB(CURDATE(), INTERVAL 26 DAY), DATE_SUB(CURDATE(), INTERVAL 20 DAY), 0, 'returned');
