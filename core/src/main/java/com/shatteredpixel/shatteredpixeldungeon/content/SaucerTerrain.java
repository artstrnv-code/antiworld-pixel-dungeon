// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
import java.util.ArrayList;
/** Shared API: only explosions and explicitly authorised bone shots break these tiles. */
public final class SaucerTerrain {
    private SaucerTerrain(){}
    public static boolean breakable(int t){return t>=Terrain.SAUCER_GLASS&&t<=Terrain.SAUCER_GARDEN;}
    public static boolean clear(Level l,int p){return l.insideMap(p)&&l.map[p]==Terrain.EMPTY&&l.getTransition(p)==null&&Actor.findChar(p)==null&&l.heaps.get(p)==null&&l.plants.get(p)==null&&l.traps.get(p)==null;}
    private static boolean reachable(Level l,int start,int goal,int blocked){
        if(start==blocked||goal==blocked)return false;boolean[] seen=new boolean[l.length()];java.util.ArrayDeque<Integer> q=new java.util.ArrayDeque<>();seen[start]=true;q.add(start);
        while(!q.isEmpty()){int c=q.remove();if(c==goal)return true;for(int d:new int[]{-1,1,-l.width(),l.width()}){int n=c+d;if(n!=blocked&&l.insideMap(n)&&!seen[n]&&l.passable[n]&&!l.solid[n]){seen[n]=true;q.add(n);}}}return false;
    }
    public static boolean build(Level l,int p,int t){if(!breakable(t)||!clear(l,p))return false;
        if(l instanceof SaucerLevel&&Dungeon.hero!=null&&(!reachable(l,Dungeon.hero.pos,l.exit(),p)||!reachable(l,l.entrance(),l.exit(),p)))return false;Level.set(p,t,l);GameScene.updateMap(p);Dungeon.observe();return true;}
    public static boolean breakAt(Level l,int p,boolean bone){if(!l.insideMap(p))return false;int t=l.map[p];if(!breakable(t)||(bone&&t!=Terrain.SAUCER_GLASS&&t!=Terrain.SAUCER_PANEL))return false;
        Level.set(p,Terrain.EMPTY_DECO,l);GameScene.updateMap(p);
        if(t==Terrain.SAUCER_PANEL){int effect=Random.Int(3);if(effect==0){for(int c:AlienGeometry.square(p,1,l.width(),l.height())){Char ch=Actor.findChar(c);if(ch!=null)ch.damage(12,new PanelShock());}}
            else if(effect==1){for(Mob m:new ArrayList<>(l.mobs))if(l.distance(m.pos,p)<=8)m.beckon(p);}
            else if(l instanceof SaucerLevel&&!((SaucerLevel)l).arenaFloor()&&Actor.findChar(p)==null)HardBestiary.add(l,new SaucerMobs.Builder(),p,true);}
        Dungeon.observe();return true;
    }
    public static class PanelShock{}
}
