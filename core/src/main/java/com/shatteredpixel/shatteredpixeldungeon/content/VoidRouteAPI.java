package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.VoidDecoration;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import java.util.*;

/** Registered routes use separate save addresses for each boss origin. No native floor is overwritten. */
public final class VoidRouteAPI {
    public static final String UNLOCK="feature.void", JUMP="void.jump";
    private static final Map<Integer,Origin> branches=new LinkedHashMap<>();
    private static final Map<String,Origin> origins=new LinkedHashMap<>();
    private VoidRouteAPI() {}
    public static final class Origin {
        public final int branch,start,sourceDepth,region;
        public final String source, prefix;
        public final boolean alternate;
        public final String[] exits;
        Origin(int branch,String source,int sourceDepth,boolean alternate,String... exits){
            this.branch=branch;this.source=source;this.sourceDepth=sourceDepth;this.alternate=alternate;
            this.start=Math.min(23,sourceDepth+1);this.region=Math.min(4,sourceDepth/5);
            this.prefix="void."+branch;this.exits=exits;
        }
        public String floor(int i){return prefix+".floor."+i;}
        public String link(int i){return prefix+".down."+i;}
        public String entry(){return prefix+".enter";}
        public String exit(int i){return prefix+".exit."+i;}
    }
    public static Origin origin(){return branches.get(Dungeon.branch);}
    public static boolean active(){return origin()!=null;}
    public static boolean anomalies(){return active() && Dungeon.depth<origin().start+3;}
    public static boolean curseRoll(){return anomalies() && Random.Float()<VoidRules.CURSE_CHANCE;}
    public static void register(){
        RouteGame.registerRegion("void");
        add(50,"sewers.5",5,false,"prison.6",RatCityContent.floor(6));
        add(51,"prison.10",10,false,"caves.11",GnomeContent.floor(11));
        add(52,"caves.15",15,false,"city.16",ForgeContent.floor(16));
        add(53,"city.20",20,false,"halls.21",CatacombContent.floor(21),MirrorContent.floor(21),"halls.25");
        add(54,"halls.25",25,false,"amulet_chamber.26",CatacombContent.floor(21),MirrorContent.floor(21),ParadiseContent.FLOOR);
        add(55,RatCityContent.floor(10),10,true,GnomeContent.floor(11),"caves.11");
        add(56,GnomeContent.floor(15),15,true,ForgeContent.floor(16),"city.16");
        add(57,ForgeContent.floor(20),20,true,CatacombContent.floor(21),"halls.21",MirrorContent.floor(21),ParadiseContent.FLOOR,"halls.25");
        add(58,CatacombContent.floor(25),25,false,"amulet_chamber.26",MirrorContent.floor(21),ParadiseContent.FLOOR);
        add(59,MirrorContent.floor(25),25,false,"amulet_chamber.26",CatacombContent.floor(21),ParadiseContent.FLOOR);
    }
    private static void add(int branch,String source,int depth,boolean alt,String... exits){
        Origin o=new Origin(branch,source,depth,alt,exits); branches.put(branch,o);origins.put(source,o);
        for(int i=0;i<4;i++){
            final int stage=i;
            RouteGame.registerFloor(new RouteRegistry.Floor<Level>(o.floor(i),"void",new RouteRegistry.Address(o.start+i,branch),i==2,false,()->new VoidLevel()));
            RouteGame.registerLocalFall(o.floor(i));
        }
        route(o.entry(),source,o.floor(0),"entry");
        for(int i=0;i<3;i++)route(o.link(i),o.floor(i),o.floor(i+1),"entry");
        for(int i=0;i<exits.length;i++){
            RouteRegistry.Floor<Level> dest=RouteGame.floor(exits[i]);
            String anchor=dest.address.branch>=2?"entry":"REGULAR_ENTRANCE";
            // Native Yog and the amulet chamber both expose a native entrance.
            route(o.exit(i),o.floor(3),exits[i],anchor);
        }
    }
    private static void route(String id,String from,String to,String anchor){
        RouteGame.registerRoute(new RouteRegistry.Route(id,from,to,anchor,RouteRegistry.Direction.DESCEND,RouteRegistry.always()));
    }
    /** Only deliberate falls between floors, not local pits or forced falls. */
    public static void jumped(){RouteGame.recordEvent(JUMP);}
    public static int equipmentScore(Hero h){
        Set<Item> seen=Collections.newSetFromMap(new IdentityHashMap<>());int score=0;
        for(Item item:h.belongings){if(item==null||!seen.add(item))continue;
            if(item instanceof ScrollOfUpgrade)score+=item.quantity();
            else if(item instanceof Wand || item.isEquipped(h))score+=item.level();
        }
        return score;
    }
    /** One roll per source boss floor, even across save/reload. */
    public static void bossDefeated(){
        RouteRegistry.Floor<Level> f=RouteGame.currentFloor();
        Origin o=f==null?null:origins.get(f.id);Hero h=Dungeon.hero;
        if(o==null||h==null||!h.isAlive()||Dungeon.daily||Dungeon.dailyReplay)return;
        String tried=o.prefix+".rolled";
        if(RouteGame.context().event(tried))return;
        RouteGame.recordEvent(tried);
        if(!VoidRules.eligible(ContentGame.unlockedForRun(UNLOCK),h.HP,h.HT,h.lvl,equipmentScore(h),RouteGame.context().event(JUMP)))return;
        if((Dungeon.extendedSeed==null?Random.Float():ContentGame.regionRoll("void.entry",f.address.storageKey()))>=VoidRules.ENTRY_CHANCE)return;
        Level l=Dungeon.level;int best=-1,distance=Integer.MAX_VALUE;
        for(int cell=0;cell<l.length();cell++){
            if(!l.insideMap(cell)||(l.map[cell]!=Terrain.EMPTY&&l.map[cell]!=Terrain.EMPTY_SP&&l.map[cell]!=Terrain.EMPTY_DECO)||!l.passable[cell]||l.getTransition(cell)!=null||l.heaps.get(cell)!=null||Actor.findChar(cell)!=null)continue;
            if(l.traps.get(cell)!=null||l.plants.get(cell)!=null)continue;
            int d=l.distance(cell,h.pos)+(l.heroFOV[cell]?0:l.length());if(d<distance){distance=d;best=cell;}
        }
        if(best<0)return;
        RouteGame.place(l,best,o.entry());Level.set(best,Terrain.EXIT,l);
        VoidDecoration tile=new VoidDecoration(0);tile.pos(best,l);l.customTiles.add(tile);
        final int cell=best;com.watabou.noosa.Game.runOnRenderThread(()->{if(Dungeon.level==l){GameScene.add(tile,false);GameScene.updateMap(cell);}});
        GLog.i(Messages.get(VoidLevel.class,"portal_appears"));
    }
    /** Keep hunting across disconnected islands without giving ranged attacks line of sight through walls. */
    public static boolean hasPortal(){
        if(Dungeon.level==null)return false;
        RouteRegistry.Floor<Level> f=RouteGame.currentFloor();Origin o=f==null?null:origins.get(f.id);
        if(o==null)return false;for(LevelTransition t:Dungeon.level.transitions)if(o.entry().equals(t.forkRoute))return true;
        return false;
    }
    public static void endingChoice(Runnable finish,Runnable explore){
        if(!hasPortal()){finish.run();return;}
        com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(
            Messages.get(VoidLevel.class,"ending_title"),Messages.get(VoidLevel.class,"ending_prompt"),Messages.get(VoidLevel.class,"ending_finish"),Messages.get(VoidLevel.class,"ending_explore")){
            @Override protected void onSelect(int i){if(i==0)finish.run();else explore.run();}
            @Override public void onBackPressed(){super.onBackPressed();explore.run();}
        });
    }
    public static int pursuit(Char ch,int goal){
        return Dungeon.level instanceof VoidLevel?((VoidLevel)Dungeon.level).nextStep(ch,goal):-1;
    }
    public static void teleport(Char ch){if(Dungeon.level instanceof VoidLevel)((VoidLevel)Dungeon.level).portal(ch);}
}
