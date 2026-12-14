package utilities;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

import model.Priority;
import model.TaskStatus;

// Reads from the keyboard and repeats the question until the answer is valid.
// Methods with a "current" value return it when the user just presses Enter.
public class InputValidator {

    // STRICT rejects impossible dates such as 31-02-2026.
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT);

    private final Scanner scanner = new Scanner(System.in);

    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {       // input was closed (Ctrl+D / Ctrl+Z)
            System.out.println("\nInput closed. Goodbye.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        return readInt(prompt, null);
    }

    public int readInt(String prompt, Integer current) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty() && current != null) {
                return current;
            }
            try {
                return Integer.parseInt(text);      // String -> int
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a whole number.");
            }
        }
    }

    public LocalDate readDate(String prompt, LocalDate current) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty() && current != null) {
                return current;
            }
            try {
                return LocalDate.parse(text, DATE);
            } catch (DateTimeParseException e) {
                System.out.println("Error: use a real date as dd-mm-yyyy, e.g. 25-12-2026.");
            }
        }
    }

    public LocalTime readTime(String prompt, LocalTime current) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty() && current != null) {
                return current;
            }
            try {
                return LocalTime.parse(text, TIME);
            } catch (DateTimeParseException e) {
                System.out.println("Error: use 24-hour time as HH:mm, e.g. 09:00 or 17:30.");
            }
        }
    }

    public Priority readPriority(String prompt, Priority current) {
        while (true) {
            String text = readLine(prompt).toUpperCase();
            if (text.isEmpty() && current != null) {
                return current;
            }
            try {
                return Priority.valueOf(text);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: priority must be HIGH, MEDIUM or LOW.");
            }
        }
    }

    public TaskStatus readStatus(String prompt, TaskStatus current) {
        while (true) {
            String text = readLine(prompt).toUpperCase();
            if (text.isEmpty() && current != null) {
                return current;
            }
            try {
                return TaskStatus.valueOf(text);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: status must be PENDING, DELAYED or COMPLETED.");
            }
        }
    }

    public boolean confirm(String prompt) {
        return readLine(prompt + " (y/n): ").equalsIgnoreCase("y");
    }
}
