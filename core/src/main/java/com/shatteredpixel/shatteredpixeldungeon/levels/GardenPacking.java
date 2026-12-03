// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/** Pure placement planner: connected thickets with unique cells and deterministic dungeon RNG. */
public final class GardenPacking {
    private GardenPacking() {}

    public static List<int[]> groups(int width,int height,boolean[] available,int target,IntUnaryOperator random){
        if(width<=0||height<=0||available.length!=width*height)throw new IllegalArgumentException("Invalid map");
        boolean[] free=available.clone();
        List<int[]> result=new ArrayList<>();
        int placed=0;
        while(placed<target){
            List<Integer> centers=new ArrayList<>(), corridors=new ArrayList<>();
            for(int c=0;c<free.length;c++)if(free[c]){
                centers.add(c);
                int x=c%width,y=c/width;
                // Every fourth group favors the three-cell-wide corridors of TearsLayout.
                if(x>=3&&y>=3&&((x-3)%12>=9||(y-3)%12>=9))corridors.add(c);
            }
            if(centers.isEmpty())break;
            List<Integer> pool=result.size()%4==0&&!corridors.isEmpty()?corridors:centers;
            int center=pool.get(random.applyAsInt(pool.size()));
            int wanted=Math.min(target-placed,6+random.applyAsInt(3));
            List<Integer> group=new ArrayList<>();
            group.add(center);free[center]=false;
            while(group.size()<wanted){
                List<Integer> frontier=new ArrayList<>();
                for(int c:group){
                    int x=c%width,y=c/width;
                    // Four-connected groups form actual barriers instead of scattered diagonal pairs.
                    if(x>0)add(frontier,free,c-1);
                    if(x+1<width)add(frontier,free,c+1);
                    if(y>0)add(frontier,free,c-width);
                    if(y+1<height)add(frontier,free,c+width);
                }
                if(frontier.isEmpty())break;
                int next=frontier.get(random.applyAsInt(frontier.size()));
                group.add(next);free[next]=false;
            }
            int[] cells=new int[group.size()];
            for(int i=0;i<cells.length;i++)cells[i]=group.get(i);
            result.add(cells);placed+=cells.length;
        }
        return result;
    }
    private static void add(List<Integer> frontier,boolean[] free,int c){
        if(free[c]&&!frontier.contains(c))frontier.add(c);
    }
}
