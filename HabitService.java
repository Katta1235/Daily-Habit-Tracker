import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class HabitService {
    public static final String[] DAYS = {
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    };
    private static final String[] STATUS = {"Unmarked", "Done", "Skipped"};

    private final FileManager files;
    private final ArrayList<Habit> habits = new ArrayList<>();
    private final HashSet<String> names = new HashSet<>();
    private int nextId = 1;

    public HabitService(FileManager files) throws IOException {
        this.files = files;
        files.init();
        List<Habit> loaded = files.loadHabits();
        for (Habit h : loaded) {
            habits.add(h);
            names.add(key(h.getName()));
            nextId = Math.max(nextId, h.getId() + 1);
        }
    }

    private static String key(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    public boolean isEmpty() { return habits.isEmpty(); }

    public Habit findById(int id) {
        for (Habit h : habits) if (h.getId() == id) return h;
        return null;
    }

    /** Returns null on success, otherwise an error message. */
    public String addHabit(String name, int type) {
        if (name == null || name.trim().isEmpty()) return "Habit name is required.";
        if (name.contains("|")) return "Habit name cannot contain |.";
        String k = key(name);
        if (names.contains(k)) return "Habit already exists.";
        int[] zeros = new int[7];
        Habit h = (type == 1) ? new StudyHabit(nextId, name, zeros) : new HealthHabit(nextId, name, zeros);
        habits.add(h);
        try {
            files.saveHabits(habits);
        } catch (IOException e) {
            habits.remove(h);
            return "Could not save: " + e.getMessage();
        }
        names.add(k);
        nextId++;
        return null;
    }

    /** day is 1-7, status is 1 or 2. Returns null on success. */
    public String markDay(int id, int day, int status) {
        Habit h = findById(id);
        if (h == null) return "Unknown habit ID.";
        if (day < 1 || day > 7) return "Day must be 1 to 7.";
        if (status != 1 && status != 2) return "Status must be 1 or 2.";
        int old = h.getProgress()[day - 1];
        h.markDay(day - 1, status);
        try {
            files.saveHabits(habits);
        } catch (IOException e) {
            h.restoreDay(day - 1, old);
            return "Could not save: " + e.getMessage();
        }
        return null;
    }

    public static int countOf(int[] progress, int value) {
        int c = 0;
        for (int v : progress) if (v == value) c++;
        return c;
    }

    public static int longestStreak(int[] progress) {
        int current = 0, longest = 0;
        for (int v : progress) {
            if (v == 1) {
                current++;
                longest = Math.max(longest, current);
            } else {
                current = 0;
            }
        }
        return longest;
    }

    public void showHabits() {
        if (habits.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (Habit h : habits) {
            System.out.println("ID " + h.getId() + " | " + h.getTypeLabel() + " | " + h.getName());
        }
    }

    public void showProgress(int id) {
        Habit h = findById(id);
        if (h == null) {
            System.out.println("Unknown habit ID.");
            return;
        }
        int[] p = h.getProgress();
        System.out.println(h.getName() + " (" + h.getTypeLabel() + ")");
        for (int i = 0; i < 7; i++) {
            System.out.printf("  %-10s %s%n", DAYS[i], STATUS[p[i]]);
        }
        System.out.println("Done: " + countOf(p, 1) + " | Skipped: " + countOf(p, 2)
                + " | Unmarked: " + countOf(p, 0));
        System.out.println("Longest Done streak: " + longestStreak(p) + " days");
    }

    public List<String> buildReport() {
        List<String> lines = new ArrayList<>();
        int study = 0, health = 0, totalDone = 0;
        lines.add("WEEKLY HABIT REPORT");
        for (Habit h : habits) {
            int[] p = h.getProgress();
            int done = countOf(p, 1);
            totalDone += done;
            if (h instanceof StudyHabit) study++; else health++;
            lines.add("Habit " + h.getId() + " - " + h.getName() + " (" + h.getTypeLabel() + ")"
                    + ": completed days " + done + ", longest Done streak " + longestStreak(p));
        }
        lines.add("Study habits: " + study);
        lines.add("Health habits: " + health);
        lines.add("Total Done entries: " + totalDone);
        return lines;
    }

    public void showReport() {
        if (habits.isEmpty()) System.out.println("No records found.");
        for (String s : buildReport()) System.out.println(s);
    }

    public String saveReport() {
        try {
            files.saveReport(buildReport());
            return null;
        } catch (IOException e) {
            return "Could not save report: " + e.getMessage();
        }
    }
}
