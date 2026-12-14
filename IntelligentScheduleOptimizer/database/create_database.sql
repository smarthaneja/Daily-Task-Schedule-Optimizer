-- Run this whole script once in MySQL Workbench (needs MySQL 8.0.16+ for CHECK).
CREATE DATABASE IF NOT EXISTS intelligent_schedule_optimizer;
USE intelligent_schedule_optimizer;

CREATE TABLE IF NOT EXISTS tasks (
    task_id            INT AUTO_INCREMENT PRIMARY KEY,
    task_name          VARCHAR(100) NOT NULL,
    description        VARCHAR(255),
    estimated_duration INT          NOT NULL,
    deadline           DATETIME     NOT NULL,
    priority           VARCHAR(10)  NOT NULL,
    task_status        VARCHAR(10)  NOT NULL DEFAULT 'PENDING',
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_name     CHECK (TRIM(task_name) <> ''),
    CONSTRAINT chk_duration CHECK (estimated_duration > 0),
    CONSTRAINT chk_priority CHECK (priority IN ('HIGH', 'MEDIUM', 'LOW')),
    CONSTRAINT chk_status   CHECK (task_status IN ('PENDING', 'DELAYED', 'COMPLETED')),
    INDEX idx_status_deadline (task_status, deadline)
);

-- task_id is NULL only for a break.
CREATE TABLE IF NOT EXISTS schedule_entries (
    schedule_id       INT AUTO_INCREMENT PRIMARY KEY,
    task_id           INT NULL,
    scheduled_date    DATE        NOT NULL,
    start_time        TIME        NOT NULL,
    end_time          TIME        NOT NULL,
    scheduling_status VARCHAR(10) NOT NULL,
    CONSTRAINT fk_entry_task FOREIGN KEY (task_id)
        REFERENCES tasks (task_id) ON DELETE CASCADE,
    CONSTRAINT chk_times CHECK (end_time > start_time),
    INDEX idx_date (scheduled_date)
);

CREATE TABLE IF NOT EXISTS schedule_history (
    history_id          INT AUTO_INCREMENT PRIMARY KEY,
    task_id             INT          NOT NULL,
    previous_start_time DATETIME     NOT NULL,
    new_start_time      DATETIME     NULL,
    change_reason       VARCHAR(255) NOT NULL,
    changed_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_task FOREIGN KEY (task_id)
        REFERENCES tasks (task_id) ON DELETE CASCADE
);
