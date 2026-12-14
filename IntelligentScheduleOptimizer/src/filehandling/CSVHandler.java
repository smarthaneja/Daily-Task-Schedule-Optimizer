package filehandling;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.ScheduleEntry;
import model.Task;

// Writes and reads CSV files.
public class CSVHandler extends FileExporter {

    @Override
    public String getDescription() {
        return "CSV export";
    }

    public Path exportTasks(List<Task> tasks) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("ID,Name,Description,DurationMinutes,Deadline,Priority,Status");
        for (Task task : tasks) {
            lines.add(task.getTaskId() + "," + escape(task.getName()) + ","
                    + escape(task.getDescription()) + "," + task.getEstimatedDuration() + ","
                    + task.getDeadline() + "," + task.getPriority() + "," + task.getStatus());
        }
        return writeLines("tasks.csv", lines);
    }

    public Path exportSchedule(LocalDate date, List<ScheduleEntry> entries) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("Date,Start,End,TaskID,TaskName,Priority,Status");
        for (ScheduleEntry entry : entries) {
            String id = "";
            String priority = "";
            if (!entry.isBreak()) {
                id = String.valueOf(entry.getTaskId());
                priority = entry.getPriority().name();
            }
            lines.add(date + "," + entry.getStartTime().toLocalTime() + ","
                    + entry.getEndTime().toLocalTime() + "," + id + ","
                    + escape(entry.getTaskName()) + "," + priority + ","
                    + entry.getSchedulingStatus());
        }
        return writeLines("schedule_" + date + ".csv", lines);
    }

    public List<List<String>> readCsv(Path path) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            while (line != null) {
                rows.add(splitLine(line));
                line = reader.readLine();
            }
        }
        return rows;
    }

    // A field with a comma or quote is put inside quotes, and quotes are doubled.
    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // Splits at commas, but not at commas that are inside quotes.
    public static List<String> splitLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (insideQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');      // two quotes mean one real quote
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (c == ',' && !insideQuotes) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        fields.add(field.toString());
        return fields;
    }
}
