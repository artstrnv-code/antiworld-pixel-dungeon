// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ReactorMobs;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import java.util.*;
/** Shared liquid operations; ordinary floor geometry, not transient blobs. */
public final class ReactorLiquids {
    public static final int PULL_RADIUS=8;
    private ReactorLiquids(){}
    public static boolean liquid(int t){return t>=Terrain.ELECTROMEN&&t<=Terrain.GRAVITY_FLUID;}
    public static boolean floor(int t){return t==Terrain.EMPTY||t==Terrain.EMPTY_DECO||t==Terrain.EMPTY_SP||t==Terrain.ENERGY_REMAINS||liquid(t);}
    public static boolean put(Level l,int p,int t){
        if(!l.insideMap(p)||!floor(l.map[p])||l.getTransition(p)!=null||(!liquid(t)&&t!=Terrain.EMPTY_DECO))return false;
        Level.set(p,t,l);if(l==Dungeon.level)GameScene.updateMap(p);return true;
    }
    public static void moved(Char ch){if(Dungeon.level instanceof ReactorLevel){((ReactorLevel)Dungeon.level).markMoved(ch.id());contact(ch);}}
    public static void contact(Char ch){
        if(!ch.isAlive()||ch.flying||ch.pos<0||ch.pos>=Dungeon.level.length())return;
        int tile=Dungeon.level.map[ch.pos];
        if(tile==Terrain.ELECTROMEN)ch.damage(10,new ElectricalContact());
        if(tile==Terrain.REACTOR_WASTE && !(ch instanceof ReactorMobs.Atomic)&&!(ch instanceof ReactorMobs.Cleaner))Buff.affect(ch,Ooze.class).set(8f);
    }
    /** End of a global hero action: every stationary, movable character is pulled at most once. */
    public static void pull(ReactorLevel l,Set<Integer> moved){
        ArrayList<Integer> pools=new ArrayList<>();for(int p=0;p<l.length();p++)if(l.map[p]==Terrain.GRAVITY_FLUID)pools.add(p);
        if(pools.isEmpty())return;
        for(Char ch:new ArrayList<Char>(Actor.chars())){
            if(!ch.isAlive()||ch.rooted||ch.properties().contains(Char.Property.IMMOVABLE)||moved.contains(ch.id()))continue;
            int nearest=-1,dist=PULL_RADIUS+1;
            for(int p:pools){int d=l.distance(ch.pos,p);if(d<dist){nearest=p;dist=d;}}
            if(nearest<0||dist==0)continue;
            int best=-1;double score=Double.MAX_VALUE;int x=nearest%l.width(),y=nearest/l.width();
            for(int p:AlienGeometry.square(ch.pos,1,l.width(),l.height())){
                if(!l.insideMap(p)||p==ch.pos||!l.passable[p]||l.solid[p]||l.pit[p]||l.distance(p,nearest)>=dist||Actor.findChar(p)!=null||l.getTransition(p)!=null)continue;
                if(ch.properties().contains(Char.Property.LARGE)&&!l.openSpace[p])continue;
                double s=Math.hypot(p%l.width()-x,p/l.width()-y);if(s<score){score=s;best=p;}
            }
            if(best>=0){ch.move(best,false);if(ch.sprite!=null)ch.sprite.place(ch.pos);}
        }
        Dungeon.observe();
    }
    public static class ElectricalContact{}
}
