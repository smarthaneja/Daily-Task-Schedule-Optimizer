package service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import database.TaskDAO;
import exceptions.InvalidTaskException;
import exceptions.SchedulingException;
import model.ScheduleEntry;
import model.ScheduleResult;
import model.Task;
import model.TaskStatus;
import scheduler.SchedulingStrategy;
import utilities.DisplayUtility;

// Handles "this task is taking longer than expected".
public class DelayService {

    private final TaskService taskService;
    private final ScheduleService scheduleService;
    private final ConflictService conflictService;
    private final SchedulingStrategy strategy;

    public DelayService(TaskService taskService, ScheduleService scheduleService,
                        ConflictService conflictService, SchedulingStrategy strategy) {
        this.taskService = taskService;
        this.scheduleService = scheduleService;
        this.conflictService = conflictService;
        this.strategy = strategy;
    }

    public ScheduleResult reportDelay(int taskId, int delayMinutes, LocalDateTime dayEnd)
            throws SQLException, InvalidTaskException, SchedulingException {
        if (delayMinutes <= 0 || delayMinutes > 720) {
            throw new SchedulingException("Delay must be between 1 and 720 minutes.");
        }
        Task task = taskService.searchTask(taskId);
        if (task.isCompleted()) {
            throw new SchedulingException("A completed task cannot be delayed.");
        }
        LocalDate date = dayEnd.toLocalDate();
        List<ScheduleEntry> oldEntries = scheduleService.requireSchedule(date);
        ScheduleEntry old = scheduleService.findByTaskId(oldEntries, taskId);
        if (old == null) {
            throw new SchedulingException("That task is not in the schedule of this date.");
        }
        LocalDateTime newEnd = old.getEndTime().plusMinutes(delayMinutes);
        if (!newEnd.toLocalDate().equals(date)) {
            throw new SchedulingException("The delayed task would run past midnight.");
        }

        // The delayed task keeps its start time but ends later.
        String status = ScheduleEntry.SCHEDULED;
        if (newEnd.isAfter(task.getDeadline())) {
            status = ScheduleEntry.LATE;
        }
        ScheduleEntry extended = new ScheduleEntry(taskId, task.getName(), task.getPriority(),
                old.getStartTime(), newEnd, status);

        // Split the old schedule: earlier entries stay, later entries are planned again.
        Map<Integer, Task> pending = taskService.mapById(taskService.getPendingTasks());
        List<ScheduleEntry> unchanged = new ArrayList<>();
        List<ScheduleEntry> trial = new ArrayList<>();       // old plan + longer task
        List<Task> later = new ArrayList<>();
        ScheduleEntry laterBreak = null;
        trial.add(extended);
        for (ScheduleEntry entry : oldEntries) {
            if (entry == old) {
                continue;
            }
            trial.add(entry);
            if (entry.getStartTime().isBefore(old.getStartTime())) {
                unchanged.add(entry);
            } else if (entry.isBreak()) {
                laterBreak = entry;
            } else if (pending.containsKey(entry.getTaskId())) {
                later.add(pending.get(entry.getTaskId()));
            }
        }
        List<String> newConflicts = conflictService.findConflicts(trial);

        ScheduleResult result = strategy.createSchedule(later, newEnd, dayEnd,
                scheduleService.moveBreak(laterBreak, newEnd));
        result.getEntries().addAll(unchanged);
        result.getEntries().add(extended);
        Collections.sort(result.getEntries());
        if (!conflictService.findConflicts(result.getEntries()).isEmpty()) {
            throw new SchedulingException(
                    "The old schedule already has conflicts. Generate it again (option 6).");
        }

        // Messages for the user.
        List<String> messages = new ArrayList<>(newConflicts);
        for (ScheduleEntry entry : result.getEntries()) {
            if (entry.isBreak() || entry.getTaskId() == taskId) {
                continue;
            }
            ScheduleEntry before = scheduleService.findByTaskId(oldEntries, entry.getTaskId());
            if (before != null && !before.getStartTime().equals(entry.getStartTime())) {
                messages.add("SHIFTED: " + entry.getTaskName() + " "
                        + DisplayUtility.formatTime(before.getStartTime()) + " -> "
                        + DisplayUtility.formatTime(entry.getStartTime()));
            }
        }
        if (status.equals(ScheduleEntry.LATE)) {
            messages.add(task + " will MISS its deadline of "
                    + DisplayUtility.formatDateTime(task.getDeadline()) + ".");
        }
        if (newEnd.isAfter(dayEnd)) {
            messages.add(task + " now runs beyond your working hours.");
        }
        result.getWarnings().addAll(0, messages);

        task.setEstimatedDuration(task.getEstimatedDuration() + delayMinutes);
        task.setStatus(TaskStatus.DELAYED);
        scheduleService.save(date, result.getEntries(),
                "Task #" + taskId + " delayed by " + delayMinutes + " min", task);
        return result;
    }
}
