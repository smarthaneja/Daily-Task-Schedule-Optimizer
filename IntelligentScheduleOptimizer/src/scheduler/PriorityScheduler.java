package scheduler;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import model.ScheduleEntry;
import model.ScheduleResult;
import model.Task;
import service.ConflictService;
import utilities.DisplayUtility;

/*
 * Greedy scheduler:
 *  1. Put all tasks in a PriorityQueue (priority, deadline, duration, ID).
 *  2. Take one task at a time and give it the next free time slot.
 *  3. If it does not fit before the end of the day, report it and try the next one.
 *  4. If it finishes after its deadline, schedule it but mark it LATE.
 * It gives a practical schedule, NOT a mathematically optimal one.
 */
public class PriorityScheduler implements SchedulingStrategy {

    public static final Comparator<Task> SCHEDULING_ORDER = new Comparator<Task>() {
        @Override
        public int compare(Task first, Task second) {
            int result = Integer.compare(first.getPriority().getRank(),
                    second.getPriority().getRank());
            if (result != 0) {
                return result;
            }
            result = first.getDeadline().compareTo(second.getDeadline());
            if (result != 0) {
                return result;
            }
            result = Integer.compare(first.getEstimatedDuration(), second.getEstimatedDuration());
            if (result != 0) {
                return result;
            }
            return Integer.compare(first.getTaskId(), second.getTaskId());
        }
    };

    @Override
    public ScheduleResult createSchedule(List<Task> tasks, LocalDateTime start,
                                         LocalDateTime end, ScheduleEntry breakEntry) {
        ScheduleResult result = new ScheduleResult();
        PriorityQueue<Task> queue = new PriorityQueue<>(SCHEDULING_ORDER);
        queue.addAll(tasks);

        LocalDateTime currentTime = start;
        while (!queue.isEmpty()) {
            Task task = queue.poll();   // the most important remaining task
            LocalDateTime slotStart = currentTime;
            LocalDateTime slotEnd = slotStart.plusMinutes(task.getEstimatedDuration());

            // A task may not run into the break, so start it after the break.
            if (breakEntry != null && ConflictService.isOverlapping(slotStart, slotEnd,
                    breakEntry.getStartTime(), breakEntry.getEndTime())) {
                slotStart = breakEntry.getEndTime();
                slotEnd = slotStart.plusMinutes(task.getEstimatedDuration());
            }

            if (slotEnd.isAfter(end)) {
                result.getUnscheduled().add(task + " (" + task.getEstimatedDuration()
                        + " min) does not fit in the remaining working hours.");
                if (task.getDeadline().isBefore(end)) {
                    result.getWarnings().add(task + " is due " 
                            + DisplayUtility.formatDateTime(task.getDeadline())
                            + " and could NOT be scheduled.");
                }
                continue;
            }

            String status = ScheduleEntry.SCHEDULED;
            if (slotEnd.isAfter(task.getDeadline())) {
                status = ScheduleEntry.LATE;
                result.getWarnings().add(task + " will MISS its deadline of "
                        + DisplayUtility.formatDateTime(task.getDeadline()) + ".");
            }
            result.getEntries().add(new ScheduleEntry(task.getTaskId(), task.getName(),
                    task.getPriority(), slotStart, slotEnd, status));
            currentTime = slotEnd;
        }

        // The break is shown only if it lies inside the working hours.
        if (breakEntry != null && !breakEntry.getStartTime().isBefore(start)
                && !breakEntry.getEndTime().isAfter(end)) {
            result.getEntries().add(breakEntry);
        }
        Collections.sort(result.getEntries());      // chronological order
        return result;
    }

    @Override
    public String getName() {
        return "Priority and deadline based greedy scheduler";
    }
}
