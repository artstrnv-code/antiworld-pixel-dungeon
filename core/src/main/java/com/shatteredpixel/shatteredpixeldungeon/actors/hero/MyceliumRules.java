package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
/** Pure balancing policy. Weights are integer hundredths to avoid threshold rounding errors. */
public final class MyceliumRules {
    private MyceliumRules(){}
    public static int weight(int distance){return Math.max(10,200-19*Math.min(10,Math.abs(distance)));}
    public static int health(int units){return units/200;}
    public static int strength(int units){return units/2000;}
    public static int damage(int units){return units/1000;}
    public static int sporeDamage(int units){return 1+units/700;}
    public static int interval(int units){return Math.max(1,10-units/5000);}
    public static int cap(int passable){return passable*3/5;}
    public static int kind(int level,float roll){if(level>=5&&roll<.30f)return 1;if(level>=10&&roll<.60f)return 2;return 0;}
    public static int offspring(int level,float roll){return level>=12&&roll<.10f?2:1;}
    public static int hp(int kind,int level,boolean mother){int base=kind==0?22+2*(level-1):kind==1?16:kind==2?16+2*Math.max(0,level-10):40;return base*(mother?(level>=30?7:2):1);}
    public static boolean lazyEligible(boolean current,int enemies,int targets){return !current&&enemies>0&&targets>0;}
    public static float lazyProbability(float risk){return Math.max(0,Math.min(.03f,.00024f*risk));}
    public static float risk(int enemies,int rats){return enemies/(1f+.2f*rats);}
}
