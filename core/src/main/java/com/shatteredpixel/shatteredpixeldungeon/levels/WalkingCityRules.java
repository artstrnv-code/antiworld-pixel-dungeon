package com.shatteredpixel.shatteredpixeldungeon.levels;
/** Engine-independent rules shared by event adapters and CLI tests. */
public final class WalkingCityRules {
    public static final int WAKE_RADIUS=5;
    private WalkingCityRules(){}
    public static boolean inWakeRange(int width,int origin,int cell){
        return Math.max(Math.abs(origin%width-cell%width),Math.abs(origin/width-cell/width))<=WAKE_RADIUS;
    }
}
