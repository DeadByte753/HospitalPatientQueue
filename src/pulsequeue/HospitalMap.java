package pulsequeue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A small graph of hospital rooms. Each room is a node, and each corridor is an edge
 * that connects two rooms in both directions. It is separate from the patient queue.
 */
public final class HospitalMap {
    // Adjacency list: for each room, the set of rooms you can walk to directly.
    private final Map<String, Set<String>> corridors = new HashMap<>();

    public void addRoom(String room) {
        corridors.computeIfAbsent(room, r -> new LinkedHashSet<>());
    }

    public void addCorridor(String fromRoom, String toRoom) {
        addRoom(fromRoom);
        addRoom(toRoom);
        corridors.get(fromRoom).add(toRoom);
        corridors.get(toRoom).add(fromRoom);
    }

    /**
     * Finds the route with the fewest corridors from start to goal, using breadth-first search.
     * Returns the rooms in order, including both ends, or an empty list if there is no route.
     */
    public List<String> shortestPath(String start, String goal) {
        if (!corridors.containsKey(start) || !corridors.containsKey(goal)) {
            return List.of();
        }

        // Queue: rooms waiting to be explored. The first room added is explored first,
        // so the search spreads out one corridor at a time, like ripples in water.
        Deque<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        // For each room reached, the room we came from. Used to rebuild the route.
        Map<String, String> cameFrom = new HashMap<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String room = queue.poll();
            if (room.equals(goal)) {
                return rebuildPath(cameFrom, start, goal);
            }
            for (String next : corridors.get(room)) {
                if (visited.add(next)) { // the first time we reach a room is the shortest way there
                    cameFrom.put(next, room);
                    queue.add(next);
                }
            }
        }
        return List.of(); // no corridor chain leads to the goal
    }

    // Walks back from the goal to the start, then reverses the list.
    private static List<String> rebuildPath(Map<String, String> cameFrom, String start, String goal) {
        List<String> path = new ArrayList<>();
        for (String room = goal; room != null; room = cameFrom.get(room)) {
            path.add(room);
        }
        Collections.reverse(path);
        return path;
    }
}
