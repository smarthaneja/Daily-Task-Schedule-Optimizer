package ui;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Optional;

import exceptions.InvalidTaskException;
import model.Priority;
import model.Task;
import model.TaskStatus;
import service.TaskService;
import utilities.DisplayUtility;
import utilities.InputValidator;

// Menu screens that deal with tasks (options 1-5, 10-12 and 18).
public class TaskMenu {

    private final TaskService taskService;
    private final InputValidator input;

    public TaskMenu(TaskService taskService, InputValidator input) {
        this.taskService = taskService;
        this.input = input;
    }

    public void addTask() throws InvalidTaskException, SQLException {
        DisplayUtility.printHeading("ADD NEW TASK");
        String name = input.readLine("Task name: ");
        String description = input.readLine("Description: ");
        int duration = input.readInt("Estimated duration (minutes): ");
        LocalDate date = input.readDate("Deadline date (dd-mm-yyyy): ", null);
        LocalTime time = input.readTime("Deadline time (HH:mm): ", null);
        Priority priority = input.readPriority("Priority (HIGH/MEDIUM/LOW): ", null);
        TaskStatus status = input.readStatus(
                "Status (PENDING/DELAYED/COMPLETED) [PENDING]: ", TaskStatus.PENDING);

        Task task = new Task(name, description, duration, LocalDateTime.of(date, time),
                priority, status);
        int id = taskService.addTask(task);
        System.out.println("SUCCESS: Task added with ID " + id + ".");
    }

    public void viewAllTasks() throws SQLException {
        DisplayUtility.printHeading("ALL TASKS (earliest deadline first)");
        DisplayUtility.printTasks(taskService.getAllTasks());
    }

    public void updateTask() throws InvalidTaskException, SQLException {
        DisplayUtility.printHeading("UPDATE TASK");
        Task task = taskService.searchTask(input.readInt("Task ID: "));
        System.out.println("Press Enter to keep the current value.");

        String name = input.readLine("Name [" + task.getName() + "]: ");
        if (!name.isEmpty()) {
            task.setName(name);
        }
        String description = input.readLine("Description [" + task.getDescription() + "]: ");
        if (!description.isEmpty()) {
            task.setDescription(description);
        }
        task.setEstimatedDuration(input.readInt("Duration ["
                + task.getEstimatedDuration() + "]: ", task.getEstimatedDuration()));

        LocalDateTime oldDeadline = task.getDeadline();
        TaskStatus oldStatus = task.getStatus();
        LocalDate date = input.readDate("Deadline date ["
                + DisplayUtility.formatDate(oldDeadline.toLocalDate()) + "]: ",
                oldDeadline.toLocalDate());
        LocalTime time = input.readTime("Deadline time [" + oldDeadline.toLocalTime() + "]: ",
                oldDeadline.toLocalTime());
        task.setDeadline(LocalDateTime.of(date, time));
        task.setPriority(input.readPriority("Priority [" + task.getPriority() + "]: ",
                task.getPriority()));
        task.setStatus(input.readStatus("Status [" + oldStatus + "]: ", oldStatus));

        // An old overdue deadline may stay, but a newly chosen one may not be in the past.
        boolean changed = !task.getDeadline().equals(oldDeadline)
                || oldStatus == TaskStatus.COMPLETED;
        taskService.updateTask(task, changed);
        System.out.println("SUCCESS: Task updated. Use option 9 to refresh your schedule.");
    }

    public void deleteTask() throws InvalidTaskException, SQLException {
        DisplayUtility.printHeading("DELETE TASK");
        Task task = taskService.searchTask(input.readInt("Task ID: "));
        if (input.confirm("Delete " + task + " and its schedule history?")) {
            taskService.deleteTask(task.getTaskId());
            System.out.println("SUCCESS: Task deleted.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    public void searchTask() throws InvalidTaskException, SQLException {
        DisplayUtility.printHeading("SEARCH TASK");
        int choice = input.readInt("1. By ID   2. By name : ");
        if (choice == 1) {
            Task task = taskService.searchTask(input.readInt("Task ID: "));
            DisplayUtility.printTasks(Collections.singletonList(task));
            System.out.println("Description: " + task.getDescription());
        } else if (choice == 2) {
            String name = input.readLine("Name or part of the name: ");
            DisplayUtility.printTasks(taskService.searchTask(name));
        } else {
            System.out.println("Error: choose 1 or 2.");
        }
    }

    public void completeTask() throws InvalidTaskException, SQLException {
        DisplayUtility.printHeading("MARK TASK AS COMPLETED");
        taskService.completeTask(input.readInt("Task ID: "));
        System.out.println("SUCCESS: Task marked as completed.");
    }

    public void viewPending() throws SQLException {
        DisplayUtility.printHeading("PENDING TASKS (including delayed ones)");
        DisplayUtility.printTasks(taskService.getPendingTasks());
    }

    public void viewCompleted() throws SQLException {
        DisplayUtility.printHeading("COMPLETED TASKS");
        DisplayUtility.printTasks(taskService.filterByStatus(taskService.getAllTasks(),
                TaskStatus.COMPLETED));
    }

    public void showAnalysis() throws SQLException {
        DisplayUtility.printHeading("COLLECTION AND STREAM ANALYSIS");
        List<Task> tasks = taskService.getAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("No tasks to analyse.");
            return;
        }
        System.out.println("High priority tasks:");
        DisplayUtility.printList(taskService.filterByPriority(tasks, Priority.HIGH));
        System.out.println("Names, sorted by deadline:");
        DisplayUtility.printList(taskService.getTaskNames(taskService.sortByDeadline(tasks)));

        System.out.println("Total minutes (stream + reduce): "
                + taskService.totalDurationWithStream(tasks));
        System.out.println("Total minutes (ordinary loop)  : "
                + taskService.totalDurationWithLoop(tasks));
        Map<Priority, Long> counts = taskService.countByPriority(tasks);
        System.out.println("Count by priority (groupingBy) : " + counts);
        System.out.println("Delayed tasks                  : " + taskService.countDelayed(tasks));
        Optional<Task> next = taskService.findNextDue(tasks);
        if (next.isPresent()) {
            System.out.println("Next unfinished task due       : " + next.get());
        } else {
            System.out.println("Next unfinished task due       : none");
        }

        System.out.println("\nPriority x Status table (2D array):");
        int[][] table = taskService.countTable(tasks);
        System.out.printf("%-8s %-8s %-8s %s%n", "", "PENDING", "DELAYED", "COMPLETED");
        for (int row = 0; row < table.length; row++) {
            System.out.printf("%-8s %-8d %-8d %d%n", Priority.values()[row],
                    table[row][0], table[row][1], table[row][2]);
        }

        System.out.println("\nUnique task IDs (HashSet size): "
                + taskService.uniqueIds(tasks).size());
        System.out.println("Unique deadline dates (TreeSet): "
                + taskService.uniqueDeadlineDates(tasks));
        System.out.println("Unfinished tasks by date (TreeMap):");
        for (Map.Entry<String, List<String>> entry
                : taskService.groupByDeadlineDate(tasks).entrySet()) {
            System.out.println("  " + entry.getKey() + " -> " + entry.getValue());
        }

        System.out.println("Longest task (Collections.max): " + Collections.max(tasks,
                (a, b) -> Integer.compare(a.getEstimatedDuration(), b.getEstimatedDuration())));
        showBothDirections(taskService.getTaskNames(tasks));

        System.out.println("Recent actions (Deque, newest first):");
        DisplayUtility.printList(taskService.getRecentActions());
    }

    // ListIterator can walk forward and then backward.
    private void showBothDirections(List<String> names) {
        List<String> firstThree = new ArrayList<>(names.subList(0, Math.min(3, names.size())));
        ListIterator<String> iterator = firstThree.listIterator();
        System.out.print("ListIterator forward : ");
        while (iterator.hasNext()) {
            System.out.print("[" + iterator.next() + "] ");
        }
        System.out.print("\nListIterator backward: ");
        while (iterator.hasPrevious()) {
            System.out.print("[" + iterator.previous() + "] ");
        }
        System.out.println();
    }
}
