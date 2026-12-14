package concurrency;

// Takes task names from the queue, one by one.
public class ScheduleConsumer implements Runnable {

    private final TaskQueue queue;
    private final int numberOfTasks;

    public ScheduleConsumer(TaskQueue queue, int numberOfTasks) {
        this.queue = queue;
        this.numberOfTasks = numberOfTasks;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < numberOfTasks; i++) {
                queue.take();
                Thread.sleep(100);      // pretend that planning takes some time
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
