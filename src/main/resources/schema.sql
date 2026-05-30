-- Ritual Todo Database Schema
-- Run this manually or let Hibernate auto-create via ddl-auto=update

CREATE DATABASE IF NOT EXISTS ritual_todo;
USE ritual_todo;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    category   ENUM('STUDENT','RELIGIOUS','WORKING','OLD_AGE') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tasks table
CREATE TABLE IF NOT EXISTS tasks (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT NOT NULL,
    title      VARCHAR(255) NOT NULL,
    completed  BOOLEAN DEFAULT FALSE,
    section    ENUM('MORNING','AFTERNOON','EVENING','NIGHT') NOT NULL,
    priority   ENUM('LOW','MEDIUM','HIGH') DEFAULT 'MEDIUM',
    date       DATE NOT NULL,
    is_default BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Composite index for fast section queries
CREATE INDEX IF NOT EXISTS idx_tasks_user_date_section ON tasks(user_id, date, section);
