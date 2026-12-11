package com.shatteredpixel.shatteredpixeldungeon.challenge;

/** Pure challenge rules. No dependency on rendering, game RNG or mutable world state. */
public final class ChallengeRules {
    private ChallengeRules() {}
    public static boolean fraud(int roll){return roll==0;}
    public static int revealUntil(int turn){return turn+1;}
    public static boolean revealed(int turn,int expiry){return expiry>=turn;}
    public static int mix(int x){
        x ^= x >>> 16; x *= 0x7feb352d; x ^= x >>> 15; x *= 0x846ca68b; return x ^ (x >>> 16);
    }
    /** Two disjoint groups alternate. Random choices inside each group guarantee a new appearance every turn. */
    public static int appearanceIndex(int seed,int turn,int count){
        if(count<=1)return 0;
        int split=count/2;
        int parity=(turn^seed)&1;
        int size=parity==0?split:count-split;
        int i=Math.floorMod(mix(seed+turn*0x9e3779b9+count*31),size);
        return parity==0?i:i+split;
    }
}
