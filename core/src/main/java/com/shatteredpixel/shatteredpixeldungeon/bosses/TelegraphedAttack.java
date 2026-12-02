// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.bosses;

import java.util.Arrays;

/** Immutable target snapshot: warnings and impacts always use the same cells. */
public final class TelegraphedAttack {
    public enum Kind { SHARD, ICICLES }
    public final Kind kind;
    private final int[] cells;
    public TelegraphedAttack(Kind kind, int[] cells) {
        if (kind == null || cells.length == 0) throw new IllegalArgumentException("Empty attack");
        this.kind = kind;
        this.cells = Arrays.stream(cells).distinct().toArray();
        for (int cell : this.cells) if (cell < 0) throw new IllegalArgumentException("Invalid cell");
    }
    public int[] cells() { return cells.clone(); }
    public boolean hits(int cell) {
        for (int target : cells) if (cell == target) return true;
        return false;
    }
    /** At least one normal turn, or one slow hero action, before the impact. */
    public static float warningTime(float heroCooldown) {
        return Math.max(1f, heroCooldown) + .01f;
    }
}
