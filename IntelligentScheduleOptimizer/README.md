# Intelligent Daily Schedule Optimizer

A Java and MySQL application that helps students organize daily tasks
based on priority, deadlines, estimated duration, and available working
hours. It generates a timetable, detects scheduling conflicts, and can
reschedule unfinished tasks when delays occur.

## Project Team

-   Smarth Aneja
-   Bhuvin Grover
-   Manik Sharma
-   Atul

## Problem Statement

Students often manage assignments, exams, and personal tasks manually.
This can lead to missed deadlines, overlapping tasks, and difficulty
deciding what to do next. When one task is delayed, the rest of the
timetable can also become disrupted.

The Intelligent Daily Schedule Optimizer aims to make this process
easier by generating and adjusting a daily schedule automatically.

## Objectives

-   Store tasks permanently.
-   Organize tasks according to priority.
-   Consider task deadlines and estimated duration.
-   Generate an optimized daily schedule.
-   Identify scheduling conflicts.
-   Recalculate the schedule when tasks are delayed.
-   Maintain a history of schedule changes.
-   Export CSV files and text reports.

## Technology Stack

  Technology          Purpose
  ------------------- --------------------------------
  Core Java           Main application logic
  JDBC                Connects Java to MySQL
  MySQL               Permanent data storage
  MySQL Workbench     Database management
  MySQL Connector/J   JDBC driver
  File Handling       CSV and text report generation

## Main Features

### Task Management

-   Add, view, update, and delete tasks.
-   Search for tasks.
-   Mark tasks as completed.
-   View pending and completed tasks.

### Schedule Management

-   Generate an optimized daily timetable.
-   Assign tasks to available time slots.
-   Detect overlapping tasks.
-   Report task delays.
-   Recalculate the schedule after delays.

### Records and Reports

-   View schedule history.
-   Export CSV files.
-   Generate daily reports.

The application provides 19 menu options covering task management,
scheduling, and records.

## Scheduling Algorithm

The application uses a greedy scheduling approach with Java's
`PriorityQueue`.

Tasks are selected in this order:

1.  Higher-priority tasks come first (`HIGH`, then `MEDIUM`, then
    `LOW`).
2.  If priorities are equal, the task with the earlier deadline comes
    first.
3.  If deadlines are also equal, the shorter task comes first.

Each selected task is assigned the earliest available time slot. Tasks
that cannot fit into the available working hours are marked as not
scheduled.

## Delay Management

When a user reports a delay:

1.  The application checks the delay duration.
2.  The delayed task's duration is updated.
3.  Earlier schedule slots are preserved.
4.  Later unfinished tasks are rescheduled.
5.  The changes are saved in schedule history.

## Conflict Detection and Schedule History

**Conflict detection** - Checks whether two tasks overlap. - Prevents
overlapping schedule entries. - Allows back-to-back tasks. - Rejects
invalid manual scheduling.

**Schedule history** - Stores previous and new start times. - Records
the reason for each change. - Makes it possible to review how the
timetable changed.

## System Architecture

The project follows a layered architecture:

1.  **User** -- Enters tasks and selects menu options.
2.  **UI Layer** -- `TaskMenu` and `ScheduleMenu`.
3.  **Service Layer** -- Handles validation, scheduling, and delays.
4.  **Database Layer** -- `TaskDAO` and `DatabaseConnection`.
5.  **MySQL** -- Stores tasks, schedule entries, and schedule history.

## Database Design

Database name: `intelligent_schedule_optimizer`

The database contains three main tables:

### 1. Tasks

Stores task information: - Task ID - Task name - Description - Estimated
duration - Deadline - Priority - Status

### 2. Schedule Entries

Stores timetable information: - Schedule ID - Task ID - Scheduled date -
Start time - End time - Scheduling status

### 3. Schedule History

Stores schedule changes: - History ID - Task ID - Previous start time -
New start time - Reason for change

## Java Concepts Used

  Java concept                 Application in the project
  ---------------------------- ---------------------------------------
  Classes and Objects          `Task` and `ScheduleEntry`
  Encapsulation                Private data fields
  Inheritance and Interfaces   `SchedulingStrategy` implementation
  Collections                  `ArrayList`, `HashMap`, and `TreeSet`
  PriorityQueue                Task scheduling
  Exception Handling           Invalid input and errors
  Multithreading               Background schedule monitoring
  JDBC                         Database connectivity
  File Handling                CSV and text reports
  Streams and Lambdas          Collection processing

## Example Schedule

For working hours from **9:00 AM to 12:00 PM**, the generated schedule
may look like this:

  Time              Task              Priority   Duration
  ----------------- ----------------- ---------- ----------
  9:00--10:00 AM    Java Assignment   HIGH       60 min
  10:00--10:45 AM   DBMS Revision     MEDIUM     45 min
  10:45--11:00 AM   Email Reply       LOW        15 min

## Getting Started

### Prerequisites

Install and configure the following before running the application:

-   Java Development Kit (JDK)
-   MySQL Server
-   MySQL Workbench (recommended for database management)
-   MySQL Connector/J

### Setup

1.  Clone or download this project repository.
2.  Create the MySQL database named `intelligent_schedule_optimizer`.
3.  Create the `Tasks`, `Schedule Entries`, and `Schedule History`
    tables using the project's database SQL script, if provided.
4.  Add MySQL Connector/J to the Java project's classpath.
5.  Configure the database connection details in the project's
    `DatabaseConnection` class.
6.  Run the application's main Java class.

> **Note:** The presentation describes the database structure and
> technology stack, but does not specify the repository's exact file
> layout, SQL script filename, main class name, or database connection
> settings. Use the actual project files for those details.

## Limitations

-   Console-based interface only.
-   Designed for one user.
-   Supports one break per day.
-   Does not schedule across midnight.
-   Priority is considered before deadline urgency.

## Future Scope

-   Add a graphical user interface.
-   Support multiple users.
-   Improve deadline urgency handling.
-   Support multiple breaks.
-   Introduce smarter scheduling.

## Conclusion

The Intelligent Daily Schedule Optimizer demonstrates automated daily
task planning using Core Java and MySQL. It combines priority-based
scheduling, delay management, conflict detection, and schedule history
to help students manage their time more systematically.
