# PulseQueue Pitch Script

**Length:** about 9 minutes for 14 slides
**Speakers:** Clouie (slides 1–4), Ellesha (5–6), Emmanuel (7–8), Justin (9–11), Xandie (12–14)

Each slide builds by itself, so wait for it to finish before you talk about the last item. Press the arrow key only to move to the next slide.

---

## Slide 1: Title (Clouie, 20 sec)

> Good morning, everyone. We are Clouie, Ellesha, Emmanuel, Justin and Xandie, and this is **PulseQueue**: a hospital triage queue built in Java Swing. Our goal is simple: the most urgent patient is always served first.

## Slide 2: The problem (Clouie, 40 sec)

> Picture an emergency room that uses a plain line, first come, first served. Patients A, B, C, D and E arrive in that order. Patient D is High priority, maybe chest pain, but in a plain line D waits behind B and C.
>
> In a hospital that delay can be dangerous. PulseQueue looks at priority first, so D is served second instead of fourth.

## Slide 3: The solution (Clouie, 30 sec)

> This is the PulseQueue dashboard. Every patient gets a triage priority: High, Medium or Low. The "next in line" card always shows who should be seen now, and the tables show who is waiting and who has been served.

## Slide 4: Rank first, then arrival time (Clouie, 45 sec)

> How does it decide? Two rules. First, rank: High beats Medium, and Medium beats Low. Second, if two patients have the same priority, the one who arrived first is served first. That keeps it fair.
>
> In code this is one comparator: compare by rank, then by arrival order. We pass it to Java's PriorityQueue, which is a binary heap. Adding a patient and serving the next one both take O(log n) time.

---

## Slide 5: Product tour (Ellesha, 40 sec)

> Thank you, Clouie. Here is a quick tour. The welcome screen shows our brand, the three priorities and a Start button. The register dialog has three priority cards and checks the input as you type. Search accepts an exact ID or part of a name, and the results show as cards with each patient's rank or the time they were served.

## Slide 6: Features (Ellesha, 45 sec)

> These are the six things the front desk needs.
> **Register** rejects blank fields and duplicate IDs.
> **Serve next** moves the patient to the served table.
> **Search** finds both waiting and served patients.
> **Undo** removes the last registration in case of a mistake.
> **Live statistics** show the total, waiting, served and high-priority counts.
> **Save and load** keep everything in patients.txt, so the queue survives a restart.
>
> Every action updates the tables and the statistics at once.

---

## Slide 7: Ten topics under the hood (Emmanuel, 50 sec)

> Thank you, Ellesha. Beyond the GUI, PulseQueue uses ten topics from our course:
> - a **priority queue** for triage;
> - a **stack** for undo;
> - a **FIFO queue** and a **graph** for the hospital map, using breadth-first search to find the shortest route between rooms;
> - **recursion** to count served patients by priority;
> - **maps and sets** for the map's adjacency list;
> - **sorting** for the waiting table;
> - **searching** for the search bar;
> - **streams** to check for duplicate IDs;
> - **file I/O** to save and load the queue.

## Slide 8: Serving stays fast (Emmanuel, 45 sec)

> Why a heap instead of sorting the whole list each time? This chart uses a log scale. With 10,000 waiting patients, serving the next one takes about **13 steps** with a heap. Sorting the same queue takes about **132,877 steps**.
>
> So the queue itself never sorts. Only the waiting table sorts a copy, and only for display.

---

## Slide 9: Complexity table (Justin, 50 sec)

> Thank you, Emmanuel. Here is every core operation and its cost:
> - **Serving** the next patient is O(log n), because it removes the top of the heap.
> - **Seeing who is next** is O(1), because we just read the top.
> - **Registering** is O(n + s), because the duplicate-ID check looks at every patient, waiting and served.
> - **Showing the waiting table** is O(n log n), because it copies and sorts the list.
> - **Undo** pops the stack in O(1), but removing that patient from the heap is O(n).
> - **The shortest route** on the map is O(V + E), because breadth-first search visits each room once.

## Slide 10: Where the code goes (Justin, 35 sec)

> The project has 4,118 lines of code. Most of it is screens and visuals. The part that actually runs the queue, the data and logic, is only **566 lines**, about 14 percent. It is small, and the **279 lines of tests** check it with 58 checks.

## Slide 11: Quality (Justin, 30 sec)

> On quality: all **58 out of 58** tests pass. We compile with every lint check on and get **zero warnings**. We use **zero outside libraries**, only standard JDK 17. The project has 29 files: 28 source files and 1 test file.

---

## Slide 12: Team (Xandie, 40 sec)

> Thank you, Justin. Each of us owns two topics:
> - Clouie: the priority queue and the stack.
> - Ellesha: the FIFO queue and the graph search.
> - Emmanuel: recursion, maps and sets.
> - Justin: sorting and searching.
> - I, Xandie, handled streams and file I/O.

## Slide 13: Even split (Xandie, 25 sec)

> The work is split evenly. Each member has between 771 and 936 lines, so everyone presents about a fifth of the project.

## Slide 14: Thank you (Xandie, 30 sec)

> You can try it yourself with the two commands on screen: compile with `javac`, then run `pulsequeue.Main`.
>
> To sum up, PulseQueue makes sure the most urgent patient is always served first, quickly and fairly. Thank you! We're happy to take your questions.

---

## Likely questions

| Question | Who answers | Short answer |
|---|---|---|
| Why not just sort a list? | Clouie | Sorting is O(n log n) every time. The heap serves in O(log n). |
| What if two patients have the same priority? | Clouie | The one who arrived first is served first, using arrivalOrder as the tie-break. |
| Why does undo cost O(n)? | Clouie | Popping the stack is O(1), but PriorityQueue.remove has to search the heap. |
| How does the map find a route? | Ellesha | Breadth-first search with a FIFO queue. The first time it reaches a room is the shortest way there. |
| Where is the recursion? | Emmanuel | countFrom calls itself with the next index. The base case returns 0 at the end of the list. |
| What if patients.txt is damaged? | Xandie | Broken or duplicate lines are skipped, and the good lines still load. Saving writes a temp file first, then moves it into place. |
