// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
/** Independent optional route; native prison still starts at depth six. */
public final class JasgContent {
    public static final int BRANCH=62, FIRST=6, LAST=10;
    public static final String ENTRY="jasg.enter", RETURN="jasg.return", EXIT="jasg.leave", BOSS="jasg_player";
    public static final String URL="https://art-68.itch.io/just-a-snow-game";
    private JasgContent(){}
    public static String floor(int d){return "jasg."+d;}
    public static String down(int d){return "jasg.down."+d;}
    public static String up(int d){return "jasg.up."+d;}
    private static void route(String id,String from,String to,String anchor,boolean ascend){RouteGame.registerRoute(new RouteRegistry.Route(id,from,to,anchor,ascend?RouteRegistry.Direction.ASCEND:RouteRegistry.Direction.DESCEND,RouteRegistry.always()));}
    public static void register(){
        RouteGame.registerRegion("jasg");
        for(int d=FIRST;d<=LAST;d++){
            final int depth=d;
            RouteGame.registerFloor(new RouteRegistry.Floor<Level>(floor(d),"jasg",new RouteRegistry.Address(d,BRANCH),d==LAST,false,()->depth==LAST?new JasgBossLevel():new JasgLevel()));
            RouteGame.registerLocalFall(floor(d));
        }
        route(ENTRY,"sewers.5",floor(FIRST),"entry",false);
        route(RETURN,floor(FIRST),"sewers.5","jasg.entry",true);
        for(int d=FIRST;d<LAST;d++){route(down(d),floor(d),floor(d+1),"entry",false);route(up(d+1),floor(d+1),floor(d),"exit",true);}
        route(EXIT,floor(LAST),"prison.6","REGULAR_ENTRANCE",false);
        RouteGame.registerBoss(BOSS,floor(LAST));
        ContentGame.registerCraftedItem("item.winter_jacket",com.shatteredpixel.shatteredpixeldungeon.items.armor.WinterJacket.class);
        ContentGame.registerCraftedItem("item.snowball_maker",com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SnowballMaker.class);
    }
    public static void offer(String boss){
        if(!"ice_golem".equals(boss)||!DifficultyAPI.hard()||!ContentGame.enabled()||Dungeon.hero==null||!Dungeon.hero.isAlive()||Dungeon.daily||Dungeon.dailyReplay)return;
        Level l=Dungeon.level; for(LevelTransition t:l.transitions)if(ENTRY.equals(t.forkRoute))return;
        int best=-1,dist=Integer.MAX_VALUE;
        for(int c=0;c<l.length();c++)if(l.insideMap(c)&&l.passable[c]&&!l.solid[c]&&l.getTransition(c)==null&&l.heaps.get(c)==null&&l.traps.get(c)==null&&l.plants.get(c)==null&&Actor.findChar(c)==null&&(l.map[c]==Terrain.EMPTY||l.map[c]==Terrain.EMPTY_DECO||l.map[c]==Terrain.EMPTY_SP)){
            int d=l.distance(c,Dungeon.hero.pos);if(d<dist){best=c;dist=d;}
        }
        if(best<0)return;
        RouteGame.anchor(RouteGame.place(l,best,ENTRY),"jasg.entry");Level.set(best,Terrain.EXIT,l);
        final int cell=best;Game.runOnRenderThread(()->{if(Dungeon.level==l)GameScene.updateMap(cell);});GLog.i(Messages.get(JasgContent.class,"opens"));
    }
}
