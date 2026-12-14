package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.ScheduleEntry;
import utilities.DisplayUtility;

// Finds overlapping time slots.
public class ConflictService {

    // Two slots overlap if EACH one starts before the OTHER one ends.
    // So 9-10 and 10-11 do not overlap.
    public static boolean isOverlapping(LocalDateTime start1, LocalDateTime end1,
                                        LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    public static boolean isOverlapping(ScheduleEntry first, ScheduleEntry second) {
        return isOverlapping(first.getStartTime(), first.getEndTime(),
                second.getStartTime(), second.getEndTime());
    }

    public static String describe(ScheduleEntry entry) {
        return entry.getTaskName() + " (" + DisplayUtility.formatTime(entry.getStartTime())
                + " - " + DisplayUtility.formatTime(entry.getEndTime()) + ")";
    }

    // Compares every pair of entries once.
    public List<String> findConflicts(List<ScheduleEntry> entries) {
        List<ScheduleEntry> sorted = new ArrayList<>(entries);
        Collections.sort(sorted);
        List<String> conflicts = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            for (int j = i + 1; j < sorted.size(); j++) {
                if (isOverlapping(sorted.get(i), sorted.get(j))) {
                    conflicts.add("CONFLICT: " + describe(sorted.get(i)) + " overlaps "
                            + describe(sorted.get(j)));
                }
            }
        }
        return conflicts;
    }
}
