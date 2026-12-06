// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.content.AlienContent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.JDollarPage;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import java.util.ArrayDeque;

/** Chapter distribution is independent of regional variants, seeds and combat RNG. */
public final class JDollarNotePlacement {
    private JDollarNotePlacement(){}
    public static String chapter(int depth,int branch){
        if(branch==AlienContent.BRANCH){if(depth==21)return "compiler";if(depth==23)return "security";return null;}
        if(branch!=0)return null;
        switch(depth){case 1:return "intro";case 6:return "io";case 11:return "objects";
            case 16:return "expressions";case 17:return "control";case 18:return "components";default:return null;}
    }
    public static void place(Level level){
        if(level.jdollarPagePlaced||Dungeon.daily||Dungeon.dailyReplay||Dungeon.debugRun)return;
        String key=chapter(Dungeon.depth,Dungeon.branch);if(key==null)return;
        if(Document.JDOLLAR_STANDARD.isPageFound(key)){level.jdollarPagePlaced=true;return;}
        for(Heap heap:level.heaps.valueList())for(Item item:heap.items)
            if(item instanceof JDollarPage&&key.equals(((JDollarPage)item).page())){level.jdollarPagePlaced=true;return;}
        // Search only walkable cells connected to the entrance, excluding traps and heaps.
        int start=level.entrance();if(start<0||start>=level.length())return;
        boolean[] visited=new boolean[level.length()];ArrayDeque<Integer> queue=new ArrayDeque<>();
        queue.add(start);visited[start]=true;
        int[] dx={1,-1,0,0},dy={0,0,1,-1};
        while(!queue.isEmpty()){
            int p=queue.removeFirst();
            if(safe(level,p)){
                JDollarPage page=new JDollarPage();page.page(key);
                Heap heap=new Heap();heap.pos=p;heap.items.add(page);level.heaps.put(p,heap);
                level.jdollarPagePlaced=true;return;
            }
            int x=p%level.width(),y=p/level.width();
            for(int i=0;i<4;i++){
                int nx=x+dx[i],ny=y+dy[i];if(nx<0||nx>=level.width()||ny<0||ny>=level.height())continue;
                int n=nx+ny*level.width();if(!visited[n]&&level.insideMap(n)&&level.passable[n]&&!level.solid[n]&&!level.pit[n]&&!level.avoid[n]){visited[n]=true;queue.addLast(n);}
            }
        }
    }
    private static boolean safe(Level l,int p){return l.insideMap(p)&&l.passable[p]&&!l.solid[p]&&!l.pit[p]&&!l.avoid[p]
            &&l.getTransition(p)==null&&l.heaps.get(p)==null&&l.traps.get(p)==null&&l.plants.get(p)==null&&l.findMob(p)==null
            &&(Dungeon.hero==null||Dungeon.level!=l||Dungeon.hero.pos!=p);}
}
