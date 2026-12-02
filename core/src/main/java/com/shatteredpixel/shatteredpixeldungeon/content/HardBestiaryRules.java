// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

/** Pure, testable balance functions for ALPHA19. Values are provisional. */
public final class HardBestiaryRules {
    private HardBestiaryRules() {}
    public static final float COMMON=.12f, RARE=.035f, ANT=.30f, JACK=.20f, INNER_EGG=.20f, ROTTEN_EGG=.08f;
    public static final int TRAIL_TURNS=3;
    public static boolean event(boolean hard,float roll,float probability){return hard&&roll<probability;}
    /** 0 keeps the native mob, 1 uses the common replacement, 2 the rare one. */
    public static int replacement(boolean hard,float roll,float common,float rare){
        if(!hard)return 0;
        if(roll<rare)return 2;
        return roll<rare+common?1:0;
    }
    public static int trailNext(int remaining){return Math.max(0,remaining-1);}
    public static int batMax(int normalMax){return Math.max(1,Math.round(normalMax*.6f));}
    public static int transformHealth(int hp,int oldMax,int newMax){return Math.max(1,Math.min(newMax,(int)((long)hp*newMax/Math.max(1,oldMax))));}
}
