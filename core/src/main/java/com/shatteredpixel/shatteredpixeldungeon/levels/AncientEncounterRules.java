package com.shatteredpixel.shatteredpixeldungeon.levels;

/** Pure rules reused by stasis events, large boss movement and autonomous tests. */
public final class AncientEncounterRules {
    private AncientEncounterRules() {}
    public static final int MAGMA_STEP_DAMAGE=12;
    public static boolean wakesMagmaOnDeparture(int from,int to,boolean flying,boolean miner){return from!=to&&!flying&&!miner;}
    public static int healthFloor(int phase,int maxHealth){return phase==1?maxHealth*2/3:phase==2?maxHealth/3:0;}
    /** 2x2 uses a top-left anchor; 3x3 uses a central anchor. */
    public static int[] footprint(int width,int height,int anchor,int size){
        if(width<3||height<3||anchor<0||anchor>=width*height||size<1)return new int[0];
        int offset=(size-1)/2, i=0;int[] result=new int[size*size];
        for(int y=0;y<size;y++)for(int x=0;x<size;x++){
            int xx=anchor%width+x-offset,yy=anchor/width+y-offset;
            if(xx<=0||yy<=0||xx>=width-1||yy>=height-1)return new int[0];
            result[i++]=xx+yy*width;
        }return result;
    }
}
