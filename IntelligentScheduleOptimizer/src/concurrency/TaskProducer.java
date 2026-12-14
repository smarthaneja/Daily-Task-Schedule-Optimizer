package concurrency;

import java.util.List;

// Shows the second way of making a thread: extending the Thread class.
public class TaskProducer extends Thread {

    private final TaskQueue queue;
    private final List<String> taskNames;

    public TaskProducer(TaskQueue queue, List<String> taskNames) {
        super("task-producer");
        this.queue = queue;
        this.taskNames = taskNames;
    }

    @Override
    public void run() {
        try {
            for (String name : taskNames) {
                queue.put(name);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
