// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;

/** Optional detours have independent save addresses and do not replace native floors. */
public final class BonusRegionAPI {
    public static final String TANKS="feature.settling_tanks", FLESH="feature.pulsating_place";
    private BonusRegionAPI(){}
    public static void register(){
        add("settling_tanks",TANKS,"boss.yog","yog","sewers.5","prison.6",6,60,SettlingTanksLevel.class);
        add("pulsating_place",FLESH,"boss.barber","barber","city.20","halls.21",21,61,PulsatingPlaceLevel.class);
    }
    private static void add(String id,String unlock,String event,String mark,String from,String to,int depth,int branch,Class<? extends Level> type){
        MetaGame.registerUnlock(new MetaProgress.Unlock(unlock,e->event.equals(e.id)));
        MetaGame.registerMarkUnlock(unlock,mark);
        RouteGame.registerRegion(id);
        RouteGame.registerFloor(new RouteRegistry.Floor<>(id+".floor",id,new RouteRegistry.Address(depth,branch),false,false,()->com.watabou.utils.Reflection.newInstance(type)));
        RouteGame.registerRoute(new RouteRegistry.Route(id+".enter",from,id+".floor","entry",RouteRegistry.Direction.DESCEND,RouteRegistry.always()));
        RouteGame.registerRoute(new RouteRegistry.Route(id+".exit",id+".floor",to,"REGULAR_ENTRANCE",RouteRegistry.Direction.DESCEND,RouteRegistry.always()));
        RouteGame.registerLocalFall(id+".floor");
    }
    public static void bossDefeated(){
        RouteRegistry.Floor<Level> f=RouteGame.currentFloor();
        if(f==null||Dungeon.hero==null||!Dungeon.hero.isAlive()||Dungeon.daily||Dungeon.dailyReplay)return;
        String id,unlock;
        if(f.id.equals("sewers.5")){id="settling_tanks";unlock=TANKS;}
        else if(f.id.equals("city.20")){id="pulsating_place";unlock=FLESH;}
        else return;
        if(!ContentGame.enabled()||!MetaGame.isUnlocked(unlock))return;
        Level l=Dungeon.level;
        for(LevelTransition t:l.transitions)if((id+".enter").equals(t.forkRoute))return;
        int best=-1,dist=Integer.MAX_VALUE;
        for(int p=0;p<l.length();p++){
            if(!l.insideMap(p)||!l.passable[p]||l.solid[p]||l.getTransition(p)!=null||l.heaps.get(p)!=null||l.traps.get(p)!=null||l.plants.get(p)!=null||Actor.findChar(p)!=null)continue;
            if(l.map[p]!=Terrain.EMPTY&&l.map[p]!=Terrain.EMPTY_SP&&l.map[p]!=Terrain.EMPTY_DECO)continue;
            int d=l.distance(p,Dungeon.hero.pos); if(d<dist){dist=d;best=p;}
        }
        if(best<0)return;
        RouteGame.place(l,best,id+".enter");Level.set(best,Terrain.EXIT,l);
        final int cell=best;
        Game.runOnRenderThread(()->{if(Dungeon.level==l)GameScene.updateMap(cell);});
        GLog.i(Messages.get(BonusLevel.class,id+"_opens"));
    }
}
