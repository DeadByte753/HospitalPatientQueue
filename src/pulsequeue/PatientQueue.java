package pulsequeue;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.PriorityQueue;

public class PatientQueue {
    public record ServedPatient(Patient patient, LocalTime servedAt) {
    }

    public static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final Comparator<Patient> ORDER =
            Comparator.comparingInt((Patient p) -> p.getPriority().getRank())
                      .thenComparingLong(Patient::getArrivalOrder);

    private final PriorityQueue<Patient> waiting = new PriorityQueue<>(ORDER);
    private final List<ServedPatient> served = new ArrayList<>();

    // Stack of registrations, newest on top. push() puts a new patient on top,
    // pop() takes the top one off. Undo works like this because the most recent
    // registration is always the one on top.
    private final Deque<Patient> registrations = new ArrayDeque<>();

    private long arrivalCounter = 0;

    public List<String> validateRegistration(String id, String name, Priority priority) {
        List<String> errors = new ArrayList<>();
        String trimmedId = id == null ? "" : id.trim();
        String trimmedName = name == null ? "" : name.trim();

        if (trimmedId.isEmpty()) {
            errors.add("Patient ID is required.");
        } else if (isIdTaken(trimmedId)) {
            errors.add("Patient ID \"" + trimmedId + "\" is already used by another patient.");
        }
        if (trimmedName.isEmpty()) {
            errors.add("Patient name is required.");
        }
        if (priority == null) {
            errors.add("Priority is required. Choose High, Medium or Low.");
        }
        return errors;
    }

    public boolean isIdTaken(String id) {
        String wanted = id.trim();
        return waiting.stream().anyMatch(p -> p.getId().equalsIgnoreCase(wanted))
                || served.stream().anyMatch(s -> s.patient().getId().equalsIgnoreCase(wanted));
    }

    public Patient admit(String id, String name, Priority priority) {
        List<String> errors = validateRegistration(id, name, priority);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }
        Patient patient = new Patient(id.trim(), name.trim(), priority, ++arrivalCounter);
        waiting.add(patient);
        registrations.push(patient); // push: put the new registration on top of the stack
        return patient;
    }

    /**
     * Undoes the most recent registration, whether the patient is still waiting or already served.
     * Uses pop() to take the newest registration off the stack. Patients that were removed some
     * other way are skipped. Returns the undone patient, or null if there is nothing to undo.
     */
    public Patient peekLastRegistration() {
        // Iterating a Deque goes from the top (newest) down, so this reads the stack without popping.
        for (Patient p : registrations) {
            if (isRegistered(p)) {
                return p;
            }
        }
        return null;
    }

    private boolean isRegistered(Patient p) {
        return waiting.contains(p) || served.stream().anyMatch(s -> s.patient() == p);
    }

    public Patient undoLastRegistration() {
        while (!registrations.isEmpty()) {
            Patient last = registrations.pop(); // pop: take the top registration off the stack
            if (waiting.remove(last)) {
                return last;
            }
            if (served.removeIf(s -> s.patient() == last)) {
                return last;
            }
        }
        return null;
    }

    public Patient serveNext() {
        Patient next = waiting.poll();
        if (next == null) {
            return null;
        }
        next.setStatus(Patient.Status.SERVED);
        served.add(new ServedPatient(next, LocalTime.now()));
        return next;
    }

    public Patient peek() {
        return waiting.peek();
    }

    public boolean remove(Patient patient) {
        return waiting.remove(patient);
    }

    public int size() {
        return waiting.size();
    }

    public boolean isEmpty() {
        return waiting.isEmpty();
    }

    /** Puts a waiting patient back into the queue, used when loading a saved file. */
    public void restoreWaiting(Patient patient) {
        patient.setStatus(Patient.Status.WAITING);
        waiting.add(patient);
        arrivalCounter = Math.max(arrivalCounter, patient.getArrivalOrder());
    }

    /** Puts a served patient back into the served list, used when loading a saved file. */
    public void restoreServed(Patient patient, LocalTime servedAt) {
        patient.setStatus(Patient.Status.SERVED);
        served.add(new ServedPatient(patient, servedAt));
        arrivalCounter = Math.max(arrivalCounter, patient.getArrivalOrder());
    }

    /**
     * Rebuilds the undo stack from the patients already in the queue, in arrival order.
     * Pushing the oldest first leaves the newest arrival on top, so undo removes it first.
     */
    public void rebuildUndoStack() {
        List<Patient> all = new ArrayList<>(waiting);
        for (ServedPatient s : served) {
            all.add(s.patient());
        }
        all.sort(Comparator.comparingLong(Patient::getArrivalOrder));
        registrations.clear();
        for (Patient p : all) {
            registrations.push(p);
        }
    }

    public List<Patient> inOrder() {
        List<Patient> list = new ArrayList<>(waiting);
        list.sort(ORDER);
        return list;
    }

    public int positionOf(Patient patient) {
        int index = inOrder().indexOf(patient);
        return index < 0 ? -1 : index + 1;
    }

    public List<ServedPatient> getServed() {
        return List.copyOf(served);
    }

    /** Counts served patients with the given priority, using recursion over the served list. */
    public int countServedByPriority(Priority priority) {
        return countFrom(served, 0, priority);
    }

    // Recursion: the method calls itself with the next index until it reaches the end of the list.
    // Base case: index past the end, which returns 0. Each call adds 1 if this patient matches.
    private static int countFrom(List<ServedPatient> list, int index, Priority priority) {
        if (index >= list.size()) {
            return 0;
        }
        int here = list.get(index).patient().getPriority() == priority ? 1 : 0;
        return here + countFrom(list, index + 1, priority);
    }

    public List<Patient> searchWaiting(String text) {
        return inOrder().stream().filter(p -> matches(p, text)).toList();
    }

    public List<ServedPatient> searchServed(String text) {
        return served.stream().filter(s -> matches(s.patient(), text)).toList();
    }

    public String formatSearchResults(String text) {
        List<Patient> waitingMatches = searchWaiting(text);
        List<ServedPatient> servedMatches = searchServed(text);
        if (waitingMatches.isEmpty() && servedMatches.isEmpty()) {
            return "Not found";
        }

        StringBuilder message = new StringBuilder();
        for (Patient p : waitingMatches) {
            message.append(p.getId()).append("  ").append(p.getName()).append('\n')
                   .append("    Rank: ").append(positionOf(p))
                   .append("    Priority: ").append(p.getPriority())
                   .append("    Status: ").append(p.getStatus()).append("\n\n");
        }
        for (ServedPatient s : servedMatches) {
            Patient p = s.patient();
            message.append(p.getId()).append("  ").append(p.getName()).append('\n')
                   .append("    Rank: -")
                   .append("    Priority: ").append(p.getPriority())
                   .append("    Status: ").append(p.getStatus())
                   .append(" at ").append(TIME_FORMAT.format(s.servedAt())).append("\n\n");
        }
        return message.toString().trim();
    }

    private static boolean matches(Patient patient, String text) {
        String needle = text.trim().toLowerCase(Locale.ROOT);
        return patient.getId().toLowerCase(Locale.ROOT).equals(needle)
                || patient.getName().toLowerCase(Locale.ROOT).contains(needle);
    }
}
