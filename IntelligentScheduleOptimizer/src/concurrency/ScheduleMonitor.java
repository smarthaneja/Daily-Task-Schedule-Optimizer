package concurrency;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import database.TaskDAO;
import model.Task;

/*
 * Runs in the background and checks deadlines again and again.
 * It does not print by itself (that would disturb typing). It stores an alert,
 * and the main thread prints it the next time the menu is shown.
 */
public class ScheduleMonitor implements Runnable {

    private static final long CHECK_EVERY_MS = 30000;

    private final TaskDAO taskDAO;
    private String alert = "";
    private String lastShown = "";

    public ScheduleMonitor(TaskDAO taskDAO) {
        this.taskDAO = taskDAO;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            checkDeadlines();
            try {
                Thread.sleep(CHECK_EVERY_MS);
            } catch (InterruptedException e) {
                // sleep() clears the interrupt flag, so set it again to end the loop.
                Thread.currentThread().interrupt();
            }
        }
    }

    private void checkDeadlines() {
        try {
            List<Task> tasks = taskDAO.getPendingTasks();
            LocalDateTime now = LocalDateTime.now();
            int overdue = 0;
            int dueSoon = 0;
            for (Task task : tasks) {
                if (task.getDeadline().isBefore(now)) {
                    overdue++;
                } else if (task.getDeadline().isBefore(now.plusHours(24))) {
                    dueSoon++;
                }
            }
            if (overdue > 0 || dueSoon > 0) {
                setAlert("[Monitor] " + dueSoon + " task(s) due within 24 hours, "
                        + overdue + " overdue.");
            } else {
                setAlert("");
            }
        } catch (SQLException e) {
            setAlert("[Monitor] Cannot check deadlines: " + e.getMessage());
        }
    }

    // alert is shared by two threads, so both methods are synchronized.
    private synchronized void setAlert(String message) {
        alert = message;
    }

    // Returns the alert only if it is new, otherwise an empty String.
    public synchronized String takeNewAlert() {
        if (alert.equals(lastShown)) {
            return "";
        }
        lastShown = alert;
        return alert;
    }
}
