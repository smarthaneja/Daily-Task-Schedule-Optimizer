package concurrency;

import java.util.LinkedList;
import java.util.Queue;

// A small shared buffer for the producer-consumer demonstration.
public class TaskQueue {

    private final Queue<String> queue = new LinkedList<>();
    private final int capacity;

    public TaskQueue(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void put(String taskName) throws InterruptedException {
        while (queue.size() == capacity) {      // "while", to check again after waking up
            wait();
        }
        queue.add(taskName);
        System.out.println("  Producer added: " + taskName);
        notifyAll();
    }

    public synchronized String take() throws InterruptedException {
        while (queue.isEmpty()) {
            wait();
        }
        String taskName = queue.poll();
        System.out.println("  Consumer took : " + taskName);
        notifyAll();
        return taskName;
    }
}
