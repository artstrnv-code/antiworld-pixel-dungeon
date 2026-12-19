// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm.game;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.content.ContentGame;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.journal.*;
import com.shatteredpixel.shatteredpixeldungeon.jpm.JpmLibraryRegistry;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.robots.RobotPart;
import com.shatteredpixel.shatteredpixeldungeon.robots.RobotRules;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.watabou.noosa.Game;
import com.watabou.utils.Reflection;
import java.lang.ref.WeakReference;
import java.lang.reflect.Modifier;
import java.util.*;
import static com.shatteredpixel.shatteredpixeldungeon.jpm.JpmArguments.*;

/** Release-safe game bridge. Only catalog classes and explicit operations are exposed. */
public final class JpmGameAPI {
    private static volatile WeakReference<Hero> invulnerable = new WeakReference<>(null);
    private final Hero owner;
    private final Level level;
    private final Map<String,Class<? extends Item>> items=new HashMap<>();
    private final Map<String,RobotRules.Part> robotParts=new HashMap<>();
    private final Map<String,Class<? extends Mob>> mobs=new HashMap<>();
    private final Map<String,Integer> terrain=new HashMap<>();
    private final Map<String,Class<? extends Buff>> buffs=new HashMap<>();
    private final Map<String,Destination> destinations=new HashMap<>();
    private Destination pending;
    private int effects;
    private static boolean extended(){return com.shatteredpixel.shatteredpixeldungeon.debug.DevToolsAPI.extendedNumbers();}
    private static final class Destination {
        final int depth,branch;final String variant;
        Destination(int d,int b,String v){depth=d;branch=b;variant=v;}
    }
    public static boolean available(){
        return Dungeon.hero!=null&&Dungeon.hero.isAlive()&&Dungeon.level!=null&&!Dungeon.daily&&!Dungeon.dailyReplay
                &&Dungeon.hero.ready&&Dungeon.hero.paralysed==0&&!Dungeon.hero.resting&&Dungeon.hero.curAction==null
                &&Actor.isCurrentOrIdle(Dungeon.hero)&&Game.scene() instanceof GameScene&&!Game.switchingScene();
    }
    public static boolean authorized(){return Dungeon.debugRun&&available();}
    public static boolean god(){return Dungeon.debugRun&&!Dungeon.daily&&!Dungeon.dailyReplay&&Dungeon.hero!=null&&invulnerable.get()==Dungeon.hero;}
    public static void resetGod(){invulnerable.clear();}
    public JpmGameAPI(){if(!authorized())throw new IllegalArgumentException("Game not ready");owner=Dungeon.hero;level=Dungeon.level;registerAddresses();}
    public boolean valid(){return owner==Dungeon.hero&&level==Dungeon.level&&authorized();}
    public void beginAction(){require();effects=0;pending=null;}
    private void require(){if(!valid())throw new IllegalArgumentException("Game session expired or not ready");}
    private void effect(int cost){require();if(pending!=null)throw new IllegalArgumentException("Teleport already queued");if(cost<0||effects+cost>256)throw new IllegalArgumentException("Game operation budget exceeded");effects+=cost;}
    private static <T> void put(Map<String,T> map,String key,T v){String h=JpmAddressBook.hash(key);if(h!=null)map.put(h,v);}
    private static <T> void addClass(Map<String,Class<? extends T>> map,Class<T> parent,Class<?> c){
        if(!parent.isAssignableFrom(c)||Modifier.isAbstract(c.getModifiers())||!Modifier.isPublic(c.getModifiers()))return;
        try{c.getConstructor();put(map,"class:"+c.getName(),c.asSubclass(parent));}catch(NoSuchMethodException ignored){}
    }
    private void registerAddresses(){
        for(var f:RouteGame.floors())put(destinations,"floor:"+f.address.depth+":"+f.address.branch,new Destination(f.address.depth,f.address.branch,null));
        for(String key:JpmAddressBook.keys())if(key.startsWith("variant:")){String[] p=key.split(":",3);int d=Integer.parseInt(p[1]);put(destinations,key,new Destination(d,0,p[2]));}
        // Parts share one Java class; map each hash to its exact serialized component ID.
        for(RobotRules.Part part:RobotRules.Part.values())put(robotParts,part.jpmKey(),part);
        for(Catalog c:Catalog.values())for(Class<?> t:c.items())addClass(items,Item.class,t);
        for(Class<?> t:ContentGame.registeredItems().keySet())addClass(items,Item.class,t);
        put(items,"class:com.shatteredpixel.shatteredpixeldungeon.items.spells.MagicBlood",com.shatteredpixel.shatteredpixeldungeon.items.spells.MagicBlood.class);
        for(Generator.Category c:Generator.Category.values())if(c.classes!=null)for(Class<?> t:c.classes)addClass(items,Item.class,t);
        // Arena-bound bosses and quest actors have level-specific casts and lifecycle hooks.
        for(Bestiary c:Arrays.asList(Bestiary.REGIONAL,Bestiary.UNIVERSAL,Bestiary.RARE,Bestiary.NEUTRAL,Bestiary.ALLY))
            for(Class<?> t:c.entities())if(!com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC.class.isAssignableFrom(t))addClass(mobs,Mob.class,t);
        for(Bestiary c:Arrays.asList(Bestiary.BOSSES,Bestiary.QUEST))for(Class<?> t:c.entities())mobs.remove(JpmAddressBook.hash("class:"+t.getName()));
        put(terrain,"terrain:EMPTY",Terrain.EMPTY);put(terrain,"terrain:WALL",Terrain.WALL);put(terrain,"terrain:GRASS",Terrain.GRASS);
        put(terrain,"terrain:HIGH_GRASS",Terrain.HIGH_GRASS);put(terrain,"terrain:WATER",Terrain.WATER);put(terrain,"terrain:DOOR",Terrain.DOOR);
        put(terrain,"terrain:OPEN_DOOR",Terrain.OPEN_DOOR);put(terrain,"terrain:EMBERS",Terrain.EMBERS);put(terrain,"terrain:EMPTY_DECO",Terrain.EMPTY_DECO);
        put(terrain,"terrain:FURROWED_GRASS",Terrain.FURROWED_GRASS);put(terrain,"terrain:ICE",Terrain.ICE);put(terrain,"terrain:ICE_BLOCK",Terrain.ICE_BLOCK);put(terrain,"terrain:MAGMA",Terrain.MAGMA);
        for(Class<? extends Buff> b:Arrays.<Class<? extends Buff>>asList(Bless.class,Haste.class,Invisibility.class,Levitation.class,Barrier.class,Terror.class,Poison.class,Burning.class,Roots.class,Blindness.class,Weakness.class,Vulnerable.class,Vertigo.class,Paralysis.class,Slow.class,Chill.class))put(buffs,"buff:"+b.getSimpleName(),b);
    }
    private static <T> T lookup(Map<String,T> map,Object addr){T val=map.get(address(addr));if(val==null)throw new IllegalArgumentException("Unknown magic address");return val;}
    private int cell(Object o){int p=integer(o,0,level.length()-1);if(!level.insideMap(p))throw new IllegalArgumentException("Cell outside playable map");return p;}
    private boolean free(int p){return level.insideMap(p)&&level.passable[p]&&!level.solid[p]&&!level.pit[p]&&Actor.findChar(p)==null&&level.traps.get(p)==null&&level.getTransition(p)==null;}
    private Char actor(Object o){Actor a=Actor.findById(integer(o,1,Integer.MAX_VALUE));if(!(a instanceof Char)||!((Char)a).isAlive()||Actor.findChar(((Char)a).pos)!=a)throw new IllegalArgumentException("Unknown active creature");return (Char)a;}
    private Object teleport(List<Object> a){arity(a,1,1);effect(1);Destination d=lookup(destinations,a.get(0));if(RouteGame.floor(d.depth,d.branch)==null||(d.depth==Dungeon.depth&&d.branch==Dungeon.branch))throw new IllegalArgumentException("Invalid destination");pending=d;return true;}
    /** Only commit a scene switch once the VM has completed successfully. */
    public boolean finish(boolean success){Destination d=pending;pending=null;if(!success||d==null)return false;require();
        if(d.variant!=null&&!ContentGame.debugSelectRegion(d.depth,d.branch,d.variant))throw new IllegalArgumentException("Region already generated or unavailable");
        InterlevelScene.returnDepth=d.depth;InterlevelScene.returnBranch=d.branch;InterlevelScene.returnPos=-1;InterlevelScene.mode=InterlevelScene.Mode.RETURN;
        ShatteredPixelDungeon.switchScene(InterlevelScene.class);return true;
    }
    private Object give(List<Object> a){arity(a,1,3);String hash=address(a.get(0));RobotRules.Part part=robotParts.get(hash);Class<? extends Item> type=part==null?lookup(items,a.get(0)):null;int qty=a.size()>1?integer(a.get(1),1,extended()?Integer.MAX_VALUE:99):1;int lvl=a.size()>2?integer(a.get(2),0,extended()?Integer.MAX_VALUE:10):0;effect(extended()?1:qty);
        Item item=part==null?Reflection.newInstance(type):new RobotPart(part);if(item==null)throw new IllegalArgumentException("Cannot create item");
        int count=item.stackable?1:qty;for(int i=0;i<count;i++){Item v=i==0?item:(part==null?Reflection.newInstance(type):new RobotPart(part));if(v==null)throw new IllegalArgumentException("Cannot create item");
            if(extended()&&(v.isUpgradable()||v instanceof Artifact||v instanceof Trinket)){v.level(lvl);}
            else if(v instanceof Artifact){Artifact art=(Artifact)v;art.transferUpgrade(Math.max(0,lvl-art.visiblyUpgraded()));}
            else if(v.isUpgradable()||v instanceof Trinket){int max=v instanceof Trinket?3:10;v.upgrade(Math.max(0,Math.min(max,lvl)-v.level()));}
            v.quantity(v.stackable?qty:1);v.identify(false);if(!v.collect())level.drop(v,owner.pos);
        }GameScene.updateItemDisplays=true;QuickSlotButton.refresh();return (long)qty;
    }
    private Object spawn(List<Object> a){arity(a,1,2);Class<? extends Mob> type=lookup(mobs,a.get(0));effect(4);if(type==com.shatteredpixel.shatteredpixeldungeon.actors.mobs.TearsMobs.Eye.class && !(level instanceof GardenersTowerLevel))throw new IllegalArgumentException("Creature requires its native region");Mob m=Reflection.newInstance(type);if(m==null)throw new IllegalArgumentException("Cannot create creature");int p=-1;
        if(a.size()==2)p=cell(a.get(1));else for(int off:com.watabou.utils.PathFinder.NEIGHBOURS8){int q=owner.pos+off;if(free(q)&&(!m.properties().contains(Char.Property.LARGE)||level.openSpace[q])){p=q;break;}}
        if(p<0||!free(p)||(m.properties().contains(Char.Property.LARGE)&&!level.openSpace[p]))throw new IllegalArgumentException("No free spawn cell");
        if(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Alpha25Mobs.SleepingGuardian&&!com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Alpha25Mobs.SleepingGuardian.safeCell(level,p))throw new IllegalArgumentException("Guardian would obstruct passage");m.pos=p;GameScene.add(m);Dungeon.observe();return (long)m.id();
    }
    private Object changeTerrain(List<Object> a){arity(a,2,2);int p=cell(a.get(0)),t=lookup(terrain,a.get(1));effect(1);
        if(level.getTransition(p)!=null||level.traps.get(p)!=null||level.plants.get(p)!=null||level.heaps.get(p)!=null||Actor.findChar(p)!=null)throw new IllegalArgumentException("Occupied or protected cell");
        Level.set(p,t,level);GameScene.updateMap(p);Dungeon.observe();return true;
    }
    public void register(JpmLibraryRegistry r){
        r.registerMethod("core.world.teleport",this::teleport);
        r.registerMethod("core.world.item.give",this::give);
        r.registerMethod("core.world.entity.spawn",this::spawn);
        r.registerMethod("core.world.entity.at",a->{arity(a,1,1);require();Char ch=Actor.findChar(cell(a.get(0)));return ch==null?0L:(long)ch.id();});
        r.registerMethod("core.world.entity.health.get",a->{arity(a,1,1);require();return (long)actor(a.get(0)).HP;});
        r.registerMethod("core.world.entity.health.set",a->{arity(a,2,2);Char ch=actor(a.get(0));int hp=integer(a.get(1),1,ch.HT);effect(1);ch.HP=hp;return (long)hp;});
        r.registerMethod("core.world.entity.damage",a->{arity(a,2,2);Char ch=actor(a.get(0));int n=integer(a.get(1),0,10000);effect(1);ch.damage(n,this);return (long)Math.max(0,ch.HP);});
        r.registerMethod("core.world.hero.id",a->{arity(a,0,0);require();return (long)owner.id();});
        r.registerMethod("core.world.hero.position",a->{arity(a,0,0);require();return (long)owner.pos;});
        r.registerMethod("core.world.hero.health.get",a->{arity(a,0,0);require();return (long)owner.HP;});
        r.registerMethod("core.world.hero.health.set",a->{arity(a,1,1);int hp=integer(a.get(0),1,owner.HT);effect(1);owner.HP=hp;return (long)hp;});
        r.registerMethod("core.world.hero.health.max.set",a->{arity(a,1,1);int hp=integer(a.get(0),1,extended()?Integer.MAX_VALUE:10000);effect(1);owner.HT=hp;owner.HP=Math.min(hp,owner.HP);return (long)hp;});
        r.registerMethod("core.world.hero.strength.get",a->{arity(a,0,0);require();return (long)owner.STR;});
        r.registerMethod("core.world.hero.strength.set",a->{arity(a,1,1);int n=integer(a.get(0),1,extended()?Integer.MAX_VALUE:100);effect(1);owner.STR=n;return (long)n;});
        r.registerMethod("core.world.hero.gold.set",a->{arity(a,1,1);int n=integer(a.get(0),0,extended()?Integer.MAX_VALUE:1000000);effect(1);Dungeon.gold=n;GameScene.updateItemDisplays=true;return (long)n;});
        r.registerMethod("core.world.hero.energy.set",a->{arity(a,1,1);int n=integer(a.get(0),0,extended()?Integer.MAX_VALUE:1000000);effect(1);Dungeon.energy=n;GameScene.updateItemDisplays=true;return (long)n;});
        r.registerMethod("core.world.hero.god.set",a->{arity(a,1,1);boolean on=bool(a.get(0));effect(1);invulnerable=new WeakReference<>(on?owner:null);return on;});
        r.registerMethod("core.world.floor.depth",a->{arity(a,0,0);require();return (long)Dungeon.depth;});
        r.registerMethod("core.world.floor.branch",a->{arity(a,0,0);require();return (long)Dungeon.branch;});
        r.registerMethod("core.world.floor.width",a->{arity(a,0,0);require();return (long)level.width();});
        r.registerMethod("core.world.floor.height",a->{arity(a,0,0);require();return (long)level.height();});
        r.registerMethod("core.world.terrain.set",this::changeTerrain);
        r.registerMethod("core.world.terrain.get",a->{arity(a,1,1);require();return (long)level.map[cell(a.get(0))];});
        r.registerMethod("core.world.buff.apply",a->{arity(a,2,3);Char ch=actor(a.get(0));Class<? extends Buff> b=lookup(buffs,a.get(1));int dur=a.size()==3?integer(a.get(2),1,100):20;effect(1);if(FlavourBuff.class.isAssignableFrom(b))Buff.affect(ch,b.asSubclass(FlavourBuff.class),dur);else Buff.affect(ch,b);return true;});
        r.registerMethod("core.world.buff.remove",a->{arity(a,2,2);Char ch=actor(a.get(0));Class<? extends Buff>b=lookup(buffs,a.get(1));effect(1);Buff.detach(ch,b);return true;});
    }
}
