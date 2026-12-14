package scheduler;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import concurrency.ScheduleWorker;
import exceptions.SchedulingException;
import model.ScheduleEntry;
import model.ScheduleResult;
import model.Task;
import service.ConflictService;

// Runs scheduling on a worker thread and guards the shared schedule list.
public class ScheduleManager {

    private final SchedulingStrategy strategy;      // interface type: runtime polymorphism
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final List<ScheduleEntry> sharedSchedule = new ArrayList<>();

    public ScheduleManager(SchedulingStrategy strategy) {
        this.strategy = strategy;
    }

    /*
     * submit() gives the Callable to the worker thread. get() makes the main thread
     * WAIT for the answer, so this does not make the program faster.
     */
    public ScheduleResult generate(List<Task> tasks, LocalDateTime start, LocalDateTime end,
                                   ScheduleEntry breakEntry) throws SchedulingException {
        ScheduleWorker worker = new ScheduleWorker(strategy, tasks, start, end, breakEntry);
        Future<ScheduleResult> future = executor.submit(worker);
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SchedulingException("Schedule generation was interrupted.", e);
        } catch (ExecutionException e) {
            throw new SchedulingException("Schedule generation failed: " + e.getCause(), e);
        }
    }

    // synchronized: only one thread at a time can use the shared list.
    public synchronized void loadSchedule(List<ScheduleEntry> entries) {
        sharedSchedule.clear();
        sharedSchedule.addAll(entries);
    }

    /*
     * Checking for a conflict and adding must happen together. Without synchronized,
     * two threads could both see a free slot and both book it (a race condition).
     */
    public synchronized void addEntry(ScheduleEntry newEntry) throws SchedulingException {
        for (ScheduleEntry existing : sharedSchedule) {
            if (ConflictService.isOverlapping(existing, newEntry)) {
                throw new SchedulingException("Rejected: " + newEntry.getTaskName()
                        + " conflicts with " + ConflictService.describe(existing));
            }
        }
        sharedSchedule.add(newEntry);
        Collections.sort(sharedSchedule);
    }

    public synchronized List<ScheduleEntry> getSchedule() {
        return new ArrayList<>(sharedSchedule);     // a copy, so callers cannot change ours
    }

    // Must be called before the program ends, otherwise the worker thread keeps it alive.
    public void shutdown() {
        executor.shutdown();
    }
}
