// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

/** Deterministic balance rules, independent of game state and rendering. */
public final class GehennaBalance {
    private GehennaBalance() {}
    public static final int GOLEM_DAMAGE_REDUCTION = 30, RAT_DAMAGE_REDUCTION = 35;
    public static final int DASH_RANGE = 6, DASH_INTERVAL = 5, BEAR_TRAP_TURNS = 10;
    public static int bossDamage(int damage, int reductionPercent) {
        return damage <= 0 ? damage : Math.max(1, Math.round(damage * (100 - reductionPercent) / 100f));
    }
    public static float thiefSpeedMultiplier(int rage) {
        return 1f + .25f * Math.max(0, Math.min(4, rage));
    }
    public static int fireDuration(int duration, boolean gehenna) {
        return gehenna ? duration * 2 : duration;
    }
}
