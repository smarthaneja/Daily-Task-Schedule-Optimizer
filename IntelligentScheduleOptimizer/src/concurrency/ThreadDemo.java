package concurrency;

import java.time.LocalDateTime;
import java.util.List;

import exceptions.SchedulingException;
import model.Priority;
import model.ScheduleEntry;
import scheduler.PriorityScheduler;
import scheduler.ScheduleManager;

// Small, separate demonstrations for menu option 17.
public class ThreadDemo {

    private int unsafeCount = 0;
    private int safeCount = 0;

    private void increaseUnsafe() {
        unsafeCount++;      // read, add, write: another thread can come in between
    }

    private synchronized void increaseSafe() {
        safeCount++;
    }

    public void showRaceCondition() throws InterruptedException {
        unsafeCount = 0;
        safeCount = 0;
        Runnable job = new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 100000; i++) {
                    increaseUnsafe();
                    increaseSafe();
                }
            }
        };
        Thread first = new Thread(job);
        Thread second = new Thread(job);
        first.start();
        second.start();
        first.join();       // wait until both threads finish
        second.join();
        System.out.println("Expected count        : 200000");
        System.out.println("Without synchronized  : " + unsafeCount
                + " (may be less; results differ between runs)");
        System.out.println("With synchronized     : " + safeCount);
    }

    public void showProducerConsumer(List<String> taskNames) throws InterruptedException {
        TaskQueue queue = new TaskQueue(2);
        TaskProducer producer = new TaskProducer(queue, taskNames);
        Thread consumer = new Thread(new ScheduleConsumer(queue, taskNames.size()),
                "schedule-consumer");
        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
        System.out.println("Both threads finished.");
    }

    public void showLifecycle() throws InterruptedException {
        Thread sleeper = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    System.out.println("Sleeper was interrupted and is ending.");
                }
            }
        }, "sleeper");
        sleeper.setDaemon(true);                    // does not keep the program alive
        sleeper.setPriority(Thread.MIN_PRIORITY);   // only a hint to the scheduler

        System.out.println("Name: " + sleeper.getName() + ", daemon: " + sleeper.isDaemon()
                + ", priority: " + sleeper.getPriority());
        System.out.println("Before start()  : " + sleeper.getState());
        sleeper.start();
        System.out.println("After start()   : " + sleeper.getState());
        Thread.sleep(200);
        System.out.println("While sleeping  : " + sleeper.getState());
        sleeper.interrupt();
        sleeper.join();
        System.out.println("After join()    : " + sleeper.getState());
    }

    // Two threads try to book the same slot. Exactly one must succeed.
    public void showConcurrentBooking() throws InterruptedException {
        final ScheduleManager manager = new ScheduleManager(new PriorityScheduler());
        final LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(9)
                .withMinute(0).withSecond(0).withNano(0);
        Thread first = createBookingThread(manager, "Java Revision", 1, start);
        Thread second = createBookingThread(manager, "DBMS Assignment", 2, start);
        first.start();
        second.start();
        first.join();
        second.join();
        System.out.println("Entries in the shared schedule: " + manager.getSchedule().size());
        manager.shutdown();
    }

    private Thread createBookingThread(final ScheduleManager manager, final String name,
                                       final int id, final LocalDateTime start) {
        return new Thread(new Runnable() {
            @Override
            public void run() {
                ScheduleEntry entry = new ScheduleEntry(id, name, Priority.HIGH, start,
                        start.plusHours(1), ScheduleEntry.SCHEDULED);
                try {
                    manager.addEntry(entry);
                    System.out.println("Booked: " + name);
                } catch (SchedulingException e) {
                    System.out.println(e.getMessage());
                }
            }
        });
    }
}
