# Syllabus concept mapping

| Java Concept | Implemented In | Actual Usage |
|---|---|---|
| Classes and objects | Task.java, all classes | Tasks and services are objects |
| Constructors, overloading | ScheduleEntry.java, Task.java | Full and short (break) constructors |
| `this` keyword | Task.java | `this.name = name` |
| static variables and methods | DisplayUtility, ConflictService, DatabaseConnection | Constants and helpers |
| Encapsulation | Task.java | Private fields with getters and setters |
| Inheritance | CSVHandler, ReportHandler extend FileExporter; TaskProducer extends Thread; exceptions | Shared file-writing code |
| Method overriding | CSVHandler.getDescription, Task.toString/equals | Child behaviour |
| Method overloading | TaskService.searchTask, ConflictService.isOverlapping | Same name, different parameters |
| Runtime polymorphism | ScheduleMenu.finishExport, ScheduleManager (strategy field) | Parent/interface type, child method runs |
| Abstraction | FileExporter (abstract class) | `getDescription` left to children |
| Interface | SchedulingStrategy | Scheduling behaviour |
| Multidimensional array | TaskService.countTable | Priority x status counts |
| String, StringBuilder | DisplayUtility.buildScheduleTable, CSVHandler.splitLine | Formatting and parsing |
| Wrapper classes, conversions | InputValidator.readInt, ScheduleEntry.taskId | `Integer.parseInt`; `Integer` can be null for a break |
| Exception hierarchy, custom | exceptions package | Two checked exceptions |
| try/catch/finally, throw, throws | Main, services | Handling and cleanup |
| Exception propagation | DAO -> service -> Main.handleChoice | One central place for messages |
| ArrayList | TaskDAO | Retrieved records |
| LinkedList / Queue | TaskQueue | Producer-consumer buffer |
| Deque | TaskService.recentActions | Last 5 actions, newest first |
| HashSet | ScheduleService.recalculate, TaskService.uniqueIds | IDs already kept / unique IDs |
| TreeSet | TaskService.uniqueDeadlineDates | Sorted unique dates |
| HashMap | TaskService.mapById (used by DelayService) | ID -> Task |
| TreeMap | TaskService.groupByDeadlineDate | Date -> task names |
| PriorityQueue | PriorityScheduler | Picks the next task |
| Iterator | TaskService.groupByDeadlineDate | Safe removal of completed tasks |
| ListIterator | TaskMenu.showBothDirections | Forward and backward |
| Enhanced for | Almost everywhere | Traversal |
| Comparable | Task, ScheduleEntry | Natural ordering |
| Comparator | PriorityScheduler.SCHEDULING_ORDER | Scheduling order |
| Collections utilities | sort, max, singletonList | TaskService, TaskMenu |
| Generics (generic method) | DisplayUtility.printList | Prints any list |
| Thread class, Runnable | TaskProducer, ScheduleMonitor | Two ways to create threads |
| start, run, sleep, join, interrupt | Main, ScheduleMonitor, ThreadDemo | Thread control |
| Thread lifecycle | ThreadDemo.showLifecycle | NEW to TERMINATED |
| Daemon and priority | Main (monitor), ThreadDemo | Background thread |
| Synchronization, race condition | ScheduleManager.addEntry, ThreadDemo | Safe booking and counting |
| wait / notifyAll, producer-consumer | TaskQueue | Coordination |
| ExecutorService, Callable, Future | ScheduleManager, ScheduleWorker | Background scheduling |
| Basic scheduling concepts | PriorityScheduler | Greedy priority scheduling |
| JDBC driver, DriverManager | DatabaseConnection | Opening connections |
| Statement | TaskDAO.getAllTasks, getScheduleHistory | Fixed SQL |
| PreparedStatement | TaskDAO | All SQL with values |
| ResultSet, object mapping | TaskDAO.mapTask, mapEntry | Rows to objects |
| Transactions | TaskDAO.saveSchedule | commit / rollback |
| DAO separation | TaskDAO | SQL kept apart from rules |
| try-with-resources | TaskDAO, file handlers | Auto close |
| Lambda | TaskService stream methods, TaskMenu (max) | Short conditions |
| Functional interfaces | Predicate/Comparator/Runnable/Callable | Targets of lambdas and classes |
| Method references | `Task::getName`, `Integer::sum` | TaskService |
| Stream filter, map, sorted, collect, reduce | TaskService | Analysis |
| groupingBy, counting | TaskService.countByPriority | Count per priority |
| Optional | TaskService.findNextDue | May be no task |
| LocalDate, LocalDateTime | Model and services | Dates and times |
| Text and CSV files | ReportHandler, CSVHandler | Report and export |
