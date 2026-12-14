import java.io.IOException;
import java.sql.SQLException;

import concurrency.ScheduleMonitor;
import database.TaskDAO;
import exceptions.InvalidTaskException;
import exceptions.SchedulingException;
import scheduler.PriorityScheduler;
import scheduler.ScheduleManager;
import scheduler.SchedulingStrategy;
import service.ConflictService;
import service.DelayService;
import service.ScheduleService;
import service.TaskService;
import ui.ScheduleMenu;
import ui.TaskMenu;
import utilities.DisplayUtility;
import utilities.InputValidator;

// Starting point: creates the objects, starts the monitor and shows the menu.
public class Main {

    public static void main(String[] args) {
        TaskDAO taskDAO = new TaskDAO();
        SchedulingStrategy strategy = new PriorityScheduler();
        ScheduleManager manager = new ScheduleManager(strategy);
        ConflictService conflictService = new ConflictService();
        TaskService taskService = new TaskService(taskDAO);
        ScheduleService scheduleService =
                new ScheduleService(taskDAO, manager, conflictService);
        DelayService delayService =
                new DelayService(taskService, scheduleService, conflictService, strategy);

        InputValidator input = new InputValidator();
        TaskMenu taskMenu = new TaskMenu(taskService, input);
        ScheduleMenu scheduleMenu =
                new ScheduleMenu(taskService, scheduleService, delayService, input);

        ScheduleMonitor monitor = new ScheduleMonitor(taskDAO);
        Thread monitorThread = new Thread(monitor, "schedule-monitor");
        monitorThread.setDaemon(true);
        monitorThread.setPriority(Thread.MIN_PRIORITY);
        monitorThread.start();

        try {
            runMenu(input, taskMenu, scheduleMenu, monitor);
        } finally {
            // Runs even if something unexpected happens.
            monitorThread.interrupt();
            try {
                monitorThread.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            manager.shutdown();
            System.out.println("Goodbye!");
        }
    }

    private static void runMenu(InputValidator input, TaskMenu taskMenu,
                                ScheduleMenu scheduleMenu, ScheduleMonitor monitor) {
        boolean running = true;
        while (running) {
            printMenu();
            String alert = monitor.takeNewAlert();
            if (!alert.isEmpty()) {
                System.out.println(alert);
            }
            int choice = input.readInt("Select an option: ");
            if (choice == 19) {
                running = false;
            } else {
                handleChoice(choice, taskMenu, scheduleMenu);
            }
        }
    }

    private static void printMenu() {
        DisplayUtility.printHeading("INTELLIGENT DAILY SCHEDULE OPTIMIZER");
        String[] options = {
            "Add New Task", "View All Tasks", "Update Task", "Delete Task", "Search Task",
            "Generate Optimized Daily Schedule", "Detect Scheduling Conflicts",
            "Report Task Delay", "Recalculate Schedule", "Mark Task as Completed",
            "View Pending Tasks", "View Completed Tasks", "View Schedule History",
            "Export Tasks to CSV", "Export Schedule to CSV", "Generate Daily Report",
            "Multithreading Demonstration", "Collection and Stream Analysis", "Exit"
        };
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }
        System.out.println(DisplayUtility.line('='));
    }

    // Exceptions thrown deeper in the program arrive here (exception propagation).
    private static void handleChoice(int choice, TaskMenu taskMenu, ScheduleMenu scheduleMenu) {
        try {
            switch (choice) {
                case 1: taskMenu.addTask(); break;
                case 2: taskMenu.viewAllTasks(); break;
                case 3: taskMenu.updateTask(); break;
                case 4: taskMenu.deleteTask(); break;
                case 5: taskMenu.searchTask(); break;
                case 6: scheduleMenu.generateSchedule(); break;
                case 7: scheduleMenu.conflicts(); break;
                case 8: scheduleMenu.reportDelay(); break;
                case 9: scheduleMenu.recalculate(); break;
                case 10: taskMenu.completeTask(); break;
                case 11: taskMenu.viewPending(); break;
                case 12: taskMenu.viewCompleted(); break;
                case 13: scheduleMenu.viewHistory(); break;
                case 14: scheduleMenu.exportTasks(); break;
                case 15: scheduleMenu.exportSchedule(); break;
                case 16: scheduleMenu.generateReport(); break;
                case 17: scheduleMenu.threadDemo(); break;
                case 18: taskMenu.showAnalysis(); break;
                default: System.out.println("Error: choose a number from 1 to 19.");
            }
        } catch (InvalidTaskException e) {
            System.out.println("INVALID TASK: " + e.getMessage());
        } catch (SchedulingException e) {
            System.out.println("SCHEDULING ERROR: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("DATABASE ERROR: " + e.getMessage());
            System.out.println("Check that MySQL is running and DatabaseConnection.java is correct.");
        } catch (IOException e) {
            System.out.println("FILE ERROR: " + e.getMessage());
        }
    }
}
