// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
/** Numerical tuning kept separate from room geometry and engine actors. */
public final class RatCityRules {
    private RatCityRules(){}
    public static final int POTION_PRICE=600, POTION_ROLL_BOUND=5;
    public static int mobLimit(int depth){return 2*(5+depth%5);}
    public static float respawnCooldown(float base){return base/2.5f;}
    public static boolean stocksPotion(int roll){return roll==0;}
}
