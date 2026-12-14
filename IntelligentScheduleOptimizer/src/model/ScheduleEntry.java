package model;

import java.time.LocalDateTime;

// One row of a daily schedule: a task (or a break) placed in a time slot.
public class ScheduleEntry implements Comparable<ScheduleEntry> {

    public static final String SCHEDULED = "SCHEDULED";
    public static final String LATE = "LATE";       // ends after the task's deadline
    public static final String BREAK = "BREAK";
    public static final String COMPLETED = "COMPLETED";

    private Integer taskId;             // null for a break
    private String taskName;
    private Priority priority;          // null for a break
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String schedulingStatus;

    public ScheduleEntry(Integer taskId, String taskName, Priority priority,
                         LocalDateTime startTime, LocalDateTime endTime, String schedulingStatus) {
        this.taskId = taskId;
        this.taskName = taskName;
        this.priority = priority;
        this.startTime = startTime;
        this.endTime = endTime;
        this.schedulingStatus = schedulingStatus;
    }

    // Constructor overloading: a short way to create a break.
    public ScheduleEntry(LocalDateTime startTime, LocalDateTime endTime) {
        this(null, "Break", null, startTime, endTime, BREAK);
    }

    public Integer getTaskId() {
        return taskId;
    }

    public String getTaskName() {
        return taskName;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getSchedulingStatus() {
        return schedulingStatus;
    }

    public boolean isBreak() {
        return taskId == null;
    }

    // Natural ordering is chronological.
    @Override
    public int compareTo(ScheduleEntry other) {
        return startTime.compareTo(other.startTime);
    }
}
