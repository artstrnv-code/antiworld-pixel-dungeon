package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted;
/** Balance constants for ALPHA33. */
public final class Crown33Rules {
    private Crown33Rules(){}
    public static final int SPRING=59, SMELT=100, WELD=28, HERESY=40, BLOOD=91, INJECTION=88;
    public static final int HUNGER=60, KILLS=5, TURNS=30;
    public static int potionCost(int cost,boolean discount){return discount?Math.max(0,cost-1):cost;}
    public static int smeltYield(int level){return 6+Math.max(0,level);}
    public static boolean injectionSurvives(int kills){return kills>=KILLS;}
    public static int discipleHP(int level){return 12+Math.max(1,level)*2;}
    public static int discipleDamage(int level){return 2+Math.max(1,level)/3;}
}
