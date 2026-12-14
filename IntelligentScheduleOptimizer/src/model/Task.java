package model;

import java.time.LocalDateTime;

// One task of the user. Natural ordering (Comparable) is by deadline, then ID.
public class Task implements Comparable<Task> {

    private int taskId;
    private String name;
    private String description;
    private int estimatedDuration;      // in minutes
    private LocalDateTime deadline;
    private Priority priority;
    private TaskStatus status;

    public Task() {
    }

    public Task(String name, String description, int estimatedDuration,
                LocalDateTime deadline, Priority priority, TaskStatus status) {
        this.name = name;
        this.description = description;
        this.estimatedDuration = estimatedDuration;
        this.deadline = deadline;
        this.priority = priority;
        this.status = status;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getEstimatedDuration() {
        return estimatedDuration;
    }

    public void setEstimatedDuration(int estimatedDuration) {
        this.estimatedDuration = estimatedDuration;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public boolean isCompleted() {
        return status == TaskStatus.COMPLETED;
    }

    @Override
    public int compareTo(Task other) {
        int result = deadline.compareTo(other.deadline);
        if (result != 0) {
            return result;
        }
        return Integer.compare(taskId, other.taskId);
    }

    // Two Task objects are the same task if they have the same ID.
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Task)) {
            return false;
        }
        Task otherTask = (Task) other;
        return taskId == otherTask.taskId;
    }

    @Override
    public int hashCode() {
        return Integer.valueOf(taskId).hashCode();
    }

    @Override
    public String toString() {
        return "#" + taskId + " " + name;
    }
}
