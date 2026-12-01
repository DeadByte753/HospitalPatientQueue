package pulsequeue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PatientQueueTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        serveOrderFollowsPriorityThenArrival();
        rankingMatchesServeOrder();
        duplicateIdIsRejected();
        blankFieldsAreRejected();
        servingFromEmptyQueueIsSafe();
        emptyQueueStatisticsAreZero();
        recursiveCountByPriorityIsCorrect();
        undoUsesLastInFirstOut();
        shortestRouteUsesFewestCorridors();
        saveAndLoadKeepPatients();

        System.out.println();
        System.out.println("Results: " + passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }

    private static PatientQueue sampleQueue() {
        PatientQueue queue = new PatientQueue();
        queue.admit("A", "Patient A", Priority.HIGH);
        queue.admit("B", "Patient B", Priority.LOW);
        queue.admit("C", "Patient C", Priority.MEDIUM);
        queue.admit("D", "Patient D", Priority.HIGH);
        queue.admit("E", "Patient E", Priority.LOW);
        return queue;
    }

    private static void serveOrderFollowsPriorityThenArrival() {
        section("Serve order: A(High), B(Low), C(Medium), D(High), E(Low)");
        PatientQueue queue = sampleQueue();

        List<String> served = new ArrayList<>();
        Patient next;
        while ((next = queue.serveNext()) != null) {
            served.add(next.getId());
            check(next.getStatus() == Patient.Status.SERVED, next.getId() + " is marked Served");
        }

        check(served.equals(List.of("A", "D", "C", "B", "E")),
                "serve order is A, D, C, B, E (got " + served + ")");
        check(queue.isEmpty() && queue.getServed().size() == 5, "queue is empty and 5 patients are served");
    }

    private static void rankingMatchesServeOrder() {
        section("Ranking shown in the table matches the serve order");
        PatientQueue queue = sampleQueue();
        List<String> ranked = queue.inOrder().stream().map(Patient::getId).toList();
        check(ranked.equals(List.of("A", "D", "C", "B", "E")), "Rank 1..5 is A, D, C, B, E (got " + ranked + ")");
        check(queue.size() == 5, "showing the ranking does not remove anyone from the queue");
    }

    private static void duplicateIdIsRejected() {
        section("Duplicate ID is rejected");
        PatientQueue queue = sampleQueue();

        check(!queue.validateRegistration("A", "Someone Else", Priority.LOW).isEmpty(),
                "ID of a waiting patient is rejected");
        check(!queue.validateRegistration("  a  ", "Someone Else", Priority.LOW).isEmpty(),
                "same ID in lower case with spaces is rejected");

        queue.serveNext();
        check(!queue.validateRegistration("A", "Someone Else", Priority.LOW).isEmpty(),
                "ID of a served patient is rejected");

        int before = queue.size();
        check(throwsIllegalArgument(() -> queue.admit("D", "Duplicate D", Priority.HIGH)),
                "admit() throws for a duplicate ID");
        check(queue.size() == before, "queue unchanged after a rejected duplicate");
    }

    private static void blankFieldsAreRejected() {
        section("Blank fields are rejected");
        PatientQueue queue = new PatientQueue();

        check(hasErrorContaining(queue.validateRegistration("", "Name", Priority.HIGH), "ID is required"),
                "empty ID is rejected");
        check(hasErrorContaining(queue.validateRegistration("   ", "Name", Priority.HIGH), "ID is required"),
                "ID of only spaces is rejected");
        check(hasErrorContaining(queue.validateRegistration("X1", "   ", Priority.HIGH), "name is required"),
                "name of only spaces is rejected");
        check(hasErrorContaining(queue.validateRegistration("X1", "Name", null), "Priority is required"),
                "missing priority is rejected");
        check(queue.validateRegistration(" ", " ", null).size() == 3,
                "all three blank gives three separate errors");

        check(throwsIllegalArgument(() -> queue.admit("X1", " ", Priority.HIGH)),
                "admit() throws for a blank name");
        check(queue.isEmpty(), "nothing was added");

        Patient ok = queue.admit("  X1 ", "  Valid Name  ", Priority.MEDIUM);
        check(ok.getId().equals("X1") && ok.getName().equals("Valid Name"),
                "valid input is accepted and trimmed");
    }

    private static void servingFromEmptyQueueIsSafe() {
        section("Serving from an empty queue is safe");
        PatientQueue queue = new PatientQueue();

        Patient result = null;
        boolean threw = false;
        try {
            result = queue.serveNext();
            queue.serveNext();
        } catch (RuntimeException e) {
            threw = true;
        }
        check(!threw, "serveNext() on an empty queue does not throw");
        check(result == null, "serveNext() returns null");
        check(queue.getServed().isEmpty(), "nothing is added to the served list");
        check(queue.peek() == null && queue.inOrder().isEmpty(), "peek() is null and the ranking is empty");

        PatientQueue drained = sampleQueue();
        while (drained.serveNext() != null) {
        }
        int servedBefore = drained.getServed().size();
        check(drained.serveNext() == null && drained.getServed().size() == servedBefore,
                "serving again after the queue empties changes nothing");
    }

    private static void emptyQueueStatisticsAreZero() {
        section("Empty queue statistics");
        PatientQueue queue = new PatientQueue();
        int waiting = queue.size();
        int served = queue.getServed().size();
        check(waiting == 0 && served == 0 && waiting + served == 0,
                "Total Registered, Waiting and Served are all 0");
    }

    private static void recursiveCountByPriorityIsCorrect() {
        section("Recursive count of served patients by priority");
        PatientQueue queue = sampleQueue();
        check(queue.countServedByPriority(Priority.HIGH) == 0, "nothing is counted before anyone is served");

        while (queue.serveNext() != null) {
        }
        check(queue.countServedByPriority(Priority.HIGH) == 2, "2 High patients are counted (A and D)");
        check(queue.countServedByPriority(Priority.MEDIUM) == 1, "1 Medium patient is counted (C)");
        check(queue.countServedByPriority(Priority.LOW) == 2, "2 Low patients are counted (B and E)");
        int total = queue.countServedByPriority(Priority.HIGH)
                + queue.countServedByPriority(Priority.MEDIUM)
                + queue.countServedByPriority(Priority.LOW);
        check(total == queue.getServed().size(), "the three counts add up to the served total");
    }

    private static void undoUsesLastInFirstOut() {
        section("Undo last registration (stack, last in, first out)");
        PatientQueue empty = new PatientQueue();
        check(empty.undoLastRegistration() == null, "undo on an empty queue returns null");

        PatientQueue queue = sampleQueue();
        check(queue.undoLastRegistration().getId().equals("E"), "first undo removes E, the newest");
        check(queue.undoLastRegistration().getId().equals("D"), "second undo removes D");
        check(queue.size() == 3, "3 waiting patients remain after two undos");
        check(queue.validateRegistration("E", "Again", Priority.LOW).isEmpty(),
                "the undone ID E can be used again");

        queue.serveNext(); // serves A, the highest priority left
        check(queue.undoLastRegistration().getId().equals("C"), "undo still removes C after a serve");

        check(queue.undoLastRegistration().getId().equals("B"), "undo removes B");
        check(queue.undoLastRegistration().getId().equals("A"), "undo removes A, even though A was already served");
        check(queue.getServed().isEmpty() && queue.isEmpty(), "everything is removed once the stack is empty");
        check(queue.undoLastRegistration() == null, "undo returns null when there is nothing left");
    }

    private static void shortestRouteUsesFewestCorridors() {
        section("Hospital map (graph): shortest route with breadth-first search");
        HospitalMap map = new HospitalMap();
        map.addCorridor("Entrance", "Triage");
        map.addCorridor("Triage", "Waiting Room");
        map.addCorridor("Triage", "Pharmacy");
        map.addCorridor("Waiting Room", "X-Ray");
        map.addCorridor("X-Ray", "Ward A");
        map.addCorridor("Pharmacy", "Ward A");
        map.addRoom("Morgue"); // a room with no corridors

        check(map.shortestPath("Entrance", "Ward A").equals(List.of("Entrance", "Triage", "Pharmacy", "Ward A")),
                "shortest route Entrance to Ward A is through Pharmacy (3 corridors, not 4)");
        check(map.shortestPath("Ward A", "Entrance").equals(List.of("Ward A", "Pharmacy", "Triage", "Entrance")),
                "corridors work in both directions");
        check(map.shortestPath("Triage", "Triage").equals(List.of("Triage")),
                "route from a room to itself is just that room");
        check(map.shortestPath("Entrance", "Morgue").isEmpty(), "no route to an unconnected room is empty");
        check(map.shortestPath("Entrance", "Car Park").isEmpty(), "an unknown room gives an empty route");
    }

    private static void saveAndLoadKeepPatients() {
        section("Save and load patients (text file, java.nio.file)");
        try {
            Path dir = Files.createTempDirectory("pulsequeue-test");
            Path file = dir.resolve("patients.txt");

            PatientQueue original = sampleQueue();
            original.serveNext(); // A is served
            PatientStore.save(file, original);

            PatientQueue restored = new PatientQueue();
            PatientStore.LoadResult result = PatientStore.load(file, restored);
            check(result.ok() && result.loaded() == 5 && result.skipped() == 0,
                    "all 5 patients are loaded and nothing is skipped");
            check(restored.size() == 4 && restored.getServed().size() == 1,
                    "4 waiting and 1 served patient are restored");
            check(restored.getServed().get(0).patient().getId().equals("A"),
                    "the served patient is still A");
            List<String> ids = restored.inOrder().stream().map(Patient::getId).toList();
            check(ids.equals(List.of("D", "C", "B", "E")), "waiting order is kept (got " + ids + ")");
            check(restored.peek().getId().equals("D"), "D is still next after loading");
            check(!restored.validateRegistration("A", "Again", Priority.LOW).isEmpty(),
                    "A's ID is still taken after loading");
            check(restored.undoLastRegistration().getId().equals("E"),
                    "undo works after loading and removes E, the newest arrival");

            PatientQueue missing = new PatientQueue();
            PatientStore.LoadResult none = PatientStore.load(dir.resolve("no-such-folder").resolve("x.txt"), missing);
            check(none.ok() && none.loaded() == 0 && missing.isEmpty(),
                    "a missing file loads as an empty queue without crashing");

            Path notASave = dir.resolve("notes.txt");
            Files.writeString(notASave, "this is not a save file");
            PatientQueue wrongFile = new PatientQueue();
            check(!PatientStore.load(notASave, wrongFile).ok() && wrongFile.isEmpty(),
                    "a file without the PulseQueue header is reported as an error");

            Path damaged = dir.resolve("damaged.txt");
            Files.write(damaged, List.of(
                    "PulseQueue patients v1",
                    "WAITING\tX1\tValid Name\tHIGH\t1\t",
                    "WAITING\tX2\tBroken line",
                    "SERVED\tX3\tName\tLOW\t2\tnot-a-time",
                    "WAITING\tX1\tDuplicate ID\tLOW\t3\t"));
            PatientQueue partial = new PatientQueue();
            PatientStore.LoadResult half = PatientStore.load(damaged, partial);
            check(half.ok() && half.loaded() == 1 && half.skipped() == 3,
                    "broken and duplicate lines are skipped and the good line is kept");
        } catch (IOException e) {
            check(false, "save and load threw an unexpected error: " + e.getMessage());
        }
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("== " + title);
    }

    private static void check(boolean condition, String description) {
        if (condition) {
            passed++;
            System.out.println("  PASS  " + description);
        } else {
            failed++;
            System.out.println("  FAIL  " + description);
        }
    }

    private static boolean hasErrorContaining(List<String> errors, String text) {
        return errors.stream().anyMatch(e -> e.contains(text));
    }

    private static boolean throwsIllegalArgument(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }
}
