// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
/** Pure encounter and balance rules, independent of rendering and save files. */
public final class PopulationIIIRules {
    public static final int FOAM_CHANCE = 24, LIMERICK_CHANCE = 12;
    public static final int ARCANA_REQUIRED = 3;
    private PopulationIIIRules() {}
    public static boolean solarStart(int hour, int minute) {
        int m = hour * 60 + minute;
        return m >= 719 && m <= 721;
    }
    public static boolean laterDay(int first, int now) { return first > 0 && now != first; }
    public static boolean exactChallenges(int actual, int required) { return actual == required; }
    public static int shadowHP(int level) { return 8 + 3 * Math.max(1, level); }
    public static int shadowAttack(int level) { return 5 + Math.max(1, level); }
    public static int shadowDefense(int level) { return 3 + Math.max(1, level); }
    public static int shadowMinDamage(int level) { return 2 + Math.max(1, level) / 2; }
    public static int shadowMaxDamage(int level) { return 4 + Math.max(1, level); }
    public static int pendantDamage(int damage, int bonus) {
        if (damage <= 0 || bonus <= 0) return damage;
        return Math.round(damage * (1f + .11f * bonus));
    }
}
