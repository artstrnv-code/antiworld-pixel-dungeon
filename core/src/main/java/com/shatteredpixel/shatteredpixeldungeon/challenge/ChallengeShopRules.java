package com.shatteredpixel.shatteredpixeldungeon.challenge;
/** Agreed curve for the tainted huntress, expressed as a probability. */
public final class ChallengeShopRules {
    private ChallengeShopRules(){}
    public static double hostility(int depth){
        int n=Math.max(0,Math.min(24,depth-1));
        if(n==24)return 1;
        return .0211449275362319*n+.000855072463768116*n*n;
    }
    public static boolean hostile(int depth,double roll){return roll<hostility(depth);}
}
