package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
/** Costs and arithmetic are independent of the scene and the inventory. */
public final class MechanicalRules {
    private MechanicalRules(){}
    public static int cost(int n){return Math.max(1,(int)Math.ceil(Math.pow(Math.max(1,n),1.6)));}
    public static int[] price(int operation,int n){
        switch(operation){case 0:return new int[]{2,0,0,2};case 1:return new int[]{5,0,2,5};case 2:return new int[]{3,2,0,3};case 3:return new int[]{2,0,3,2};default:int c=cost(n);return new int[]{2*c,operation==7?c:0,operation==6?c:0,2*c};}
    }
    public static int weaponBonus(int tier,int level){return Math.max(1,(tier+Math.max(0,level)+1)/2);}
    public static float risk(int shortage){return (float)Math.pow(1.5,Math.max(0,shortage));}
    public static boolean strengthAllowed(int base){return base<20;}
}
