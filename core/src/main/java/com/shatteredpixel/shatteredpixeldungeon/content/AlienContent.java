// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.AlienMobs;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
/** Optional route; native depth is a scaling coordinate, not physical depth. */
public final class AlienContent {
    public static final int BRANCH=63,FIRST=21,LAST=25,SAUCER_LAST=30,SAUCER_BRANCH=64,REACTOR_BRANCH=65,REACTOR_LAST=35;
    public static final String ENTRY="alien.enter",RETURN="alien.return",EXIT="alien.exit",BOSS="alien_guardian";
    private AlienContent(){}
    public static String floor(int d){return "alien."+d;}
    private static void link(String id,String from,String to,String anchor,boolean asc){RouteGame.registerRoute(new RouteRegistry.Route(id,from,to,anchor,asc?RouteRegistry.Direction.ASCEND:RouteRegistry.Direction.DESCEND,RouteRegistry.always()));}
    public static void register(){
        RouteGame.registerRegion("alien");for(int d=FIRST;d<=LAST;d++){final int depth=d;RouteGame.registerFloor(new RouteRegistry.Floor<>(floor(d),"alien",new RouteRegistry.Address(d,BRANCH),d==LAST,false,()->depth==LAST?new AlienLevel.Arena():new AlienLevel()));RouteGame.registerLocalFall(floor(d));}
        link(ENTRY,"city.16",floor(FIRST),"entry",false);link(RETURN,floor(FIRST),"city.16","alien.entry",true);
        for(int d=FIRST;d<LAST;d++){link("alien.down."+d,floor(d),floor(d+1),"entry",false);link("alien.up."+(d+1),floor(d+1),floor(d),"exit",true);}
        RouteGame.registerBoss(BOSS,floor(LAST));
        RouteGame.registerRegion("saucer");
        for(int d=LAST+1;d<=SAUCER_LAST;d++){final int depth=d;RouteGame.registerFloor(new RouteRegistry.Floor<>(floor(d),"saucer",new RouteRegistry.Address(d-5,SAUCER_BRANCH),d==SAUCER_LAST,false,()->depth==SAUCER_LAST?new SaucerLevel.Arena():new SaucerLevel()));RouteGame.registerLocalFall(floor(d));}
        link(EXIT,floor(LAST),floor(LAST+1),"entry",false);
        for(int d=LAST+1;d<SAUCER_LAST;d++)link("alien.down."+d,floor(d),floor(d+1),"entry",false);
        for(int d=LAST+1;d<=SAUCER_LAST;d++)link("alien.up."+d,floor(d),floor(d-1),"exit",true);
        RouteGame.registerBoss("old_commander",floor(SAUCER_LAST));
        RouteGame.registerRegion("reactor");
        for(int d=SAUCER_LAST+1;d<=REACTOR_LAST;d++){
            final int depth=d;
            RouteGame.registerFloor(new RouteRegistry.Floor<>(floor(d),"reactor",new RouteRegistry.Address(d-10,REACTOR_BRANCH),d==REACTOR_LAST,false,()->depth==REACTOR_LAST?new ReactorLevel.Arena():new ReactorLevel()));
            RouteGame.registerLocalFall(floor(d));

        }
        link("saucer.exit",floor(SAUCER_LAST),floor(SAUCER_LAST+1),"entry",false);
        for(int d=SAUCER_LAST+1;d<=REACTOR_LAST;d++)link("alien.up."+d,floor(d),floor(d-1),"exit",true);
        for(int d=SAUCER_LAST+1;d<REACTOR_LAST;d++)link("alien.down."+d,floor(d),floor(d+1),"entry",false);
        link("reactor.exit",floor(REACTOR_LAST),"city.16","alien.entry",true);
        RouteGame.registerBoss("last_survivor",floor(REACTOR_LAST));
        for(String boss:new String[]{BOSS,"old_commander","last_survivor"})
            com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame.registerDeferredMark(boss,"boss."+boss);
        GuardianRewards.register();
        CommanderRewards.register();
        LastSurvivorRewards.register();
        RouteGame.registerEntryMigration("city.16",AlienContent::placeTerminal);
    }
    public static void placeTerminal(Level l){
        if(!(l instanceof CityLevel)||Dungeon.depth!=16||Dungeon.branch!=0||!ContentGame.enabled())return;
        for(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m:l.mobs)if(m instanceof AlienMobs.Terminal)return;
        int p=freeNear(l,l.entrance(),true);if(p>=0){AlienMobs.Terminal m=new AlienMobs.Terminal();m.pos=p;l.mobs.add(m);}
    }
    private static int freeNear(Level l,int origin,boolean generation){int best=-1,dist=Integer.MAX_VALUE;for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p]&&!l.solid[p]&&l.getTransition(p)==null&&l.findMob(p)==null&&l.heaps.get(p)==null&&l.traps.get(p)==null&&l.plants.get(p)==null&&(generation||Actor.findChar(p)==null)&&l.map[p]==Terrain.EMPTY&&(Dungeon.level!=l||Dungeon.hero==null||Dungeon.hero.pos!=p)&&(!generation||l.openSpace[p])){int d=l.distance(p,origin);if(d<dist){dist=d;best=p;}}return best;}
    public static void open(Level l,AlienMobs.Terminal terminal){
        if(l!=Dungeon.level||Dungeon.hero==null||!Dungeon.hero.isAlive()||!l.mobs.contains(terminal)||!l.adjacent(terminal.pos,Dungeon.hero.pos))throw new IllegalArgumentException("terminal offline");
        if(Dungeon.daily||Dungeon.dailyReplay)throw new IllegalArgumentException("terminal unavailable in daily runs");
        for(LevelTransition t:l.transitions)if(ENTRY.equals(t.forkRoute))return;
        int p=freeNear(l,terminal.pos,false);if(p<0)throw new IllegalArgumentException("no free doorway cell");
        RouteGame.anchor(RouteGame.place(l,p,ENTRY),"alien.entry");Level.set(p,Terrain.EXIT,l);
        Game.runOnRenderThread(()->{if(Dungeon.level==l){GameScene.updateMap(p);Dungeon.observe();}});
    }
}
