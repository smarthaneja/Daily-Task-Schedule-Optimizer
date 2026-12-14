# Sample execution

Captured from a real run of this code. The database was the SQLite test stand-in described in TESTING.md, not MySQL. Dates and times will differ on your machine.

## Main menu

```text
==============================================================================
   INTELLIGENT DAILY SCHEDULE OPTIMIZER
==============================================================================
1. Add New Task
2. View All Tasks
3. Update Task
4. Delete Task
5. Search Task
6. Generate Optimized Daily Schedule
7. Detect Scheduling Conflicts
8. Report Task Delay
9. Recalculate Schedule
10. Mark Task as Completed
11. View Pending Tasks
12. View Completed Tasks
13. View Schedule History
14. Export Tasks to CSV
15. Export Schedule to CSV
16. Generate Daily Report
17. Multithreading Demonstration
18. Collection and Stream Analysis
19. Exit
==============================================================================
Select an option:
```

## Adding a task

```text
Select an option: 1

==============================================================================
   ADD NEW TASK
==============================================================================
Task name: Aptitude Practice
Description: Quantitative questions
Estimated duration (minutes): 40
Deadline date (dd-mm-yyyy): 14-12-2026
Deadline time (HH:mm): 17:00
Priority (HIGH/MEDIUM/LOW): MEDIUM
Status (PENDING/DELAYED/COMPLETED) [PENDING]: 
SUCCESS: Task added with ID 13.
```

## Viewing tasks

```text
Select an option: 2

==============================================================================
   ALL TASKS (earliest deadline first)
==============================================================================
ID   TASK NAME                MIN   DEADLINE            PRIORITY STATUS
------------------------------------------------------------------------------
9    Submit Fee Receipt       30    11-12-2026 11:59 PM MEDIUM   PENDING
6    Lab Record               45    12-12-2026 12:00 PM HIGH     PENDING
1    Java Revision            60    12-12-2026 05:00 PM HIGH     PENDING
2    DBMS Assignment          90    12-12-2026 06:00 PM HIGH     PENDING
5    Reply to Emails          15    13-12-2026 12:00 PM LOW      PENDING
11   Library Books            20    13-12-2026 03:00 PM MEDIUM   COMPLETED
12   Seminar Slides           120   13-12-2026 05:00 PM HIGH     COMPLETED
13   Aptitude Practice        40    14-12-2026 05:00 PM MEDIUM   PENDING
3    Project Work             60    14-12-2026 06:00 PM MEDIUM   PENDING
7    Maths Practice           75    15-12-2026 04:00 PM MEDIUM   PENDING
4    Interview Prep           60    16-12-2026 08:00 PM LOW      PENDING
8    Full Mock Exam           600   17-12-2026 06:00 PM LOW      PENDING
10   Read OS Chapter          50    18-12-2026 09:00 PM LOW      DELAYED
------------------------------------------------------------------------------
Total: 13
```

## Generating a schedule

```text
Select an option: 6

==============================================================================
   GENERATE OPTIMIZED DAILY SCHEDULE
==============================================================================
Schedule date (dd-mm-yyyy) [today]: 12-12-2026
Day starts at (HH:mm) [09:00]: 09:00
Day ends at (HH:mm) [18:00]: 18:00
Break starts at (HH:mm) [Enter = no break]: 13:00
Break length in minutes [30]: 45

==============================================================================
   YOUR DAILY OPTIMIZED SCHEDULE
==============================================================================
DATE: 12-12-2026

ID   START      END        TASK                           PRIORITY NOTE
------------------------------------------------------------------------------
6    09:00 AM   09:45 AM   Lab Record                     HIGH     
1    09:45 AM   10:45 AM   Java Revision                  HIGH     
2    10:45 AM   12:15 PM   DBMS Assignment                HIGH     
9    12:15 PM   12:45 PM   Submit Fee Receipt             MEDIUM   LATE
-    01:00 PM   01:45 PM   Break                          -        
13   01:45 PM   02:25 PM   Aptitude Practice              MEDIUM   
3    02:25 PM   03:25 PM   Project Work                   MEDIUM   
7    03:25 PM   04:40 PM   Maths Practice                 MEDIUM   
5    04:40 PM   04:55 PM   Reply to Emails                LOW      
4    04:55 PM   05:55 PM   Interview Prep                 LOW      
------------------------------------------------------------------------------
Total Scheduled Tasks : 9
Total Working Duration: 7 Hours 55 Minutes
Unscheduled Tasks     : 2

NOT SCHEDULED:
  - #8 Full Mock Exam (600 min) does not fit in the remaining working hours.
  - #10 Read OS Chapter (50 min) does not fit in the remaining working hours.

NOTICES AND WARNINGS:
  - #9 Submit Fee Receipt will MISS its deadline of 11-12-2026 11:59 PM.
==============================================================================
SUCCESS: Schedule saved.
```

## Detecting conflicts (sample overlapping schedule)

```text
Select an option: 7

==============================================================================
   SCHEDULING CONFLICTS
==============================================================================
1. Check a saved schedule  2. Add a task at a chosen time : 1
Schedule date (dd-mm-yyyy) [today]: 21-12-2026
ID   START      END        TASK                           PRIORITY NOTE
------------------------------------------------------------------------------
1    09:00 AM   10:30 AM   Java Revision                  HIGH     
3    10:00 AM   11:00 AM   Project Work                   MEDIUM   
5    11:00 AM   11:15 AM   Reply to Emails                LOW      
------------------------------------------------------------------------------
  - CONFLICT: Java Revision (09:00 AM - 10:30 AM) overlaps Project Work (10:00 AM - 11:00 AM)
```

## Rejecting a conflicting entry

```text
Select an option: 7

==============================================================================
   SCHEDULING CONFLICTS
==============================================================================
1. Check a saved schedule  2. Add a task at a chosen time : 2
Task ID: 2
Schedule date (dd-mm-yyyy) [today]: 21-12-2026
Start time (HH:mm): 09:30
SCHEDULING ERROR: Rejected: DBMS Assignment conflicts with Java Revision (09:00 AM - 10:30 AM)
```

## Reporting a delay

```text
Select an option: 8

==============================================================================
   REPORT TASK DELAY
==============================================================================
Schedule date (dd-mm-yyyy) [today]: 12-12-2026
ID   START      END        TASK                           PRIORITY NOTE
------------------------------------------------------------------------------
6    09:00 AM   09:45 AM   Lab Record                     HIGH     
1    09:45 AM   10:45 AM   Java Revision                  HIGH     
2    10:45 AM   12:15 PM   DBMS Assignment                HIGH     
9    12:15 PM   12:45 PM   Submit Fee Receipt             MEDIUM   LATE
-    01:00 PM   01:45 PM   Break                          -        
13   01:45 PM   02:25 PM   Aptitude Practice              MEDIUM   
3    02:25 PM   03:25 PM   Project Work                   MEDIUM   
7    03:25 PM   04:40 PM   Maths Practice                 MEDIUM   
5    04:40 PM   04:55 PM   Reply to Emails                LOW      
4    04:55 PM   05:55 PM   Interview Prep                 LOW      
------------------------------------------------------------------------------
Task ID that is delayed: 6
Delay in minutes: 30
Day ends at (HH:mm) [18:00]: 18:00

==============================================================================
   YOUR DAILY OPTIMIZED SCHEDULE
==============================================================================
DATE: 12-12-2026

ID   START      END        TASK                           PRIORITY NOTE
------------------------------------------------------------------------------
6    09:00 AM   10:15 AM   Lab Record                     HIGH     
1    10:15 AM   11:15 AM   Java Revision                  HIGH     
2    11:15 AM   12:45 PM   DBMS Assignment                HIGH     
-    01:00 PM   01:45 PM   Break                          -        
9    01:45 PM   02:15 PM   Submit Fee Receipt             MEDIUM   LATE
13   02:15 PM   02:55 PM   Aptitude Practice              MEDIUM   
3    02:55 PM   03:55 PM   Project Work                   MEDIUM   
7    03:55 PM   05:10 PM   Maths Practice                 MEDIUM   
5    05:10 PM   05:25 PM   Reply to Emails                LOW      
------------------------------------------------------------------------------
Total Scheduled Tasks : 8
Total Working Duration: 7 Hours 25 Minutes
Unscheduled Tasks     : 1

NOT SCHEDULED:
  - #4 Interview Prep (60 min) does not fit in the remaining working hours.

NOTICES AND WARNINGS:
  - CONFLICT: Lab Record (09:00 AM - 10:15 AM) overlaps Java Revision (09:45 AM - 10:45 AM)
  - SHIFTED: Java Revision 09:45 AM -> 10:15 AM
  - SHIFTED: DBMS Assignment 10:45 AM -> 11:15 AM
  - SHIFTED: Submit Fee Receipt 12:15 PM -> 01:45 PM
  - SHIFTED: Aptitude Practice 01:45 PM -> 02:15 PM
  - SHIFTED: Project Work 02:25 PM -> 02:55 PM
  - SHIFTED: Maths Practice 03:25 PM -> 03:55 PM
  - SHIFTED: Reply to Emails 04:40 PM -> 05:10 PM
  - #9 Submit Fee Receipt will MISS its deadline of 11-12-2026 11:59 PM.
==============================================================================
SUCCESS: Schedule and history updated.
```

## Marking a task completed

```text
Select an option: 10

==============================================================================
   MARK TASK AS COMPLETED
==============================================================================
Task ID: 1
SUCCESS: Task marked as completed.
```

## Recalculating the schedule

```text
Select an option: 9

==============================================================================
   RECALCULATE SCHEDULE
==============================================================================
Schedule date (dd-mm-yyyy) [today]: 12-12-2026
Re-plan from (HH:mm) [09:00]: 10:15
Day ends at (HH:mm) [18:00]: 18:00

==============================================================================
   YOUR DAILY OPTIMIZED SCHEDULE
==============================================================================
DATE: 12-12-2026

ID   START      END        TASK                           PRIORITY NOTE
------------------------------------------------------------------------------
6    09:00 AM   10:15 AM   Lab Record                     HIGH     
2    10:15 AM   11:45 AM   DBMS Assignment                HIGH     
9    11:45 AM   12:15 PM   Submit Fee Receipt             MEDIUM   LATE
13   12:15 PM   12:55 PM   Aptitude Practice              MEDIUM   
-    01:00 PM   01:45 PM   Break                          -        
3    01:45 PM   02:45 PM   Project Work                   MEDIUM   
7    02:45 PM   04:00 PM   Maths Practice                 MEDIUM   
5    04:00 PM   04:15 PM   Reply to Emails                LOW      
4    04:15 PM   05:15 PM   Interview Prep                 LOW      
------------------------------------------------------------------------------
Total Scheduled Tasks : 8
Total Working Duration: 7 Hours 25 Minutes
Unscheduled Tasks     : 2

NOT SCHEDULED:
  - #8 Full Mock Exam (600 min) does not fit in the remaining working hours.
  - #10 Read OS Chapter (50 min) does not fit in the remaining working hours.

NOTICES AND WARNINGS:
  - #9 Submit Fee Receipt will MISS its deadline of 11-12-2026 11:59 PM.
==============================================================================
SUCCESS: Schedule recalculated and saved.
```

## Viewing schedule history

```text
Select an option: 13

==============================================================================
   SCHEDULE HISTORY
==============================================================================
TASK OLD START           NEW START           REASON
------------------------------------------------------------------------------
6    12-12-2026 09:00 AM 12-12-2026 09:00 AM Task #6 delayed by 30 min
1    12-12-2026 09:45 AM 12-12-2026 10:15 AM Task #6 delayed by 30 min
2    12-12-2026 10:45 AM 12-12-2026 11:15 AM Task #6 delayed by 30 min
9    12-12-2026 12:15 PM 12-12-2026 01:45 PM Task #6 delayed by 30 min
13   12-12-2026 01:45 PM 12-12-2026 02:15 PM Task #6 delayed by 30 min
3    12-12-2026 02:25 PM 12-12-2026 02:55 PM Task #6 delayed by 30 min
7    12-12-2026 03:25 PM 12-12-2026 03:55 PM Task #6 delayed by 30 min
5    12-12-2026 04:40 PM 12-12-2026 05:10 PM Task #6 delayed by 30 min
4    12-12-2026 04:55 PM -                   Task #6 delayed by 30 min (removed from this day)
1    12-12-2026 10:15 AM -                   Schedule recalculated (removed from this day)
2    12-12-2026 11:15 AM 12-12-2026 10:15 AM Schedule recalculated
9    12-12-2026 01:45 PM 12-12-2026 11:45 AM Schedule recalculated
13   12-12-2026 02:15 PM 12-12-2026 12:15 PM Schedule recalculated
3    12-12-2026 02:55 PM 12-12-2026 01:45 PM Schedule recalculated
7    12-12-2026 03:55 PM 12-12-2026 02:45 PM Schedule recalculated
5    12-12-2026 05:10 PM 12-12-2026 04:00 PM Schedule recalculated
```

## Exporting the schedule

```text
Select an option: 15

==============================================================================
   EXPORT SCHEDULE TO CSV
==============================================================================
Schedule date (dd-mm-yyyy) [today]: 12-12-2026
SUCCESS: CSV export saved to exports/schedule_2026-12-12.csv
Read the file and display it? (y/n): y
Date | Start | End | TaskID | TaskName | Priority | Status
2026-12-12 | 09:00 | 10:15 | 6 | Lab Record | HIGH | SCHEDULED
2026-12-12 | 10:15 | 11:45 | 2 | DBMS Assignment | HIGH | SCHEDULED
2026-12-12 | 11:45 | 12:15 | 9 | Submit Fee Receipt | MEDIUM | LATE
2026-12-12 | 12:15 | 12:55 | 13 | Aptitude Practice | MEDIUM | SCHEDULED
2026-12-12 | 13:00 | 13:45 |  | Break |  | BREAK
2026-12-12 | 13:45 | 14:45 | 3 | Project Work | MEDIUM | SCHEDULED
2026-12-12 | 14:45 | 16:00 | 7 | Maths Practice | MEDIUM | SCHEDULED
2026-12-12 | 16:00 | 16:15 | 5 | Reply to Emails | LOW | SCHEDULED
2026-12-12 | 16:15 | 17:15 | 4 | Interview Prep | LOW | SCHEDULED
```

## Generating the daily report

```text
Select an option: 16

==============================================================================
   DAILY SUMMARY REPORT
==============================================================================
Schedule date (dd-mm-yyyy) [today]: 12-12-2026
SUCCESS: Daily text report saved to exports/report_2026-12-12.txt
Show the report now? (y/n): y
DAILY SUMMARY REPORT - 12-12-2026
==============================================================================
Total tasks : 13
Pending     : 8
Delayed     : 2
Completed   : 3

SCHEDULE
ID   START      END        TASK                           PRIORITY NOTE
------------------------------------------------------------------------------
6    09:00 AM   10:15 AM   Lab Record                     HIGH     
2    10:15 AM   11:45 AM   DBMS Assignment                HIGH     
9    11:45 AM   12:15 PM   Submit Fee Receipt             MEDIUM   LATE
13   12:15 PM   12:55 PM   Aptitude Practice              MEDIUM   
-    01:00 PM   01:45 PM   Break                          -        
3    01:45 PM   02:45 PM   Project Work                   MEDIUM   
7    02:45 PM   04:00 PM   Maths Practice                 MEDIUM   
5    04:00 PM   04:15 PM   Reply to Emails                LOW      
4    04:15 PM   05:15 PM   Interview Prep                 LOW      
------------------------------------------------------------------------------
```

## Exit

```text
Select an option: 19
Goodbye!
```
