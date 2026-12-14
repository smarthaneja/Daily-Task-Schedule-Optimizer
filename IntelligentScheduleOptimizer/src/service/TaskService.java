package service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import database.TaskDAO;
import exceptions.InvalidTaskException;
import model.Priority;
import model.Task;
import model.TaskStatus;

// Business rules for tasks. The menu talks to this class, this class talks to the DAO.
public class TaskService {

    private static final int MAX_RECENT = 5;

    private final TaskDAO taskDAO;
    private final Deque<String> recentActions = new LinkedList<>();   // newest first

    public TaskService(TaskDAO taskDAO) {
        this.taskDAO = taskDAO;
    }

    // ---------- CRUD ----------

    public int addTask(Task task) throws InvalidTaskException, SQLException {
        validate(task, true);
        int id = taskDAO.insertTask(task);
        remember("Added task #" + id);
        return id;
    }

    public void updateTask(Task task, boolean checkDeadline)
            throws InvalidTaskException, SQLException {
        validate(task, checkDeadline);
        if (!taskDAO.updateTask(task)) {
            throw new InvalidTaskException("No task found with ID " + task.getTaskId());
        }
        remember("Updated task #" + task.getTaskId());
    }

    public void deleteTask(int taskId) throws InvalidTaskException, SQLException {
        if (!taskDAO.deleteTask(taskId)) {
            throw new InvalidTaskException("No task found with ID " + taskId);
        }
        remember("Deleted task #" + taskId);
    }

    public void completeTask(int taskId) throws InvalidTaskException, SQLException {
        if (searchTask(taskId).isCompleted()) {
            throw new InvalidTaskException("Task " + taskId + " is already completed.");
        }
        taskDAO.updateTaskStatus(taskId, TaskStatus.COMPLETED);
        remember("Completed task #" + taskId);
    }

    // Method overloading: search by ID ...
    public Task searchTask(int taskId) throws InvalidTaskException, SQLException {
        Task task = taskDAO.getTaskById(taskId);
        if (task == null) {
            throw new InvalidTaskException("No task found with ID " + taskId);
        }
        return task;
    }

    // ... or by (part of the) name.
    public List<Task> searchTask(String name) throws SQLException {
        return taskDAO.searchTasksByName(name);
    }

    // All tasks in chronological (deadline) order.
    public List<Task> getAllTasks() throws SQLException {
        List<Task> tasks = taskDAO.getAllTasks();
        Collections.sort(tasks);        // uses Task.compareTo
        return tasks;
    }

    public List<Task> getPendingTasks() throws SQLException {
        return taskDAO.getPendingTasks();
    }

    public List<String> getRecentActions() {
        return new ArrayList<>(recentActions);
    }

    private void remember(String action) {
        recentActions.addFirst(action);
        if (recentActions.size() > MAX_RECENT) {
            recentActions.removeLast();
        }
    }

    // ---------- Validation ----------

    public void validate(Task task, boolean checkDeadline) throws InvalidTaskException {
        if (task.getName() == null || task.getName().trim().isEmpty()) {
            throw new InvalidTaskException("Task name cannot be empty.");
        }
        if (task.getName().length() > 100) {
            throw new InvalidTaskException("Task name can have at most 100 characters.");
        }
        if (task.getDescription() != null && task.getDescription().length() > 255) {
            throw new InvalidTaskException("Description can have at most 255 characters.");
        }
        if (task.getEstimatedDuration() <= 0) {
            throw new InvalidTaskException("Duration must be more than 0 minutes.");
        }
        if (task.getEstimatedDuration() > 1440) {
            throw new InvalidTaskException("Duration cannot be more than 1440 minutes.");
        }
        if (task.getDeadline() == null || task.getPriority() == null || task.getStatus() == null) {
            throw new InvalidTaskException("Deadline, priority and status are required.");
        }
        if (checkDeadline && !task.isCompleted()
                && task.getDeadline().isBefore(LocalDateTime.now())) {
            throw new InvalidTaskException("Deadline of an unfinished task cannot be in the past.");
        }
    }

    // ---------- Stream API analysis ----------

    public List<Task> filterByPriority(List<Task> tasks, Priority priority) {
        return tasks.stream()
                .filter(task -> task.getPriority() == priority)
                .collect(Collectors.toList());
    }

    public List<Task> filterByStatus(List<Task> tasks, TaskStatus status) {
        return tasks.stream()
                .filter(task -> task.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Task> sortByDeadline(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparing(Task::getDeadline))
                .collect(Collectors.toList());
    }

    public List<String> getTaskNames(List<Task> tasks) {
        return tasks.stream()
                .map(Task::getName)
                .collect(Collectors.toList());
    }

    public int totalDurationWithStream(List<Task> tasks) {
        return tasks.stream()
                .map(Task::getEstimatedDuration)
                .reduce(0, Integer::sum);
    }

    // The same calculation with an ordinary loop, for comparison.
    public int totalDurationWithLoop(List<Task> tasks) {
        int total = 0;
        for (Task task : tasks) {
            total += task.getEstimatedDuration();
        }
        return total;
    }

    public Map<Priority, Long> countByPriority(List<Task> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(Task::getPriority, Collectors.counting()));
    }

    public long countDelayed(List<Task> tasks) {
        return tasks.stream()
                .filter(task -> task.getStatus() == TaskStatus.DELAYED)
                .count();
    }

    // Optional: there may be no unfinished task at all.
    public Optional<Task> findNextDue(List<Task> tasks) {
        return tasks.stream()
                .filter(task -> !task.isCompleted())
                .min(Comparator.comparing(Task::getDeadline));
    }

    // ---------- Collections analysis ----------

    public Map<Integer, Task> mapById(List<Task> tasks) {
        Map<Integer, Task> map = new HashMap<>();
        for (Task task : tasks) {
            map.put(task.getTaskId(), task);
        }
        return map;
    }

    public Set<Integer> uniqueIds(List<Task> tasks) {
        Set<Integer> ids = new HashSet<>();
        for (Task task : tasks) {
            ids.add(task.getTaskId());
        }
        return ids;
    }

    // TreeSet keeps the dates sorted and removes duplicates.
    public TreeSet<String> uniqueDeadlineDates(List<Task> tasks) {
        TreeSet<String> dates = new TreeSet<>();
        for (Task task : tasks) {
            dates.add(task.getDeadline().toLocalDate().toString());   // yyyy-mm-dd sorts correctly
        }
        return dates;
    }

    // TreeMap: date -> names of unfinished tasks due on that date, in date order.
    public TreeMap<String, List<String>> groupByDeadlineDate(List<Task> tasks) {
        TreeMap<String, List<String>> map = new TreeMap<>();
        List<Task> unfinished = new ArrayList<>(tasks);
        Iterator<Task> iterator = unfinished.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().isCompleted()) {
                iterator.remove();      // safe removal while looping
            }
        }
        for (Task task : unfinished) {
            String date = task.getDeadline().toLocalDate().toString();
            if (!map.containsKey(date)) {
                map.put(date, new ArrayList<String>());
            }
            map.get(date).add(task.getName());
        }
        return map;
    }

    // Two-dimensional array: rows = priorities, columns = statuses.
    public int[][] countTable(List<Task> tasks) {
        int[][] table = new int[Priority.values().length][TaskStatus.values().length];
        for (Task task : tasks) {
            table[task.getPriority().ordinal()][task.getStatus().ordinal()]++;
        }
        return table;
    }
}
