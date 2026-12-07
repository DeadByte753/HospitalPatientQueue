# PulseQueue

<p align="center"><img src="docs/logo.png" alt="PulseQueue logo" width="120"></p>

PulseQueue is a hospital patient queue for triage. It keeps the waiting room in priority order.

A desktop app that manages a hospital waiting room as a **priority queue**. Patients are registered with a triage priority (High, Medium or Low). The app always serves the most urgent patient next, and patients with equal priority are served in the order they arrived.

Built with **Java Swing**, using only the standard JDK. No external libraries.

![Dashboard](docs/dashboard.png)

## Features

- **Welcome screen**: the PulseQueue brand on a dark panel, a short introduction to the High / Medium / Low priorities, and a **Start** button that opens the dashboard.
- **Dashboard layout**: a dark sidebar with every action, a **Next in line** card that shows who will be served next (with a **Serve now** button), four statistic tiles, and the waiting and served tables side by side.
- **Register Patient**: a dialog with the patient ID, full name, and three priority cards to pick from. It checks that:
  - every field is filled in (spaces alone don't count);
  - the ID isn't already used by a waiting or served patient, ignoring case.

  If something is wrong, it lists every problem at the top of the dialog and keeps what you typed.
- **Waiting table**: Rank, Patient (avatar, name and ID), Priority and Status. **Rank 1** is the next patient to be served and is highlighted.
- **Serve Next Patient**: takes the next patient off the queue and marks them **Served**. The patient visibly moves from the waiting table to the served table over about one second.
- **Search Patient**: matches an exact ID or part of a name, ignoring case, in both waiting and served patients. Each match is shown as a card with its rank (if waiting) or time served, and its priority. If nothing matches, it shows **Not found**.
- **Display Served Patients**: patients in the order they were served, with the time each one was served.
- **Undo Registration**: removes the most recent registration, after asking for confirmation.
- **Statistics**: Total Registered, Waiting, Served and High priority (waiting). Total always equals Waiting + Served, and the numbers update after every action.
- **Empty-queue handling**: friendly empty states in the tables and the Next in line card, statistics at 0, and Serve Next shows "No patients are waiting" instead of failing.
- **Care team**: in the sidebar, each group member appears as a doctor, nurse or receptionist character with their name.
- **Save and load**: patients are saved to `patients.txt` when you exit and loaded again when you start.
- **Exit** asks for confirmation, and so does closing the window.

<p align="center"><img src="docs/welcome.png" alt="Welcome screen" width="480"></p>

## How the queue decides who is next

Patients are stored in a `java.util.PriorityQueue<Patient>` ordered by this comparator:

```java
Comparator.comparingInt((Patient p) -> p.getPriority().getRank())   // High=1, Medium=2, Low=3
          .thenComparingLong(Patient::getArrivalOrder);             // tie-break: earlier arrival first
```

| Priority | Rank | Color  |
|----------|------|--------|
| High     | 1    | Red    |
| Medium   | 2    | Orange |
| Low      | 3    | Green  |

- **Lower rank is served first.**
- **Ties are broken by `arrivalOrder`**, a number that goes up with every registration. Among patients with the same priority, the one who arrived first is served first.
- **Serving uses `poll()`**, which always removes the head of the queue.
- **The table uses a sorted copy.** A `PriorityQueue`'s iterator does *not* return elements in priority order, so the waiting table is never built by looping over the queue. `PatientQueue.inOrder()` copies the patients into a list and sorts it with the same comparator.

**Example:** register A (High), B (Low), C (Medium), D (High) and E (Low), in that order. They are served **A, D, C, B, E**.

## Complexity

In the table, **n** is the number of waiting patients and **s** is the number of served patients.

| Operation | Method | Time | Space (extra) | Plain explanation |
|-----------|--------|------|---------------|-------------------|
| Duplicate check | `isIdTaken` | O(n + s) | O(1) | It compares the ID with every waiting and served patient. |
| Register | `admit` | O(n + s) | O(1) | The duplicate check dominates, and then the patient is added to the heap in O(log n). |
| Insert | `waiting.add` (inside `admit`) | O(log n) | O(1) | The heap moves the new patient up to the right place. |
| Serve next | `serveNext` | O(log n) | O(1) | It removes the top of the heap and appends to the served list, which takes O(1) on average. |
| Sorted display | `inOrder` | O(n log n) | O(n) | It copies all waiting patients and sorts the copy. |
| Search waiting | `searchWaiting` | O(n log n) | O(n) | It sorts the waiting list first, then filters it. |
| Search served | `searchServed` | O(s) | O(s) in the worst case | It checks every served patient once. |

## Requirements

- **JDK 17 or newer.** The code uses records, switch expressions and `instanceof` pattern matching.

## How to run

From the project folder:

```bash
javac -d out src/pulsequeue/*.java
java -cp out pulsequeue.Main
```

## How to run the tests

The tests are a plain `main` method, so JUnit isn't needed. Each check prints `PASS` or `FAIL`, and the program exits with code 1 if anything fails.

```bash
javac -d out src/pulsequeue/*.java test/pulsequeue/*.java
java -cp out pulsequeue.PatientQueueTest
```

They cover:
- the serve order for A, B, C, D, E;
- that the ranking matches the serve order;
- rejection of duplicate IDs and blank fields;
- that serving from an empty queue is safe;
- zero statistics for an empty queue;
- the recursive count by priority;
- undo (last in, first out), also after loading;
- the shortest route on the hospital map;
- saving and loading, including missing and broken files.

## Project structure

```
HospitalPatientQueue/
├── src/pulsequeue/
│   ├── Main.java                 Entry point: applies the theme and opens the welcome screen
│   ├── WelcomeFrame.java         Opening screen: brand panel, introduction and Start button
│   ├── QueueFrame.java           Dashboard window: layout and every action
│   ├── Sidebar.java              Dark left panel: logo, actions, care team and Exit
│   ├── SidebarButton.java        Full-width sidebar button with an icon
│   ├── NextPatientCard.java      "Next in line" card with the Serve now button
│   ├── StatisticsPanel.java      Total Registered / Waiting / Served / High priority tiles
│   ├── StaffPanel.java           Care team list and the GROUP_MEMBERS names
│   ├── RegisterPatientDialog.java  Register dialog with priority cards and inline errors
│   ├── SearchResultsPanel.java   Search matches shown as cards
│   ├── WaitingTableModel.java    Rows and columns for the waiting table
│   ├── ServedTableModel.java     Rows and columns for the served table
│   ├── PatientRows.java          Lets a table cell find the patient on its row
│   ├── PatientTables.java        Table styling, patient cells, chips and empty states
│   ├── ServeAnimation.java       Moving card shown when a patient is served
│   ├── Theme.java                Shared colors and fonts
│   ├── Surface.java              White rounded panel with a soft shadow
│   ├── CardPanel.java            Card with a title, live count and description
│   ├── Pill.java                 Rounded label for counts, chips and messages
│   ├── StyledButton.java         Rounded buttons with hover, focus and disabled states
│   ├── NavIcon.java              Small line icons drawn in code
│   ├── PatientAvatar.java        Initials avatar tinted by priority
│   ├── PulseLogo.java            Logo drawn in code at any size, also the window icon
│   ├── PatientQueue.java         Priority queue, served history, search, validation, undo
│   ├── Patient.java              id, name, priority, arrivalOrder, status
│   ├── Priority.java             HIGH / MEDIUM / LOW with rank, label and color
│   ├── PatientStore.java         Saves and loads patients.txt
│   └── HospitalMap.java          Graph of rooms with a breadth-first shortest route
├── test/pulsequeue/
│   └── PatientQueueTest.java     Tests (main method, no JUnit)
└── docs/                         Logo (logo.png) and screenshots used in this README
```

## Adding your group members

Open `src/pulsequeue/StaffPanel.java` and edit the `GROUP_MEMBERS` list. Replace each placeholder with a full name and choose `DOCTOR`, `NURSE` or `RECEPTIONIST`:

```java
public static final List<Member> GROUP_MEMBERS = List.of(
        new Member("[Member 1 Full Name]", Role.DOCTOR),
        new Member("[Member 2 Full Name]", Role.NURSE),
        new Member("[Member 3 Full Name]", Role.RECEPTIONIST),
        new Member("[Member 4 Full Name]", Role.DOCTOR)
);
```

Add or remove lines to match the size of your group.
