package pulsequeue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves the waiting and served patients to a plain text file and loads them back.
 * The file has one patient per line, with the fields separated by tabs:
 * status, ID, name, priority, arrival number, and the time served (empty if waiting).
 */
public final class PatientStore {
    public static final Path DEFAULT_FILE = Path.of("patients.txt");
    private static final String HEADER = "PulseQueue patients v1";
    private static final String SEPARATOR = "\t";

    /** The result of a load: how many patients came back, how many lines were skipped, and any error. */
    public record LoadResult(int loaded, int skipped, String error) {
        public boolean ok() {
            return error == null;
        }
    }

    private PatientStore() {
    }

    /** Writes the queue to a temporary file first, then replaces the real file, so a crash never leaves half a file. */
    public static void save(Path file, PatientQueue queue) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Patient p : queue.inOrder()) {
            lines.add(line("WAITING", p, ""));
        }
        for (PatientQueue.ServedPatient s : queue.getServed()) {
            lines.add(line("SERVED", s.patient(), s.servedAt().toString()));
        }

        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(temp, lines, StandardCharsets.UTF_8);
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * Loads patients from the file into the queue. A missing file is not an error: it means nothing
     * has been saved yet. Broken lines and duplicate IDs are skipped, and the rest are still loaded.
     */
    public static LoadResult load(Path file, PatientQueue queue) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return new LoadResult(0, 0, null);
        } catch (IOException e) {
            return new LoadResult(0, 0, "The saved file could not be read: " + e.getMessage());
        }

        if (lines.isEmpty() || !HEADER.equals(lines.get(0))) {
            return new LoadResult(0, 0, "The saved file is not a PulseQueue patient file.");
        }

        int loaded = 0;
        int skipped = 0;
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) {
                continue;
            }
            if (restoreLine(line, queue)) {
                loaded++;
            } else {
                skipped++;
            }
        }
        queue.rebuildUndoStack(); // so Undo works for patients loaded from the file
        return new LoadResult(loaded, skipped, null);
    }

    private static String line(String status, Patient p, String servedAt) {
        return String.join(SEPARATOR,
                status,
                clean(p.getId()),
                clean(p.getName()),
                p.getPriority().name(),
                Long.toString(p.getArrivalOrder()),
                servedAt);
    }

    // Tabs and line breaks would break the file format, so they become spaces.
    private static String clean(String text) {
        return text.replaceAll("[\\t\\r\\n]", " ").trim();
    }

    // Returns false for any line that is broken, so the caller can skip it.
    private static boolean restoreLine(String line, PatientQueue queue) {
        String[] parts = line.split(SEPARATOR, -1);
        if (parts.length != 6) {
            return false;
        }
        try {
            String id = parts[1].trim();
            String name = parts[2].trim();
            if (id.isEmpty() || name.isEmpty() || queue.isIdTaken(id)) {
                return false;
            }
            Priority priority = Priority.valueOf(parts[3]);
            long arrivalOrder = Long.parseLong(parts[4]);
            Patient patient = new Patient(id, name, priority, arrivalOrder);
            return switch (parts[0]) {
                case "WAITING" -> {
                    queue.restoreWaiting(patient);
                    yield true;
                }
                case "SERVED" -> {
                    queue.restoreServed(patient, LocalTime.parse(parts[5]));
                    yield true;
                }
                default -> false;
            };
        } catch (IllegalArgumentException | DateTimeException e) {
            return false;
        }
    }
}
