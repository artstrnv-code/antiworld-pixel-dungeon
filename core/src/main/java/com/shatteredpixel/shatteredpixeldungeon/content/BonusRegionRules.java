// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
/** Preliminary tuning for the optional regions; no dependency on the engine. */
public final class BonusRegionRules {
    public static final int TANK_MOBS=18,FLESH_MOBS=24, EXTRA_CHESTS=10;
    public static final int PULSE_INTERVAL=12, GLOBAL_DAMAGE=3, LOCAL_DAMAGE=18, LOCAL_RADIUS=2;
    public static final int SLIME_DURATION=5, SLIME_DAMAGE=2, MORAL_DECAY_TURNS=8, MORAL_HIT_DENOMINATOR=3;
    private BonusRegionRules(){}
    public static int moralDamage(int hp,int stacks){return Math.min(Math.max(0,stacks),Math.max(0,hp-1));}
}
