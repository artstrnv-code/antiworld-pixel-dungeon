package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.watabou.utils.PathFinder;
import java.util.Arrays;
import java.util.PriorityQueue;

/** Hero-only routing policy. Terrain passability and perceived danger are independent. */
public final class HazardEscapePolicy {
    private HazardEscapePolicy() {}
    // Same neighbor preference as SPD: cardinal steps before diagonals.
    private static final int[] DX = {-1, 1, 0, 0, -1, 1, -1, 1};
    private static final int[] DY = {0, 0, -1, 1, -1, -1, 1, 1};

    private static final class Node implements Comparable<Node> {
        final int cell;
        final long cost;
        Node(int cell, long cost) { this.cell = cell; this.cost = cost; }
        @Override public int compareTo(Node other) { return Long.compare(cost, other.cost); }
    }

    /**
     * An ordinary route can leave danger but cannot enter it from a safe cell.
     * Among valid escape routes, minimize risky steps first, then total steps.
     * A confirmed route ignores danger, never terrain. An approach-only goal
     * may be occupied/solid (e.g. a locked door); callers stop adjacent to it.
     */
    public static PathFinder.Path find(int width, int height, int start, int goal,
                                       boolean[] walkable, boolean[] danger,
                                       boolean override, boolean approachOnly) {
        int size = width * height;
        if (width <= 0 || height <= 0 || walkable.length != size || danger.length != size)
            throw new IllegalArgumentException("map size mismatch");
        if (start < 0 || start >= size || goal < 0 || goal >= size || start == goal) return null;
        if (!approachOnly && (!walkable[goal] || (!override && danger[goal]))) return null;

        // Normal and forced routes have uniform cost; use a cheap reverse BFS.
        if (override || !danger[start])
            return shortest(width, height, start, goal, walkable, danger, override);

        // Dijkstra: size+1 outweighs the length of any simple route on this map.
        // No safe -> dangerous edge, so leaving a cloud never permits re-entry.
        long penalty = (long) size + 1;
        long[] best = new long[size];
        int[] previous = new int[size];
        Arrays.fill(best, Long.MAX_VALUE);
        Arrays.fill(previous, -1);
        PriorityQueue<Node> queue = new PriorityQueue<>();
        best[start] = 0;
        queue.add(new Node(start, 0));
        while (!queue.isEmpty()) {
            Node node = queue.remove();
            int from = node.cell;
            if (node.cost != best[from]) continue;
            if (from == goal) {
                PathFinder.Path result = new PathFinder.Path();
                for (int at = goal; at != start; at = previous[at]) result.addFirst(at);
                return result;
            }
            int x = from % width, y = from / width;
            for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                int nx = x + dx, ny = y + dy;
                if (nx < 0 || nx >= width || ny < 0 || ny >= height) continue;
                int to = ny * width + nx;
                boolean virtualGoal = approachOnly && to == goal;
                if (!walkable[to] && !virtualGoal) continue;
                boolean risky = danger[to] && !virtualGoal;
                if (!danger[from] && risky) continue;
                long cost = node.cost + 1 + (risky ? penalty : 0);
                if (cost < best[to]) {
                    best[to] = cost;
                    previous[to] = from;
                    queue.add(new Node(to, cost));
                }
            }
        }
        return null;
    }

    /** Reverse BFS preserves native tie-breaking without assuming a walled map border. */
    private static PathFinder.Path shortest(int width, int height, int start, int goal,
                                           boolean[] walkable, boolean[] danger, boolean override) {
        int size = walkable.length;
        int[] distance = new int[size];
        int[] queue = new int[size];
        Arrays.fill(distance, -1);
        int head = 0, tail = 0;
        queue[tail++] = goal;
        distance[goal] = 0;
        while (head < tail && distance[start] < 0) {
            int from = queue[head++];
            for (int i = 0; i < DX.length; i++) {
                int to = neighbor(width, height, from, i);
                if (to < 0 || distance[to] >= 0) continue;
                if (to != start && (!walkable[to] || (!override && danger[to]))) continue;
                distance[to] = distance[from] + 1;
                queue[tail++] = to;
            }
        }
        if (distance[start] < 0) return null;
        PathFinder.Path result = new PathFinder.Path();
        int at = start;
        while (at != goal) {
            for (int i = 0; i < DX.length; i++) {
                int to = neighbor(width, height, at, i);
                if (to >= 0 && distance[to] == distance[at] - 1) {
                    result.add(to);
                    at = to;
                    break;
                }
            }
        }
        return result;
    }

    private static int neighbor(int width, int height, int from, int direction) {
        int x = from % width + DX[direction], y = from / width + DY[direction];
        return x < 0 || x >= width || y < 0 || y >= height ? -1 : y * width + x;
    }

}
