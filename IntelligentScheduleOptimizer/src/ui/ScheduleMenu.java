package ui;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import concurrency.ThreadDemo;
import exceptions.InvalidTaskException;
import exceptions.SchedulingException;
import filehandling.CSVHandler;
import filehandling.FileExporter;
import filehandling.ReportHandler;
import model.HistoryRecord;
import model.ScheduleEntry;
import model.ScheduleResult;
import model.Task;
import service.DelayService;
import service.ScheduleService;
import service.TaskService;
import utilities.DisplayUtility;
import utilities.InputValidator;

// Menu screens for schedules, files and threads (options 6-9 and 13-17).
public class ScheduleMenu {

    private static final LocalTime DAY_START = LocalTime.of(9, 0);
    private static final LocalTime DAY_END = LocalTime.of(18, 0);

    private final TaskService taskService;
    private final ScheduleService scheduleService;
    private final DelayService delayService;
    private final InputValidator input;
    private final CSVHandler csvHandler = new CSVHandler();
    private final ReportHandler reportHandler = new ReportHandler();

    public ScheduleMenu(TaskService taskService, ScheduleService scheduleService,
                        DelayService delayService, InputValidator input) {
        this.taskService = taskService;
        this.scheduleService = scheduleService;
        this.delayService = delayService;
        this.input = input;
    }

    private LocalDate askDate() {
        return input.readDate("Schedule date (dd-mm-yyyy) [today]: ", LocalDate.now());
    }

    private LocalDateTime askEnd(LocalDate date) {
        return LocalDateTime.of(date, input.readTime("Day ends at (HH:mm) [18:00]: ", DAY_END));
    }

    public void generateSchedule() throws SQLException, SchedulingException {
        DisplayUtility.printHeading("GENERATE OPTIMIZED DAILY SCHEDULE");
        LocalDate date = askDate();
        LocalDateTime start = LocalDateTime.of(date,
                input.readTime("Day starts at (HH:mm) [09:00]: ", DAY_START));
        LocalDateTime end = askEnd(date);

        ScheduleEntry breakEntry = null;
        LocalTime breakTime = input.readTime("Break starts at (HH:mm) [Enter = no break]: ",
                LocalTime.MIN);     // MIN (00:00) means "no break"
        if (!breakTime.equals(LocalTime.MIN)) {
            int minutes = input.readInt("Break length in minutes [30]: ", 30);
            if (minutes <= 0 || minutes > 240) {
                throw new SchedulingException("Break must be between 1 and 240 minutes.");
            }
            LocalDateTime breakStart = LocalDateTime.of(date, breakTime);
            breakEntry = new ScheduleEntry(breakStart, breakStart.plusMinutes(minutes));
        }
        DisplayUtility.printSchedule(date, scheduleService.generate(start, end, breakEntry));
        System.out.println("SUCCESS: Schedule saved.");
    }

    public void conflicts() throws SQLException, SchedulingException, InvalidTaskException {
        DisplayUtility.printHeading("SCHEDULING CONFLICTS");
        int choice = input.readInt("1. Check a saved schedule  2. Add a task at a chosen time : ");
        if (choice == 1) {
            LocalDate date = askDate();
            List<String> found = scheduleService.detectConflicts(date);
            System.out.println(DisplayUtility.buildScheduleTable(
                    scheduleService.getSchedule(date)));
            if (found.isEmpty()) {
                System.out.println("No conflicts found.");
            } else {
                DisplayUtility.printList(found);
            }
        } else if (choice == 2) {
            int id = input.readInt("Task ID: ");
            LocalDate date = askDate();
            LocalTime time = input.readTime("Start time (HH:mm): ", null);
            if (date.isBefore(LocalDate.now())) {
                throw new SchedulingException("A schedule cannot be made for a past date.");
            }
            ScheduleEntry entry = scheduleService.addManually(id, LocalDateTime.of(date, time));
            System.out.println("SUCCESS: Added " + entry.getTaskName() + " to the schedule.");
            if (ScheduleEntry.LATE.equals(entry.getSchedulingStatus())) {
                System.out.println("WARNING: this slot ends after the task's deadline.");
            }
        } else {
            System.out.println("Error: choose 1 or 2.");
        }
    }

    public void reportDelay() throws SQLException, SchedulingException, InvalidTaskException {
        DisplayUtility.printHeading("REPORT TASK DELAY");
        LocalDate date = askDate();
        System.out.println(DisplayUtility.buildScheduleTable(
                scheduleService.requireSchedule(date)));
        int id = input.readInt("Task ID that is delayed: ");
        int minutes = input.readInt("Delay in minutes: ");
        ScheduleResult result = delayService.reportDelay(id, minutes, askEnd(date));
        DisplayUtility.printSchedule(date, result);
        System.out.println("SUCCESS: Schedule and history updated.");
    }

    public void recalculate() throws SQLException, SchedulingException {
        DisplayUtility.printHeading("RECALCULATE SCHEDULE");
        LocalDate date = askDate();
        LocalTime suggested = DAY_START;
        if (date.equals(LocalDate.now())) {
            suggested = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        }
        LocalTime from = input.readTime("Re-plan from (HH:mm) [" + suggested + "]: ", suggested);
        ScheduleResult result = scheduleService.recalculate(
                LocalDateTime.of(date, from), askEnd(date));
        DisplayUtility.printSchedule(date, result);
        System.out.println("SUCCESS: Schedule recalculated and saved.");
    }

    public void viewHistory() throws SQLException {
        DisplayUtility.printHeading("SCHEDULE HISTORY");
        List<HistoryRecord> history = scheduleService.getHistory();
        if (history.isEmpty()) {
            System.out.println("No changes recorded yet.");
            return;
        }
        System.out.printf("%-4s %-19s %-19s %s%n", "TASK", "OLD START", "NEW START", "REASON");
        System.out.println(DisplayUtility.line('-'));
        for (HistoryRecord record : history) {
            String newStart = "-";
            if (record.getNewStart() != null) {
                newStart = DisplayUtility.formatDateTime(record.getNewStart());
            }
            System.out.printf("%-4d %-19s %-19s %s%n", record.getTaskId(),
                    DisplayUtility.formatDateTime(record.getPreviousStart()), newStart,
                    record.getReason());
        }
    }

    public void exportTasks() throws SQLException, IOException {
        DisplayUtility.printHeading("EXPORT TASKS TO CSV");
        Path path = csvHandler.exportTasks(taskService.getAllTasks());
        finishExport(csvHandler, path);
        offerToRead(path);
    }

    public void exportSchedule() throws SQLException, SchedulingException, IOException {
        DisplayUtility.printHeading("EXPORT SCHEDULE TO CSV");
        LocalDate date = askDate();
        Path path = csvHandler.exportSchedule(date, scheduleService.requireSchedule(date));
        finishExport(csvHandler, path);
        offerToRead(path);
    }

    public void generateReport() throws SQLException, IOException {
        DisplayUtility.printHeading("DAILY SUMMARY REPORT");
        LocalDate date = askDate();
        List<Task> tasks = taskService.getAllTasks();
        Path path = reportHandler.generateReport(date, tasks, scheduleService.getSchedule(date));
        finishExport(reportHandler, path);
        if (input.confirm("Show the report now?")) {
            for (String line : reportHandler.readReport(path)) {
                System.out.println(line);
            }
        }
    }

    // The parameter type is the parent class; the child's getDescription() runs.
    private void finishExport(FileExporter exporter, Path path) {
        System.out.println("SUCCESS: " + exporter.getDescription() + " saved to "
                + path.toAbsolutePath());
    }

    private void offerToRead(Path path) throws IOException {
        if (input.confirm("Read the file and display it?")) {
            for (List<String> row : csvHandler.readCsv(path)) {
                System.out.println(String.join(" | ", row));
            }
        }
    }

    public void threadDemo() throws SQLException {
        DisplayUtility.printHeading("MULTITHREADING DEMONSTRATION");
        System.out.println("1. Race condition and synchronization");
        System.out.println("2. Producer-consumer (wait / notifyAll)");
        System.out.println("3. Thread lifecycle, daemon, priority, interrupt, join");
        System.out.println("4. Two threads booking the same slot");
        int choice = input.readInt("Choose: ");
        ThreadDemo demo = new ThreadDemo();
        try {
            if (choice == 1) {
                demo.showRaceCondition();
            } else if (choice == 2) {
                List<String> names = taskService.getTaskNames(taskService.getPendingTasks());
                if (names.isEmpty()) {
                    System.out.println("Add a pending task first.");
                } else {
                    demo.showProducerConsumer(names.subList(0, Math.min(5, names.size())));
                }
            } else if (choice == 3) {
                demo.showLifecycle();
            } else if (choice == 4) {
                demo.showConcurrentBooking();
            } else {
                System.out.println("Error: choose 1 to 4.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Demonstration interrupted.");
        }
    }
}
