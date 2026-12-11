package com.shatteredpixel.shatteredpixeldungeon.levels;

/** A lock can only depend on a previously available container. No cycles. */
public final class ChestDependencyGenerator {
    private ChestDependencyGenerator() {}
    /** For each ordered chest: -1 = unlocked, otherwise the index of the chest holding its key. */
    public static int[] predecessors(int[] rolls){
        int[] result=new int[rolls.length];
        for(int i=0;i<rolls.length;i++)result[i]=type(rolls[i],i>0)==0?-1:i-1;
        return result;
    }
    public static int type(int roll, boolean hasPredecessor) {
        if (!hasPredecessor || roll < 40) return 0;
        return roll < 75 ? 1 : 2;
    }
}
