package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
/** Balance constants isolated from the runtime. */
public final class TaintedRogueRules {
    private TaintedRogueRules() {}
    public static final float PHYSICAL_FACTOR=.75f;
    public static final int TURNS_PER_CHARGE=8;
    public static final int START_CHARGES=6;
    public static final float RECHARGE_FACTOR=2f;
    public static float hungerFactor(int points){return 1f+.25f*points;}
    public static float meatFactor(int points){return points==0?1f:1.15f+.05f*points;}
    public static final int ATTACK_HUNGER=15, PICKUP_HUNGER=8, CHEST_HUNGER=20;
    public static final float CALL_CHANCE=.02f;
    public static float spawnChance(int points){return .15f+.10f*points;}
    public static int spawnCount(int points){return points>=3?2:1;}
    public static float fearChance(int points){return points==0?0:.05f+.05f*points;}
    public static int armor(int points,int turns){return points*Math.min(5,Math.max(0,turns));}
    public static float survival(int points){return .10f*points;}
    public static int cap(int level,boolean bloodied){return bloodied?level+START_CHARGES:Math.min(level+START_CHARGES,10);}
}
