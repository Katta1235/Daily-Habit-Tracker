import java.util.Arrays;

public abstract class Habit {
    private final int id;
    private final String name;
    private final int[] progress;

    protected Habit(int id, String name, int[] progress) {
        if (id <= 0) throw new IllegalArgumentException("ID must be positive");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name is required");
        if (name.contains("|") || name.contains("\n") || name.contains("\r"))
            throw new IllegalArgumentException("Name cannot contain | or line breaks");
        if (progress == null || progress.length != 7) throw new IllegalArgumentException("Exactly 7 day values required");
        for (int v : progress) {
            if (v < 0 || v > 2) throw new IllegalArgumentException("Day values must be 0, 1 or 2");
        }
        this.id = id;
        this.name = name.trim();
        this.progress = progress.clone();
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int[] getProgress() { return progress.clone(); }

    public void markDay(int dayIndex, int status) {
        if (dayIndex < 0 || dayIndex > 6) throw new IllegalArgumentException("Day must be 1 to 7");
        if (status != 1 && status != 2) throw new IllegalArgumentException("Status must be 1 or 2");
        progress[dayIndex] = status;
    }

    void restoreDay(int dayIndex, int value) { progress[dayIndex] = value; }

    public abstract String getTypeLabel();

    public String progressToText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 7; i++) {
            if (i > 0) sb.append(',');
            sb.append(progress[i]);
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return "ID " + id + " | " + getTypeLabel() + " | " + name + " | " + Arrays.toString(progress);
    }
}
