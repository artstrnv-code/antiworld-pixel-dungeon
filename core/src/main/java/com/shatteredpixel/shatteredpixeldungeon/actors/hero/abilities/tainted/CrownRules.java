package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted;

/** Central balance constants, independent of LibGDX and the game actor scheduler. */
public final class CrownRules {
    private CrownRules() {}
    public static final int THROW_COST=75, TRAIN_COST=100, CHAIN_COST=49, VESPENE_COST=43, BLADE_COST=65, TABLET_COST=73;
    public static final int CHAIN_TURNS=20, BLADE_TURNS=20, VENT_INTERVAL=3, TABLET_INTERVAL=50;
    public static final float BLADE_LOOT_FACTOR=1.5f;
    public static int bladeBonus(int level){return 5+Math.max(1,level);}
    public static float recharge(float charge,float time,float multiplier){return Math.min(100,charge+Math.max(0,time)*.2f*multiplier);}
    public static boolean affordable(float charge,float cost){return charge>=cost;}
}
