package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
/** Pure numerical rules, independent of the dungeon runtime. */
public final class HereticRules {
    private HereticRules(){}
    public static int charm(int curses,int talent){return talent*(curses>=10?5:curses>=8?4:curses>=4?3:curses>=2?2:curses>=1?1:0);}
    public static float bloodChance(int talent){return talent<=0?0: (1+2*talent)/100f;}
    public static int capacity(int level){return Math.min(10,4+Math.max(0,level-1)/5);}
    public static float loot(int cursed,int debuffs,int talent){return 1+.05f*cursed+(talent>=2?.10f*debuffs:0);}
}
