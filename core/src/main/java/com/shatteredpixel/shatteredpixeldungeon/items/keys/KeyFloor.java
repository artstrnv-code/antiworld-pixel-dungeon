package com.shatteredpixel.shatteredpixeldungeon.items.keys;

/** GPL-3.0-or-later. Floor identity and conservative migration of depth-only key records. */
public final class KeyFloor {
    public static final int LEGACY = -1;
    private KeyFloor() {}

    public static int id(int depth, int branch) { return depth + 1000 * branch; }

    public static boolean matches(int depth, int branch, int otherDepth, int otherBranch) {
        return depth == otherDepth && branch == otherBranch;
    }

    /** Old SPD keys were native; APD 5.1 also recorded keys from alternate floors.
     * Use the generated addresses. If both routes were visited, prefer the saved
     * current address at that depth, then the native route (or the lowest visited
     * alternative if no native floor exists); never duplicate keys. */
    public static int legacyBranch(int depth, int savedDepth, int savedBranch, int[] generated) {
        int first = LEGACY;
        boolean nativeSeen = false, savedSeen = false;
        if (generated != null) for (int address : generated) {
            if (address % 1000 != depth) continue;
            int branch = address / 1000;
            if (branch == 1) continue; // old native side quests did not generate keys
            if (branch == 0) nativeSeen = true;
            if (branch == savedBranch) savedSeen = true;
            if (first == LEGACY || branch < first) first = branch;
        }
        if (savedDepth == depth && savedBranch >= 2 && (savedSeen || first == LEGACY)) return savedBranch;
        if (savedDepth == depth && savedBranch == 0 && nativeSeen) return 0;
        if (nativeSeen || first == LEGACY) return 0;
        return first;
    }
}
