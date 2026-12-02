// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

/** Pure tuning rules, shared by the AI and the CLI tests. */
public final class ShadowRules {
    public static final int DARK_VIEW = 2;
    public static final int INCUBUS_HP = 45;
    public static final int HEAL_AMOUNT = 10;
    public static final int HEAL_RANGE = 6;
    public static final int BOLT_MIN = 10, BOLT_MAX = 16;
    public static final float LEAP_STEALTH = 1f;
    private ShadowRules() {}

    public static int healAmount(int hp, int maxHp) {
        return hp <= 0 || hp >= maxHp ? 0 : Math.min(HEAL_AMOUNT, maxHp - hp);
    }
    public static boolean canHeal(boolean self, boolean living, boolean sameAlignment,
                                  boolean visible, int distance, int hp, int maxHp) {
        return !self && living && sameAlignment && visible && distance <= HEAL_RANGE
                && distance >= 0 && healAmount(hp, maxHp) > 0;
    }
    public static int darkView(int nativeView) { return Math.max(1, Math.min(DARK_VIEW, nativeView)); }
}
