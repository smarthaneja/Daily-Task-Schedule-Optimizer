# Testing record

**How these were run:** the real application and DAO code on JDK 21, with a test-only JDBC
stand-in that executed the SQL on SQLite. Result "Pass" means pass in that setup. **MySQL and
Connector/J were not available, so repeat these on your machine** and fill the last column.

| # | Input | Expected output | Observed behaviour | Result | Your MySQL run |
|---|---|---|---|---|---|
|1|Option 1, valid values|Task added with ID|"Task added with ID 13"|Pass| |
|2|Empty task name|Rejected|"Task name cannot be empty."|Pass| |
|3|Duration -5|Rejected|"Duration must be more than 0 minutes."|Pass| |
|4|Date 31-02-2027, time 25:00|Asked again|Error shown, asked again|Pass| |
|5|Option 2|Table by deadline|Table in deadline order|Pass| |
|6|Rename task 3|Saved|New name shown in search|Pass| |
|7|Delete task 4, y|Deleted|"Task deleted."|Pass| |
|8|Search by ID and name|Task shown|Shown both ways|Pass| |
|9|Search ID 999|Not found|"No task found with ID 999"|Pass| |
|10|Option 6, 09:00-18:00|Schedule and summary|Shown and saved|Pass| |
|11|Mixed priorities|HIGH, MEDIUM, LOW|Correct order|Pass| |
|12|Same priority and deadline|Shorter first, then ID|Correct order|Pass| |
|13|Option 7 on demo date|Conflict message|Java/Project conflict shown|Pass| |
|14|9-10 and 10-11|No conflict|No conflict|Pass| |
|15|Delay first task 30 min|Following tasks shift|9:00-10:30, 10:30-11:30, 11:30-12:30|Pass| |
|16|Option 9 from 10:15|Rest re-planned|Completed task dropped, others moved up|Pass| |
|17|Task cannot meet deadline|Warning|Marked LATE with warning|Pass| |
|18|Option 10|COMPLETED|Status changed; second time rejected|Pass| |
|19|Options 14, 15 and read|CSV written and displayed|Commas and quotes preserved|Pass| |
|20|Option 16|Text report|Written and displayed|Pass| |
|21|Database unavailable (simulated)|Message, no crash|"DATABASE ERROR: ..." and menu continues|Pass| |
|22|Option 17, choices 1-3|Threads run and finish|Unsafe count 196388 vs safe 200000 in one run|Pass| |
|23|Option 17, choice 4|Only one booking|One booked, one rejected|Pass| |
|24|Force history insert to fail|Rollback|Schedule and duration unchanged|Pass|(needs a trigger)|

Notes: the unsafe counter in test 22 differs on every run and can occasionally reach 200000.
