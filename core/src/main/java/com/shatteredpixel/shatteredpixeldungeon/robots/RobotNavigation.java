package com.shatteredpixel.shatteredpixeldungeon.robots;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.PathFinder;

import java.util.Arrays;

/** Per-robot owner telemetry. Never stores terrain, enemies or an unrestricted level map. */
final class RobotNavigation {
    private static final int CAPACITY = 32;
    private final int[] trail = new int[CAPACITY];
    private int size;

    /** Normal doors block sight and projectiles, but the level opens them on entry. */
    static boolean canEnter(int tile, boolean solid, boolean passable, boolean avoid, boolean pit, boolean flying) {
        if (solid && tile != Terrain.DOOR) return false;
        if (pit && !flying) return false;
        return passable || (flying && avoid);
    }

    // One sample per active turn, even when the program decides to wait or attack.
    void remember(int owner) {
        if (owner < 0 || (size > 0 && trail[size - 1] == owner)) return;
        if (size == CAPACITY) discard(1);
        trail[size++] = owner;
    }

    int[] snapshot() {
        return Arrays.copyOf(trail, size);
    }

    void restore(int[] saved) {
        size = 0;
        if (saved == null) return;
        for (int i = Math.max(0, saved.length - CAPACITY); i < saved.length; i++) remember(saved[i]);
    }

    private void discard(int count) {
        size -= count;
        System.arraycopy(trail, count, trail, 0, size);
    }

    /**
     * The owner is out of sight. Route to the newest reachable point of the owner's
     * trail, e.g. a door that has closed since the hero went through. The mask only
     * contains currently visible, unoccupied cells. A waypoint never overrides it.
     */
    int approach(int from, int owner, int width, boolean[] visiblePass, int[] tiles) {
        PathFinder.buildDistanceMap(from, visiblePass);
        for (int i = size - 1; i >= 0; i--) {
            int cell = trail[i];
            if (cell == from) {
                discard(i + 1);
                break;
            }
            if (cell >= 0 && cell < visiblePass.length && visiblePass[cell]
                    && PathFinder.distance[cell] != Integer.MAX_VALUE) {
                // A shortcut may have skipped older points. Never turn back to them.
                discard(i);
                return PathFinder.getStep(from, cell, visiblePass);
            }
        }

        // No trail yet (old save, fast owner). A reachable door can be to the side
        // of the straight line to the hero. Compute a route to it before stepping.
        int best = from;
        int closest = distance(from, owner, width);
        int door = -1;
        int doorCost = Integer.MAX_VALUE;
        for (int cell = 0; cell < visiblePass.length; cell++) {
            if (!visiblePass[cell] || PathFinder.distance[cell] == Integer.MAX_VALUE || cell == from) continue;
            int remaining = distance(cell, owner, width);
            int cost = PathFinder.distance[cell];
            if (remaining < closest || (remaining == closest && cost < PathFinder.distance[best])) {
                best = cell;
                closest = remaining;
            }
            if (tiles[cell] == Terrain.DOOR && cost + remaining < doorCost) {
                door = cell;
                doorCost = cost + remaining;
            }
        }
        if (door >= 0 && (best == from || distance(door, owner, width) <= closest)) best = door;
        return best == from ? -1 : PathFinder.getStep(from, best, visiblePass);
    }

    private static int distance(int a, int b, int width) {
        return Math.max(Math.abs(a % width - b % width), Math.abs(a / width - b / width));
    }
}
