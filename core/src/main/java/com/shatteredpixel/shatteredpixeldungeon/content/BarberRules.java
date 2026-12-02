package com.shatteredpixel.shatteredpixeldungeon.content;
/** Shared pure combat and dialogue rules. No discontinuous combat phases. */
public final class BarberRules {
    public static final int HP=600, KNIFE_WARNING=2;
    private BarberRules(){}
    public static int group(int encounter){return encounter<=1?1:encounter<=5?2:3;}
    public static int introCount(int group){return group==1?2:1;}
    public static int lineCount(int group){return group==1?13:6;}
    public static int dueLines(int group,int turn,int hp,int ht){int n=lineCount(group);return Math.min(n,Math.max(1+turn/3,(int)Math.floor(n*(1-Math.max(0,hp)/(double)Math.max(1,ht)))));}
    public static int knifeChance(int hp,int ht){return 12+(int)(18*(1-hp/(double)ht));}
    public static int invisChance(int hp,int ht){return 5+(int)(15*(1-hp/(double)ht));}
    public static int teleportCooldown(int hp,int ht){return 8+(int)(5*hp/(double)ht);}
}
