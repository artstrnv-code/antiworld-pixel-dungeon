package com.shatteredpixel.shatteredpixeldungeon.content;
import java.util.*;
/** Pure rules, independent of rendering, saving and game objects. */
public final class VoidRules {
    private VoidRules() {}
    public static final float ENTRY_CHANCE=.99f, PETRIFY_CHANCE=.15f, CURSE_CHANCE=.12f;
    public static boolean eligible(boolean unlocked, int hp, int max, int level, int upgrades, boolean jumped) {
        return unlocked && max>0 && 5L*hp>2L*max && (level>10 || upgrades>8) && jumped;
    }
    /** BFS across ordinary cells and paired portals. Returns first ordinary step, or -1. */
    public static int nextStep(int start,int goal,int width,boolean[] open,int[] portals) {
        if(start==goal || start<0 || goal<0 || start>=open.length || goal>=open.length) return -1;
        int[] first=new int[open.length]; Arrays.fill(first,-2); first[start]=-1;
        ArrayDeque<Integer> queue=new ArrayDeque<>();queue.add(start);
        while(!queue.isEmpty()){
            int at=queue.remove(); int x=at%width,y=at/width;
            for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
                if(dx==0&&dy==0)continue;
                int nx=x+dx,ny=y+dy;if(nx<0||nx>=width||ny<0||ny>=open.length/width)continue;
                int step=nx+ny*width;if(!open[step]&&step!=goal)continue;
                int dest=portals[step]>=0 && open[portals[step]] ? portals[step] : step;
                int move=at==start?step:first[at];
                if(step==goal||dest==goal)return move;
                if(first[dest]==-2){first[dest]=move;queue.add(dest);}
            }
        }
        return -1;
    }
}
