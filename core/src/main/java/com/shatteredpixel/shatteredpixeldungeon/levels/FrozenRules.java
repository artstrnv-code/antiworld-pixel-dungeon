// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

/** Pure balance/geometry rules shared by the environment and quest combat. */
public final class FrozenRules {
    public static final int CHAIN_RANGE = 20;
    private FrozenRules() {}
    public static int fireAfterTurn(int volume, boolean frozen) {
        return Math.max(0, volume - (frozen ? 2 : 1));
    }
    public static boolean canSpread(boolean frozen, int coin) {
        return !frozen || coin == 1;
    }
    /** Forward half of the two-cell Chebyshev neighbourhood, before checking walls. */
    public static boolean sweepCell(int dx, int dy, int x, int y) {
        return Math.abs(x) <= 2 && Math.abs(y) <= 2 && x*dx + y*dy > 0;
    }
    public static boolean chainLengthAllowed(int distance) {
        return distance >= 0 && distance <= CHAIN_RANGE;
    }
}
