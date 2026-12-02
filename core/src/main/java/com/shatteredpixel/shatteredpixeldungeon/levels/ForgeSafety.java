package com.shatteredpixel.shatteredpixeldungeon.levels;

/** Pure conservative movement checks; independent of the game engine. */
public final class ForgeSafety {
    private ForgeSafety() {}
    public static boolean escape(int w, int h, boolean[] walkable, boolean[] hazard,
                                 boolean[] strike, int start, int steps) {
        if (start < 0 || start >= w*h) return false;
        boolean[] seen = new boolean[w*h];
        int[] queue = new int[w*h], distance = new int[w*h];
        int head=0, tail=0;
        queue[tail++]=start; seen[start]=true;
        while (head<tail) {
            int p=queue[head++];
            if (!hazard[p] && !strike[p] && walkable[p]) return true;
            if (distance[p]>=steps) continue;
            for(int dy=-1;dy<=1;dy++) for(int dx=-1;dx<=1;dx++) {
                if(dx==0&&dy==0)continue;
                int x=p%w+dx,y=p/w+dy;
                if(x<0||x>=w||y<0||y>=h)continue;
                int q=x+y*w;
                if(seen[q]||!walkable[q]||hazard[q])continue;
                // Do not rely on diagonal squeezing between two impassable cells.
                if(dx!=0&&dy!=0&&!walkable[p+dx]&&!walkable[p+dy*w])continue;
                seen[q]=true; distance[q]=distance[p]+1; queue[tail++]=q;
            }
        }
        return false;
    }
    public static boolean connected(int w,int h,boolean[] walkable,int start,int end) {
        if(end<0||end>=w*h)return false;
        boolean[] goal=new boolean[w*h];java.util.Arrays.fill(goal,true);goal[end]=false;
        return escape(w,h,walkable,new boolean[w*h],goal,start,w*h);
    }
}
