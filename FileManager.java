import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class FileManager {
    private final Path dataDir = Paths.get("data");
    private final Path habitsFile = dataDir.resolve("habits.txt");
    private final Path reportFile = dataDir.resolve("report.txt");

    public void init() throws IOException {
        Files.createDirectories(dataDir);
    }

    public List<Habit> loadHabits() throws IOException {
        List<Habit> temp = new ArrayList<>();
        if (!Files.exists(habitsFile)) return temp;
        Set<Integer> ids = new HashSet<>();
        Set<String> names = new HashSet<>();
        try (BufferedReader reader = Files.newBufferedReader(habitsFile, StandardCharsets.UTF_8)) {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) continue;
                try {
                    String[] f = line.split("\\|", -1);
                    if (f.length != 4) throw new IllegalArgumentException("Expected 4 fields");
                    int id = Integer.parseInt(f[0].trim());
                    if (id <= 0) throw new IllegalArgumentException("ID must be positive");
                    if (!ids.add(id)) throw new IllegalArgumentException("Duplicate ID " + id);
                    String[] v = f[3].split(",", -1);
                    if (v.length != 7) throw new IllegalArgumentException("Expected 7 day values");
                    int[] p = new int[7];
                    for (int i = 0; i < 7; i++) p[i] = Integer.parseInt(v[i].trim());
                    Habit h;
                    String type = f[1].trim();
                    if (type.equals("STUDY")) h = new StudyHabit(id, f[2], p);
                    else if (type.equals("HEALTH")) h = new HealthHabit(id, f[2], p);
                    else throw new IllegalArgumentException("Type must be STUDY or HEALTH");
                    if (!names.add(h.getName().toLowerCase(Locale.ROOT)))
                        throw new IllegalArgumentException("Duplicate habit name");
                    temp.add(h);
                } catch (IllegalArgumentException e) {
                    throw new IOException(habitsFile.getFileName() + " line " + lineNo + ": " + e.getMessage());
                }
            }
        }
        return temp;
    }

    public void saveHabits(List<Habit> habits) throws IOException {
        Files.createDirectories(dataDir);
        Path tmp = dataDir.resolve("habits.txt.tmp");
        try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            for (Habit h : habits) {
                w.write(h.getId() + "|" + h.getTypeLabel() + "|" + h.getName() + "|" + h.progressToText());
                w.newLine();
            }
        }
        Files.move(tmp, habitsFile, StandardCopyOption.REPLACE_EXISTING);
    }

    public void saveReport(List<String> lines) throws IOException {
        Files.createDirectories(dataDir);
        Path tmp = dataDir.resolve("report.txt.tmp");
        try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            for (String s : lines) {
                w.write(s);
                w.newLine();
            }
        }
        Files.move(tmp, reportFile, StandardCopyOption.REPLACE_EXISTING);
    }
}
