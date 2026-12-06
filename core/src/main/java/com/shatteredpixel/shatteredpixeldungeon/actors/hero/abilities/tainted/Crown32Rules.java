package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted;

import java.util.ArrayList;
import java.util.List;

/** Balance and map geometry, without any dependency on the game engine. */
public final class Crown32Rules {
    private Crown32Rules() {}
    public static final int BLOOD_COST=90, MEAT_COST=14, WIND_COST=51, THORN_COST=35, BOMB_COST=81, RUSH_COST=48;
    public static final int MEAT_TURNS=2, BOMB_TURNS=10, WIND_RADIUS=3, BLEED_STRENGTH=8, POISON_TURNS=5, SPORE_TURNS=3;
    public static int windDamage(int level){return 12+2*Math.max(1,level);}

    /** Orthogonal flood fill: no diagonal leaks through closed corners. Occupancy is irrelevant to connectivity. */
    public static List<Integer> connected(int w,int h,int start,boolean[] open){
        if(w<=0||h<=0||open.length!=w*h)throw new IllegalArgumentException("Invalid map");
        ArrayList<Integer> queue=new ArrayList<>();
        if(start<0||start>=open.length||!open[start])return queue;
        boolean[] seen=new boolean[open.length];seen[start]=true;queue.add(start);
        for(int i=0;i<queue.size();i++){
            int p=queue.get(i),x=p%w,y=p/w;
            if(x>0)add(p-1,open,seen,queue);
            if(x+1<w)add(p+1,open,seen,queue);
            if(y>0)add(p-w,open,seen,queue);
            if(y+1<h)add(p+w,open,seen,queue);
        }
        return queue;
    }
    private static void add(int p,boolean[] open,boolean[] seen,List<Integer> out){if(open[p]&&!seen[p]){seen[p]=true;out.add(p);}}

    /** Bresenham trajectory, independent of walls and visible-map data. */
    public static List<Integer> line(int w,int from,int to){
        ArrayList<Integer> cells=new ArrayList<>();
        int x=from%w,y=from/w,tx=to%w,ty=to/w,dx=Math.abs(tx-x),dy=-Math.abs(ty-y),sx=x<tx?1:-1,sy=y<ty?1:-1,err=dx+dy;
        while(true){cells.add(x+y*w);if(x==tx&&y==ty)break;int e=2*err;if(e>=dy){err+=dy;x+=sx;}if(e<=dx){err+=dx;y+=sy;}}
        return cells;
    }
}
