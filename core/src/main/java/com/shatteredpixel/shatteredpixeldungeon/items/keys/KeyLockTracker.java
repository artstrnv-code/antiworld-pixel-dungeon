package com.shatteredpixel.shatteredpixeldungeon.items.keys;

import java.util.TreeSet;

/** GPL-3.0-or-later. Per-floor activation for the Skeleton Key's excess-key cleanup. */
public final class KeyLockTracker {
    private final TreeSet<Integer> floors = new TreeSet<>();
    public void track(int depth, int branch) { floors.add(KeyFloor.id(depth, branch)); }
    public boolean tracks(int depth, int branch) { return floors.contains(KeyFloor.id(depth, branch)); }
    public void clear(int depth, int branch) { floors.remove(KeyFloor.id(depth, branch)); }

    public int[] snapshot() {
        int[] result = new int[floors.size()];
        int i = 0;
        for (int address : floors) result[i++] = address;
        return result;
    }
    public void restore(int[] addresses) {
        floors.clear();
        if (addresses != null) for (int address : addresses) floors.add(address);
    }

    /** Callers notify before the lock is changed, so exclude the lock just opened. */
    public static int remaining(int locks, boolean opening) {
        return Math.max(0, locks - (opening ? 1 : 0));
    }
}
