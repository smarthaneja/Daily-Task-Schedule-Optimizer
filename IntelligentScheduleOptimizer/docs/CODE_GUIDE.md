# Code guide: purpose of every file and its important methods

## How the modules connect
Menu (`ui`) -> Service -> `TaskDAO` -> MySQL.
Generate: `ScheduleMenu` -> `ScheduleService` -> `ScheduleManager` -> (worker thread)
`PriorityScheduler` -> `ScheduleService.save` -> `TaskDAO.saveSchedule`.
Delay: `ScheduleMenu` -> `DelayService` -> `ConflictService` + `PriorityScheduler` -> save.

## Main.java
Creates the objects and passes them to each other through constructors, starts the monitor,
shows the menu. `handleChoice` is where all exceptions are finally caught. The `finally`
block stops the monitor and the executor so the program can end.

## model
| File | Purpose | Important methods |
|---|---|---|
| Priority.java | HIGH, MEDIUM, LOW | `getRank` (smaller is more important) |
| TaskStatus.java | PENDING, DELAYED, COMPLETED | |
| Task.java | One task, private fields | getters/setters, `compareTo` (deadline, ID), `equals`/`hashCode` by ID |
| ScheduleEntry.java | A time slot for a task or break | `isBreak` (no task ID), `compareTo` (start time) |
| ScheduleResult.java | Output of one scheduling run | `getScheduledTaskCount`, `getWorkingMinutes` |
| HistoryRecord.java | One history row | getters |

## database
**DatabaseConnection.java** - the only place with URL, user and password. `getConnection`.

**TaskDAO.java** - all SQL.
- `insertTask` (reads the generated ID), `getAllTasks`, `getTaskById` (null if missing),
  `searchTasksByName` (LIKE), `getPendingTasks`, `updateTask`, `updateTaskStatus`, `deleteTask`.
- `saveSchedule`: one transaction. `setAutoCommit(false)`, update the delayed task, delete the
  day's rows, insert new rows, insert history, `commit`; on error `rollback` and rethrow.
- `getSchedule` (LEFT JOIN so that breaks, with no task, are kept), `getScheduleHistory`.
- `mapTask`, `mapEntry`: turn a `ResultSet` row into an object.

## scheduler
**SchedulingStrategy.java** - interface with `createSchedule` and `getName`.

**PriorityScheduler.java** - `SCHEDULING_ORDER` comparator and the greedy `createSchedule`
(see README section 7).

**ScheduleManager.java**
- `generate`: submits a `ScheduleWorker` to the executor, `future.get()` waits for it.
- `addEntry`: synchronized "check for overlap, then add".
- `loadSchedule`, `getSchedule` (returns a copy), `shutdown`.

## service
**ConflictService.java** - `isOverlapping`: `start1 < end2 && start2 < end1`.
`findConflicts` compares every pair once.

**TaskService.java** - `addTask`, `updateTask`, `deleteTask`, `completeTask`, `searchTask`
(overloaded), `validate`; stream methods (`filterByPriority`, `countByPriority`,
`totalDurationWithStream`, ...); collection methods (`mapById`, `groupByDeadlineDate`,
`countTable`).

**ScheduleService.java**
- `generate`: check hours, read tasks, schedule, save.
- `recalculate`: keep slots that started before the given time, re-plan the others.
- `addManually`: user-chosen slot, rejected on conflict.
- `save`: compare old and new schedule, build history rows, call the DAO.
- `moveBreak`: push a break later if work now runs into it.

**DelayService.java** - `reportDelay`:
1. Find the task's slot and move its end later by the delay.
2. Keep earlier slots. Collect later tasks.
3. Detect the conflicts the longer task would cause.
4. Schedule the later tasks again from the new end time.
5. Add the delay to the task's duration, set it DELAYED, save with history in one transaction.

## concurrency
| File | Purpose |
|---|---|
| ScheduleWorker.java | `Callable`; `call` returns a ScheduleResult |
| ScheduleMonitor.java | Background `Runnable`; `run` checks deadlines every 30 s, `takeNewAlert` hands the message to the main thread |
| TaskQueue.java | Bounded queue; `put` and `take` use `wait` / `notifyAll` |
| TaskProducer.java | `extends Thread`, puts task names |
| ScheduleConsumer.java | `Runnable`, takes task names |
| ThreadDemo.java | race condition, producer-consumer, lifecycle, double booking |

## What runs where
- Main thread: menu, input, database work, saving.
- Executor worker thread: the scheduling calculation. Main waits for it, so it is not faster;
  it demonstrates `ExecutorService`, `Callable` and `Future`.
- Daemon monitor thread: deadline checks.
- Demo threads: only during option 17.

## Exceptions, utilities, files, menus
- `InvalidTaskException`, `SchedulingException`: checked exceptions with a clear message.
- `InputValidator`: each `read...` method repeats until the input is valid.
- `DisplayUtility`: tables; `buildScheduleTable` uses StringBuilder; generic `printList`.
- `FileExporter` (abstract parent): `createPath`, `writeLines`, abstract `getDescription`.
- `CSVHandler`: `exportTasks`, `exportSchedule`, `readCsv`, `escape`, `splitLine`.
- `ReportHandler`: `generateReport`, `readReport`.
- `TaskMenu`, `ScheduleMenu`: ask questions, call a service, print the result.
