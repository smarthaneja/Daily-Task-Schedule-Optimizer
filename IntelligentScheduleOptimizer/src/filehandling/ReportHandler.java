package filehandling;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.ScheduleEntry;
import model.Task;
import model.TaskStatus;
import utilities.DisplayUtility;

// Writes the daily summary as a text file.
public class ReportHandler extends FileExporter {

    @Override
    public String getDescription() {
        return "Daily text report";
    }

    public Path generateReport(LocalDate date, List<Task> tasks, List<ScheduleEntry> entries)
            throws IOException {
        int pending = 0;
        int delayed = 0;
        int completed = 0;
        for (Task task : tasks) {
            if (task.getStatus() == TaskStatus.PENDING) {
                pending++;
            } else if (task.getStatus() == TaskStatus.DELAYED) {
                delayed++;
            } else {
                completed++;
            }
        }
        List<String> lines = new ArrayList<>();
        lines.add("DAILY SUMMARY REPORT - " + DisplayUtility.formatDate(date));
        lines.add(DisplayUtility.line('='));
        lines.add("Total tasks : " + tasks.size());
        lines.add("Pending     : " + pending);
        lines.add("Delayed     : " + delayed);
        lines.add("Completed   : " + completed);
        lines.add("");
        lines.add("SCHEDULE");
        if (entries.isEmpty()) {
            lines.add("No schedule has been saved for this date.");
        } else {
            lines.add(DisplayUtility.buildScheduleTable(entries));
        }
        return writeLines("report_" + date + ".txt", lines);
    }

    public List<String> readReport(Path path) throws IOException {
        return Files.readAllLines(path, StandardCharsets.UTF_8);
    }
}
