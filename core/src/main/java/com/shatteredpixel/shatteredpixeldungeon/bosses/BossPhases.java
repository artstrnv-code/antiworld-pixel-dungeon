// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.bosses;

/** Sequential phase HP budgets. Overflow damage never skips a phase. */
public final class BossPhases {
    private final int[] health;
    private int index;
    public BossPhases(int... health) {
        if (health.length == 0) throw new IllegalArgumentException("No phases");
        this.health = health.clone();
        for (int hp : health) if (hp <= 0) throw new IllegalArgumentException("Invalid HP");
    }
    public int index() { return index; }
    public int maxHealth() { return health[index]; }
    public boolean advance() {
        if (index + 1 >= health.length) return false;
        index++; return true;
    }
    public void restore(int phase) {
        if (phase < 0 || phase >= health.length) throw new IllegalArgumentException("Invalid phase");
        index = phase;
    }
}
