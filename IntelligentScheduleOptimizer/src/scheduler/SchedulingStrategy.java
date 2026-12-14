package scheduler;

import java.time.LocalDateTime;
import java.util.List;

import model.ScheduleEntry;
import model.ScheduleResult;
import model.Task;

// Any scheduling method must offer this behaviour (abstraction).
public interface SchedulingStrategy {

    // breakEntry may be null if there is no break.
    ScheduleResult createSchedule(List<Task> tasks, LocalDateTime start,
                                  LocalDateTime end, ScheduleEntry breakEntry);

    String getName();
}
