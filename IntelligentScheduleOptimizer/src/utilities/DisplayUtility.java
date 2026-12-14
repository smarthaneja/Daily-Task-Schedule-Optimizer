package utilities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import model.ScheduleEntry;
import model.ScheduleResult;
import model.Task;

// All formatted console output.
public class DisplayUtility {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
    private static final int WIDTH = 78;

    public static String formatDate(LocalDate date) {
        return date.format(DATE);
    }

    public static String formatTime(LocalDateTime time) {
        return time.format(TIME);
    }

    public static String formatDateTime(LocalDateTime time) {
        return time.format(DATE) + " " + time.format(TIME);
    }

    public static String line(char symbol) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < WIDTH; i++) {
            builder.append(symbol);
        }
        return builder.toString();
    }

    public static void printHeading(String title) {
        System.out.println();
        System.out.println(line('='));
        System.out.println("   " + title);
        System.out.println(line('='));
    }

    // Cuts long text so that table columns stay straight.
    public static String shorten(String text, int length) {
        if (text.length() <= length) {
            return text;
        }
        return text.substring(0, length - 3) + "...";
    }

    // Generic method: prints a list of any type, one item per line.
    public static <T> void printList(List<T> items) {
        if (items.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (T item : items) {
            System.out.println("  - " + item);
        }
    }

    public static void printTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }
        System.out.printf("%-4s %-24s %-5s %-19s %-8s %s%n",
                "ID", "TASK NAME", "MIN", "DEADLINE", "PRIORITY", "STATUS");
        System.out.println(line('-'));
        for (Task task : tasks) {
            System.out.printf("%-4d %-24s %-5d %-19s %-8s %s%n", task.getTaskId(),
                    shorten(task.getName(), 24), task.getEstimatedDuration(),
                    formatDateTime(task.getDeadline()), task.getPriority(), task.getStatus());
        }
        System.out.println(line('-'));
        System.out.println("Total: " + tasks.size());
    }

    // Builds the schedule text with StringBuilder (used on screen and in the report).
    public static String buildScheduleTable(List<ScheduleEntry> entries) {
        StringBuilder builder = new StringBuilder();
        builder.append(String.format("%-4s %-10s %-10s %-30s %-8s %s%n",
                "ID", "START", "END", "TASK", "PRIORITY", "NOTE"));
        builder.append(line('-')).append(System.lineSeparator());
        for (ScheduleEntry entry : entries) {
            String id = "-";
            String priority = "-";
            String note = "";
            if (!entry.isBreak()) {
                id = String.valueOf(entry.getTaskId());
                priority = entry.getPriority().name();
            }
            if (ScheduleEntry.LATE.equals(entry.getSchedulingStatus())) {
                note = "LATE";
            } else if (ScheduleEntry.COMPLETED.equals(entry.getSchedulingStatus())) {
                note = "DONE";
            }
            builder.append(String.format("%-4s %-10s %-10s %-30s %-8s %s%n", id,
                    formatTime(entry.getStartTime()), formatTime(entry.getEndTime()),
                    shorten(entry.getTaskName(), 30), priority, note));
        }
        builder.append(line('-'));
        return builder.toString();
    }

    public static void printSchedule(LocalDate date, ScheduleResult result) {
        printHeading("YOUR DAILY OPTIMIZED SCHEDULE");
        System.out.println("DATE: " + formatDate(date));
        System.out.println();
        System.out.println(buildScheduleTable(result.getEntries()));
        long minutes = result.getWorkingMinutes();
        System.out.println("Total Scheduled Tasks : " + result.getScheduledTaskCount());
        System.out.println("Total Working Duration: " + (minutes / 60) + " Hours "
                + (minutes % 60) + " Minutes");
        System.out.println("Unscheduled Tasks     : " + result.getUnscheduled().size());
        if (!result.getUnscheduled().isEmpty()) {
            System.out.println("\nNOT SCHEDULED:");
            printList(result.getUnscheduled());
        }
        if (!result.getWarnings().isEmpty()) {
            System.out.println("\nNOTICES AND WARNINGS:");
            printList(result.getWarnings());
        }
        System.out.println(line('='));
    }
}
