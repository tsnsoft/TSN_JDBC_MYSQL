-- Скрипт создания учебной базы данных и таблицы my_books в MySQL (Тема 4 – JDBC)
CREATE DATABASE IF NOT EXISTS tsn_demo
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE tsn_demo;

-- Таблица книг с автоинкрементом первичного ключа id
CREATE TABLE IF NOT EXISTS my_books (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    author VARCHAR(150) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Начальные тестовые записи
INSERT INTO my_books (name, author) VALUES
    ('Effective Java', 'Joshua Bloch'),
    ('Java Concurrency in Practice', 'Brian Goetz'),
    ('Современное визуальное программирование', 'Талипов С.Н.');
