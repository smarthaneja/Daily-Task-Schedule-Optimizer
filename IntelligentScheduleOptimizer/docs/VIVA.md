# Viva preparation

## Short explanations
**Scheduling algorithm.** Greedy. Unfinished tasks go into a PriorityQueue (priority, deadline,
duration, ID). Poll one, give it the next free slot, skip the break, reject it if it passes day
end, mark it LATE if it passes its deadline. About O(n log n). Not mathematically optimal.

**Database relationships.** One task has many schedule_entries (one per day planned) and many
schedule_history rows. Both use task_id as a foreign key with ON DELETE CASCADE. A break is a
schedule entry with NULL task_id. Task details are stored only in `tasks`; other tables refer
to them by ID, so nothing is repeated.

**Multithreading.** A daemon monitor checks deadlines; an ExecutorService runs the scheduling
calculation; synchronized methods protect shared lists; a bounded queue shows
producer-consumer with wait/notifyAll.

**Collections.** ArrayList for results, PriorityQueue for choosing, HashMap for lookup by ID,
HashSet for uniqueness, TreeSet/TreeMap for sorted data, Deque for recent actions.

**JDBC.** DriverManager gives a Connection; PreparedStatement sends parameterised SQL;
ResultSet rows are mapped to objects; try-with-resources closes everything.

**Exceptions.** Lower layers throw; `Main.handleChoice` catches and prints a message.

## 30 questions
1. **What does the project do?** Plans a day's tasks using priority, deadline and duration, and re-plans on delays.
2. **Why is it called greedy?** It takes the best next task and never goes back on that choice.
3. **Is the schedule optimal?** No. It is a practical rule-based schedule.
4. **Give a case where it does badly.** A High task due next week goes before a Medium task due today.
5. **Why a PriorityQueue?** `poll()` always returns the most important remaining task.
6. **Is iterating a PriorityQueue sorted?** No. Only `poll()` gives priority order.
7. **Comparable or Comparator?** Comparable is the class's own order (deadline). Comparator is an outside order (scheduling rules).
8. **How do you detect overlap?** `start1 < end2 && start2 < end1`.
9. **Why do 9-10 and 10-11 not overlap?** 10:00 is not before 10:00.
10. **What happens on a delay?** The task ends later, later tasks are planned again, history is saved.
11. **Why increase the estimated duration?** The task really needs that much time if planned again.
12. **What is a transaction?** Several changes that all succeed or all fail.
13. **Where is it used?** `saveSchedule`: task update, schedule rows and history rows.
14. **Why PreparedStatement?** Values are sent separately from SQL, which prevents SQL injection.
15. **What is a DAO?** A class that holds database code only.
16. **Why try-with-resources?** It closes Connection, Statement and ResultSet automatically.
17. **Statement vs PreparedStatement here?** Statement only for fixed SQL with no input.
18. **Why a LEFT JOIN in getSchedule?** Breaks have no task; an inner join would drop them.
19. **Checked or unchecked custom exceptions?** Checked (extend Exception), so callers must handle them.
20. **throw vs throws?** `throw` raises an exception; `throws` declares that a method may pass one on.
21. **What is a race condition?** Two threads changing shared data at once and losing an update.
22. **Where could it happen here?** Two threads both find a slot free and both book it. `addEntry` is synchronized. In the normal menu only the main thread books; option 17 shows the two-thread case.
23. **Why `while` around `wait()`?** The condition must be checked again after waking.
24. **sleep vs wait?** `sleep` keeps the lock; `wait` releases it.
25. **Runnable vs Callable?** Callable returns a value and may throw a checked exception.
26. **What is a Future?** A handle for a result that will be ready later; `get()` waits.
27. **Why call shutdown()?** The executor's thread would otherwise keep the program running.
28. **What is a daemon thread?** One that does not stop the JVM from exiting.
29. **map vs filter?** filter chooses elements; map changes each element into something else.
30. **Why Optional in findNextDue?** There may be no unfinished task; it avoids returning null.
