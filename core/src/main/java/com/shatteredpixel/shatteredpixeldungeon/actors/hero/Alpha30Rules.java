package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
/** Pure balancing functions, independent of the game runtime. */
public final class Alpha30Rules {
    private Alpha30Rules() {}
    public static int jumpDamage(int level){return 2+Math.max(0,level);}
    public static float cleaver(int rank){return 1f+.25f*rank;}
    public static float ammunition(int rank){return .12f*rank;}
    public static float fuseRate(int distance){return Math.min(2f,.5f+.25f*Math.max(0,distance));}
    public static int mushroomHP(int rank){return rank<=0?0:1<<(rank-1);}
    public static int poisonTicks(int rank){return rank<=0?0:2*rank-1;}
    public static int permanentDamage(int grown){return Math.max(0,grown)/5;}
    public static float largeChance(int rank){return new float[]{0,.25f,.40f,.60f}[Math.max(0,Math.min(3,rank))];}
    public static int hiveKind(int rank,float roll){if(rank<=0)return 0;if(roll<.05f*(rank-1))return 2;if(roll<.05f*(2*rank-1))return 1;return 0;}
    public static float swarmFactor(int rank){return 1f-.25f*rank;}
    public static int steamDamage(int rank){return 2+2*rank;}
    /** ALPHA30 legacy fixed interval; live scheduling now uses BytecodeLogs.interval. */
    @Deprecated public static int bytecodeInterval(int rank){return rank>=2?50:100;}
}
