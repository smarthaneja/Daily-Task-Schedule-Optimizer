package model;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

// Everything produced by one scheduling run.
public class ScheduleResult {

    private List<ScheduleEntry> entries = new ArrayList<>();
    private List<String> unscheduled = new ArrayList<>();   // tasks that did not fit
    private List<String> warnings = new ArrayList<>();      // deadline problems etc.

    public List<ScheduleEntry> getEntries() {
        return entries;
    }

    public void setEntries(List<ScheduleEntry> entries) {
        this.entries = entries;
    }

    public List<String> getUnscheduled() {
        return unscheduled;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public int getScheduledTaskCount() {
        int count = 0;
        for (ScheduleEntry entry : entries) {
            if (!entry.isBreak()) {
                count++;
            }
        }
        return count;
    }

    // Total minutes of work (breaks are not counted).
    public long getWorkingMinutes() {
        long total = 0;
        for (ScheduleEntry entry : entries) {
            if (!entry.isBreak()) {
                total += Duration.between(entry.getStartTime(), entry.getEndTime()).toMinutes();
            }
        }
        return total;
    }
}
