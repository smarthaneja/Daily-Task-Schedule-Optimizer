package service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import database.TaskDAO;
import exceptions.InvalidTaskException;
import exceptions.SchedulingException;
import model.HistoryRecord;
import model.ScheduleEntry;
import model.ScheduleResult;
import model.Task;
import scheduler.ScheduleManager;

// Creates, recalculates and saves daily schedules.
public class ScheduleService {

    private final TaskDAO taskDAO;
    private final ScheduleManager manager;
    private final ConflictService conflictService;

    public ScheduleService(TaskDAO taskDAO, ScheduleManager manager,
                           ConflictService conflictService) {
        this.taskDAO = taskDAO;
        this.manager = manager;
        this.conflictService = conflictService;
    }

    // Creates a new schedule for the day and replaces any old one.
    public ScheduleResult generate(LocalDateTime start, LocalDateTime end,
                                   ScheduleEntry breakEntry)
            throws SQLException, SchedulingException {
        checkWorkingHours(start, end);
        if (breakEntry != null && (breakEntry.getStartTime().isBefore(start)
                || breakEntry.getEndTime().isAfter(end))) {
            throw new SchedulingException("The break must be inside the working hours.");
        }
        List<Task> tasks = taskDAO.getPendingTasks();
        if (tasks.isEmpty()) {
            throw new SchedulingException("There are no pending tasks to schedule.");
        }
        ScheduleResult result = manager.generate(tasks, start, end, breakEntry);
        save(start.toLocalDate(), result.getEntries(), "Schedule generated again", null);
        return result;
    }

    /*
     * Keeps everything that has started before "from" and plans the rest of the day
     * again. Use it after adding, editing or completing tasks.
     */
    public ScheduleResult recalculate(LocalDateTime from, LocalDateTime end)
            throws SQLException, SchedulingException {
        checkWorkingHours(from, end);
        LocalDate date = from.toLocalDate();
        List<ScheduleEntry> oldEntries = requireSchedule(date);

        List<ScheduleEntry> kept = new ArrayList<>();
        Set<Integer> keptIds = new HashSet<>();
        ScheduleEntry oldBreak = null;
        LocalDateTime startAgain = from;
        for (ScheduleEntry entry : oldEntries) {
            if (entry.getStartTime().isBefore(from)) {
                kept.add(entry);
                if (!entry.isBreak()) {
                    keptIds.add(entry.getTaskId());
                }
                if (entry.getEndTime().isAfter(startAgain)) {
                    startAgain = entry.getEndTime();
                }
            } else if (entry.isBreak()) {
                oldBreak = entry;
            }
        }

        List<Task> remaining = new ArrayList<>();
        for (Task task : taskDAO.getPendingTasks()) {
            if (!keptIds.contains(task.getTaskId())) {
                remaining.add(task);
            }
        }

        ScheduleResult result = manager.generate(remaining, startAgain, end,
                moveBreak(oldBreak, startAgain));
        result.getEntries().addAll(kept);
        Collections.sort(result.getEntries());
        save(date, result.getEntries(), "Schedule recalculated", null);
        return result;
    }

    // A break that would now start too early is pushed later, keeping its length.
    public ScheduleEntry moveBreak(ScheduleEntry oldBreak, LocalDateTime earliest) {
        if (oldBreak == null || !oldBreak.getStartTime().isBefore(earliest)) {
            return oldBreak;
        }
        long minutes = java.time.Duration.between(oldBreak.getStartTime(),
                oldBreak.getEndTime()).toMinutes();
        return new ScheduleEntry(earliest, earliest.plusMinutes(minutes));
    }

    // Puts one task at a time chosen by the user. Overlaps are rejected.
    public ScheduleEntry addManually(int taskId, LocalDateTime start)
            throws SQLException, SchedulingException, InvalidTaskException {
        Task task = taskDAO.getTaskById(taskId);
        if (task == null) {
            throw new InvalidTaskException("No task found with ID " + taskId);
        }
        if (task.isCompleted()) {
            throw new SchedulingException("A completed task cannot be scheduled.");
        }
        LocalDate date = start.toLocalDate();
        LocalDateTime end = start.plusMinutes(task.getEstimatedDuration());
        if (!end.toLocalDate().equals(date)) {
            throw new SchedulingException("The task would run past midnight.");
        }
        List<ScheduleEntry> entries = taskDAO.getSchedule(date);
        for (ScheduleEntry entry : entries) {
            if (!entry.isBreak() && entry.getTaskId() == taskId) {
                throw new SchedulingException("This task is already in that day's schedule.");
            }
        }
        String status = ScheduleEntry.SCHEDULED;
        if (end.isAfter(task.getDeadline())) {
            status = ScheduleEntry.LATE;
        }
        ScheduleEntry newEntry = new ScheduleEntry(taskId, task.getName(), task.getPriority(),
                start, end, status);
        manager.loadSchedule(entries);
        manager.addEntry(newEntry);     // throws if there is a conflict
        save(date, manager.getSchedule(), "Task added manually", null);
        return newEntry;
    }

    public List<ScheduleEntry> getSchedule(LocalDate date) throws SQLException {
        return taskDAO.getSchedule(date);
    }

    public List<ScheduleEntry> requireSchedule(LocalDate date)
            throws SQLException, SchedulingException {
        List<ScheduleEntry> entries = taskDAO.getSchedule(date);
        if (entries.isEmpty()) {
            throw new SchedulingException("No saved schedule for that date. Use option 6 first.");
        }
        return entries;
    }

    public List<String> detectConflicts(LocalDate date)
            throws SQLException, SchedulingException {
        return conflictService.findConflicts(requireSchedule(date));
    }

    public List<HistoryRecord> getHistory() throws SQLException {
        return taskDAO.getScheduleHistory();
    }

    // Records what moved, then saves schedule + history in one transaction.
    public void save(LocalDate date, List<ScheduleEntry> newEntries, String reason,
                     Task changedTask) throws SQLException {
        List<ScheduleEntry> oldEntries = taskDAO.getSchedule(date);
        List<HistoryRecord> history = new ArrayList<>();
        for (ScheduleEntry old : oldEntries) {
            if (old.isBreak()) {
                continue;
            }
            ScheduleEntry now = findByTaskId(newEntries, old.getTaskId());
            if (now == null) {
                history.add(new HistoryRecord(old.getTaskId(), old.getStartTime(), null,
                        reason + " (removed from this day)"));
            } else if (!now.getStartTime().equals(old.getStartTime())
                    || !now.getEndTime().equals(old.getEndTime())) {
                history.add(new HistoryRecord(old.getTaskId(), old.getStartTime(),
                        now.getStartTime(), reason));
            }
        }
        taskDAO.saveSchedule(date, newEntries, history, changedTask);
    }

    // Returns null if the task is not in the list.
    public ScheduleEntry findByTaskId(List<ScheduleEntry> entries, int taskId) {
        for (ScheduleEntry entry : entries) {
            if (!entry.isBreak() && entry.getTaskId() == taskId) {
                return entry;
            }
        }
        return null;
    }

    private void checkWorkingHours(LocalDateTime start, LocalDateTime end)
            throws SchedulingException {
        if (!end.isAfter(start)) {
            throw new SchedulingException("End time must be after start time.");
        }
        if (start.toLocalDate().isBefore(LocalDate.now())) {
            throw new SchedulingException("A schedule cannot be made for a past date.");
        }
    }
}
