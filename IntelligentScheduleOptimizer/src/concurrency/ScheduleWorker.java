package concurrency;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Callable;

import model.ScheduleEntry;
import model.ScheduleResult;
import model.Task;
import scheduler.SchedulingStrategy;

// A job for the ExecutorService. Unlike Runnable, a Callable returns a value.
public class ScheduleWorker implements Callable<ScheduleResult> {

    private final SchedulingStrategy strategy;
    private final List<Task> tasks;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final ScheduleEntry breakEntry;

    public ScheduleWorker(SchedulingStrategy strategy, List<Task> tasks, LocalDateTime start,
                          LocalDateTime end, ScheduleEntry breakEntry) {
        this.strategy = strategy;
        this.tasks = tasks;
        this.start = start;
        this.end = end;
        this.breakEntry = breakEntry;
    }

    @Override
    public ScheduleResult call() {
        return strategy.createSchedule(tasks, start, end, breakEntry);
    }
}
