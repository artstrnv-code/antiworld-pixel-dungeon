// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

/** Initial balance values, isolated for tuning without changing the item mechanics. */
public final class AlphaBalance {
    private AlphaBalance() {}
    public static final int SKULL_CHARGE_DAMAGE = 10;
    public static int skullLevelCost(int level) { return 30 + 10 * level; }
    public static int skullCapacity(int level) { return 2 + (Math.max(0, Math.min(10, level)) * 8) / 10; }
    public static final int SNACK_ENERGY = 3;
    public static final int SNACK_BUFF_TURNS = 10;
}
