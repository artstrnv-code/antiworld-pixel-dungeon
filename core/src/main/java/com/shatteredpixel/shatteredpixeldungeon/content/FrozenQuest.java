// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
/** Quest variant factory. Native Ghost.Quest owns the serialized rewards and stage. */
public final class FrozenQuest {
    private FrozenQuest(){}
    public static Ghost npc(SewerLevel level){return level instanceof FrozenSewerLevel?new ChainedSkeleton():new Ghost();}
    public static Mob target(int type){switch(type){case 2:return new PetrifiedTrickster();case 3:return new SteelCrab();default:return new FrozenRat();}}
    public static int spawnCell(Level level,Mob boss,Ghost npc){
        java.util.ArrayList<Integer> cells=new java.util.ArrayList<>();
        boolean[] reachable=new boolean[level.length()];java.util.ArrayDeque<Integer> q=new java.util.ArrayDeque<>();
        int start=com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.pos;reachable[start]=true;q.add(start);
        while(!q.isEmpty()){
            int p=q.remove();for(int o:new int[]{-1,1,-level.width(),level.width()}){
                int n=p+o;if(!level.insideMap(n)||reachable[n]||level.pit[n]||!level.passable[n]||(level.solid[n]&&level.map[n]!=Terrain.DOOR))continue;
                reachable[n]=true;q.add(n);
            }
        }
        for(int p=0;p<level.length();p++)if(reachable[p]&&level.insideMap(p)&&level.passable[p]&&!level.solid[p]&&!level.pit[p]&&level.findMob(p)==null&&p!=com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.pos&&level.getTransition(p)==null&&level.traps.get(p)==null&&level.heaps.get(p)==null){
            if(boss instanceof PetrifiedTrickster){boolean wall=false;for(int o:new int[]{-1,1,-level.width(),level.width()})if(level.solid[p+o])wall=true;if(!wall)continue;}
            cells.add(p);
        }
        return cells.isEmpty()?-1:com.watabou.utils.Random.element(cells);
    }
}
