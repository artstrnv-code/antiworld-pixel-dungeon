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

/** Ten floors on a distinct save address; permanent unlock comes from the Void victory. */
public final class TearsContent {
    public static final int BRANCH=5;
    public static final String UNLOCK="feature.city_of_tears", ENTER="tears.enter", RETURN="tears.return";
    public static final String KING="tear_king", GARDENER="gardener";
    private TearsContent(){}
    public static String floor(int d){return (d<=20?"tears.":"garden.")+d;}
    public static String down(int d){return "tears.down."+d;}
    public static String up(int d){return "tears.up."+d;}
    public static void register(){
        MetaGame.registerUnlock(new MetaProgress.Unlock(UNLOCK,e->"boss.vanishing".equals(e.id)));
        Alpha71.ICONS.put(UNLOCK,com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.SEALED_BUBBLE);
        RouteGame.registerMainProgressionBranch(BRANCH);
        ContentGame.registerCraftedItem("item.sealed_bubble",com.shatteredpixel.shatteredpixeldungeon.items.SealedBubble.class);
        RouteGame.registerRegion("tears"); RouteGame.registerRegion("garden");
        for(int d=16;d<=25;d++){
            final int depth=d;
            RouteGame.registerFloor(new RouteRegistry.Floor<Level>(floor(d),d<=20?"tears":"garden",new RouteRegistry.Address(d,BRANCH),d==20||d==25,false,
                    ()->depth==20?new TearKingLevel():depth==25?new GardenerBossLevel():depth<20?new CityOfTearsLevel():new GardenersTowerLevel()));
            RouteGame.registerLocalFall(floor(d));
        }
        route(ENTER,"caves.15",floor(16),"entry",false);
        route(RETURN,floor(16),"caves.15","tears.entry",true);
        for(int d=16;d<25;d++){
            route(down(d),floor(d),floor(d+1),"entry",false);
            if(d!=20)route(up(d+1),floor(d+1),floor(d),"exit",true);
        }
        RouteGame.registerBoss(KING,floor(20)); RouteGame.registerBoss(GARDENER,floor(25));
        for(String ending:new String[]{"garden_return","garden_symbiosis"})
            RouteGame.registerEnding(new RouteRegistry.Ending(ending,RouteRegistry.after("ending.ready."+ending)));
    }
    private static void route(String id,String from,String to,String anchor,boolean up){
        RouteGame.registerRoute(new RouteRegistry.Route(id,from,to,anchor,up?RouteRegistry.Direction.ASCEND:RouteRegistry.Direction.DESCEND,RouteRegistry.always()));
    }
    public static void offer(){
        RouteRegistry.Floor<Level> f=RouteGame.currentFloor();
        if(f==null||!"caves.15".equals(f.id)||!ContentGame.unlockedForRun(UNLOCK)||Dungeon.hero==null||!Dungeon.hero.isAlive())return;
        Level l=Dungeon.level;for(LevelTransition t:l.transitions)if(ENTER.equals(t.forkRoute))return;
        int best=-1,dist=Integer.MAX_VALUE;
        for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p]&&!l.solid[p]&&l.getTransition(p)==null&&l.heaps.get(p)==null&&l.plants.get(p)==null&&l.traps.get(p)==null&&Actor.findChar(p)==null&&(l.map[p]==Terrain.EMPTY||l.map[p]==Terrain.EMPTY_DECO||l.map[p]==Terrain.EMPTY_SP)){
            int d=l.distance(p,Dungeon.hero.pos);if(d<dist){dist=d;best=p;}
        }
        if(best<0)return;RouteGame.anchor(RouteGame.place(l,best,ENTER),"tears.entry");Level.set(best,Terrain.EXIT,l);
        final int cell=best;Game.runOnRenderThread(()->{if(Dungeon.level==l)GameScene.updateMap(cell);});
        GLog.i(Messages.get(TearsContent.class,"opens"));
    }
    public static void finish(String id){RouteGame.recordEvent("ending.ready."+id);RouteGame.finish(id,GardenerBossLevel.class);}
}
