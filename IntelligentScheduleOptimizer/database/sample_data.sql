-- WARNING: this script first EMPTIES all three tables.
-- Dates are relative to the day you run it, so the data never gets old.
USE intelligent_schedule_optimizer;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE schedule_history;
TRUNCATE TABLE schedule_entries;
TRUNCATE TABLE tasks;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO tasks (task_id, task_name, description, estimated_duration, deadline, priority, task_status) VALUES
(1, 'Java Revision', 'Revise OOP, collections and threads', 60, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '17:00:00'), 'HIGH', 'PENDING'),
(2, 'DBMS Assignment', 'Normalization questions 1, 2 and 3', 90, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '18:00:00'), 'HIGH', 'PENDING'),
(3, 'Project Work', 'Build the console menu', 60, TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '18:00:00'), 'MEDIUM', 'PENDING'),
(4, 'Interview Prep', 'Practise "Tell me about yourself"', 60, TIMESTAMP(CURDATE() + INTERVAL 5 DAY, '20:00:00'), 'LOW', 'PENDING'),
(5, 'Reply to Emails', 'College and club emails', 15, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '12:00:00'), 'LOW', 'PENDING'),
(6, 'Lab Record', 'Write the Java lab record', 45, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '12:00:00'), 'HIGH', 'PENDING'),
(7, 'Maths Practice', 'Probability problems', 75, TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '16:00:00'), 'MEDIUM', 'PENDING'),
(8, 'Full Mock Exam', 'Long task that will not fit in a normal day', 600, TIMESTAMP(CURDATE() + INTERVAL 6 DAY, '18:00:00'), 'LOW', 'PENDING'),
(9, 'Submit Fee Receipt', 'Upload on the college portal', 30, TIMESTAMP(CURDATE() + INTERVAL 0 DAY, '23:59:00'), 'MEDIUM', 'PENDING'),
(10, 'Read OS Chapter', 'Process scheduling chapter', 50, TIMESTAMP(CURDATE() + INTERVAL 7 DAY, '21:00:00'), 'LOW', 'DELAYED'),
(11, 'Library Books', 'Return two books', 20, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '15:00:00'), 'MEDIUM', 'COMPLETED'),
(12, 'Seminar Slides', 'Prepare 8 slides', 120, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '17:00:00'), 'HIGH', 'COMPLETED');

-- A deliberately overlapping schedule 10 days from today, to demonstrate option 7.
INSERT INTO schedule_entries (task_id, scheduled_date, start_time, end_time, scheduling_status) VALUES
(1, CURDATE() + INTERVAL 10 DAY, '09:00:00', '10:30:00', 'SCHEDULED'),
(3, CURDATE() + INTERVAL 10 DAY, '10:00:00', '11:00:00', 'SCHEDULED'),
(5, CURDATE() + INTERVAL 10 DAY, '11:00:00', '11:15:00', 'SCHEDULED');
