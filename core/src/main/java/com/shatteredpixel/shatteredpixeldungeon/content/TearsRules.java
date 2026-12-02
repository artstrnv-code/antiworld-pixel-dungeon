// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
/** Tunable values and pure oxygen arithmetic. */
public final class TearsRules {
    public static final int OXYGEN=40, SMALL=10, SEALED=20, GUARD=4;
    private TearsRules(){}
    public static int refill(int current,int amount){return (int)Math.max(0,Math.min(OXYGEN,(long)current+amount));}
    public static int suffocation(int consecutive){return (int)Math.min(100000,Math.round(Math.pow(3,Math.max(0,consecutive-1)*.5)));}
}
