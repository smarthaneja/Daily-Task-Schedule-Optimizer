package model;

import java.time.LocalDateTime;

// One change made to a saved schedule (a row of schedule_history).
public class HistoryRecord {

    private int taskId;
    private LocalDateTime previousStart;
    private LocalDateTime newStart;         // null if the task was removed
    private String reason;
    private LocalDateTime changedAt;        // filled in by the database

    public HistoryRecord(int taskId, LocalDateTime previousStart,
                         LocalDateTime newStart, String reason) {
        this.taskId = taskId;
        this.previousStart = previousStart;
        this.newStart = newStart;
        this.reason = reason;
    }

    public int getTaskId() {
        return taskId;
    }

    public LocalDateTime getPreviousStart() {
        return previousStart;
    }

    public LocalDateTime getNewStart() {
        return newStart;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
