import java.io.IOException;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static HabitService service;

    public static void main(String[] args) {
        try {
            service = new HabitService(new FileManager());
        } catch (IOException e) {
            System.out.println("Cannot start: " + e.getMessage());
            System.out.println("Fix the file and run again.");
            return;
        }
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Choose an option: ", 0, 5);
            switch (choice) {
                case 1 -> addHabit();
                case 2 -> service.showHabits();
                case 3 -> markDay();
                case 4 -> viewProgress();
                case 5 -> weeklyReport();
                case 0 -> {
                    System.out.println("Goodbye!");
                    running = false;
                }
            }
        }
    }

    static void showMenu() {
        System.out.println();
        System.out.println("HABIT MENU");
        System.out.println("1. Add habit");
        System.out.println("2. View habits");
        System.out.println("3. Mark or correct a day");
        System.out.println("4. View habit progress");
        System.out.println("5. View and save weekly report");
        System.out.println("0. Exit");
    }

    static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int v = Integer.parseInt(line);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) { }
            System.out.println("Invalid input. Enter a number from " + min + " to " + max + ".");
        }
    }

    static void addHabit() {
        String name;
        while (true) {
            System.out.print("Habit name: ");
            name = scanner.nextLine().trim();
            if (name.isEmpty()) System.out.println("Name is required.");
            else if (name.contains("|")) System.out.println("Name cannot contain |.");
            else break;
        }
        System.out.println("HABIT TYPES");
        System.out.println("1. Study");
        System.out.println("2. Health");
        int type = readInt("Choose type: ", 1, 2);
        String err = service.addHabit(name, type);
        System.out.println(err == null ? "Habit saved with seven Unmarked days." : err);
    }

    /** Returns habit ID, or -1 if the user chose to go back. */
    static int askHabitId() {
        if (service.isEmpty()) {
            System.out.println("No records found.");
            return -1;
        }
        service.showHabits();
        while (true) {
            int id = readInt("Enter habit ID (0 to go back): ", 0, Integer.MAX_VALUE);
            if (id == 0) return -1;
            if (service.findById(id) != null) return id;
            System.out.println("Unknown habit ID. Try again.");
        }
    }

    static void markDay() {
        int id = askHabitId();
        if (id < 0) return;
        int day = readInt("Choose day 1 Monday to 7 Sunday: ", 1, 7);
        int status = readInt("Day status: 1 Done or 2 Skipped: ", 1, 2);
        String err = service.markDay(id, day, status);
        System.out.println(err == null ? "Day updated and saved." : err);
    }

    static void viewProgress() {
        int id = askHabitId();
        if (id < 0) return;
        service.showProgress(id);
    }

    static void weeklyReport() {
        service.showReport();
        while (true) {
            System.out.println("1. Save report");
            System.out.println("0. Back");
            int c = readInt("Choose an option: ", 0, 1);
            if (c == 0) return;
            String err = service.saveReport();
            System.out.println(err == null ? "Report saved to data/report.txt." : err);
        }
    }
}
