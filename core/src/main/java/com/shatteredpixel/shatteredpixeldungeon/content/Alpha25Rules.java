// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
/** Provisional balance for the spring, independent of engine state. */
public final class Alpha25Rules {
    private Alpha25Rules(){}
    private static int level(int n){return Math.max(0,Math.min(10,n));}
    public static int springCapacity(int n){return 2+level(n)/2;}
    public static int springTurns(int n){return 12-level(n)/2;}
    public static int springKills(int n){return 5+level(n)*2;}
    public static float springProgress(float previous,int n){return previous+1f/springTurns(n);}
    public static boolean springReady(float progress){return progress>=.99999f;}
}
