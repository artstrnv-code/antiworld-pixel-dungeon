// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CommunityRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.watabou.utils.*;
import java.util.ArrayList;
/** Pending destination-floor residents. No loading or mutating inactive level files on the actor thread. */
public final class WorldMigrationManager {
    private static final ArrayList<Arrival> pending=new ArrayList<>();
    private static final java.util.HashSet<Integer> hostileFlocks=new java.util.HashSet<>();
    public static void provoke(int flock){hostileFlocks.add(flock);}
    public static boolean hostile(int flock){return hostileFlocks.contains(flock);}
    private WorldMigrationManager(){}
    public static class Arrival implements Bundlable {
        public int depth,branch;public LevelTransition.Type entry;public String anchor;public Bundle birdState;public boolean ghost;
        public Arrival(){}
        @Override public void storeInBundle(Bundle b){b.put("depth",depth);b.put("branch",branch);if(entry!=null)b.put("entry",entry);if(anchor!=null)b.put("anchor",anchor);b.put("bird",birdState);b.put("ghost",ghost);}
        @Override public void restoreFromBundle(Bundle b){depth=b.getInt("depth");branch=b.getInt("branch");entry=b.contains("entry")?b.getEnum("entry",LevelTransition.Type.class):null;anchor=b.contains("anchor")?b.getString("anchor"):null;birdState=b.getBundle("bird");ghost=b.getBoolean("ghost");}
    }
    public static void reset(){pending.clear();hostileFlocks.clear();}
    public static void store(Bundle b){b.put("community_migration",pending);b.put("community_hostile_flocks",hostileFlocks.stream().mapToInt(Integer::intValue).toArray());}
    public static void restore(Bundle b){reset();if(b.contains("community_hostile_flocks"))for(int f:b.getIntArray("community_hostile_flocks"))hostileFlocks.add(f);if(b.contains("community_migration"))for(Bundlable a:b.getCollection("community_migration"))if(a instanceof Arrival&&((Arrival)a).birdState!=null)pending.add((Arrival)a);}
    public static LevelTransition up(Level l){
        // Actual transition metadata is required for alternative-route branches.
        for(LevelTransition t:l.transitions)if(t.type==LevelTransition.Type.SURFACE)return t;
        com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Floor<Level> floor=com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.currentFloor();
        for(LevelTransition t:l.transitions)if(t.forkRoute!=null&&floor!=null){
            for(com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Route route:com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.routesFrom(floor.id))
                if(route.id.equals(t.forkRoute)&&route.direction==com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Direction.ASCEND&&com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.allowed(t))return t;
        }
        for(LevelTransition t:l.transitions)if(t.forkRoute==null&&t.forkReserved==null&&t.type==LevelTransition.Type.REGULAR_ENTRANCE&&t.destDepth<Dungeon.depth)return t;
        return null;
    }
    public static boolean ready(Harpy leader,int stair){for(Mob m:Dungeon.level.mobs)if(m instanceof Harpy&&m!=leader&&((Harpy)m).community==leader.community&&(!((Harpy)m).migrating||Dungeon.level.distance(m.pos,stair)>3))return false;return true;}
    public static void depart(Harpy h,LevelTransition t){
        if(t.type!=LevelTransition.Type.SURFACE&&t.destDepth>0){Arrival a=new Arrival();a.depth=t.destDepth;a.branch=t.destBranch;a.entry=t.destType;if(t.forkRoute!=null&&com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.currentFloor()!=null)for(com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Route route:com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.routesFrom(com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.currentFloor().id))if(route.id.equals(t.forkRoute))a.anchor=route.arrival;h.id();h.clearTime();a.birdState=new Bundle();h.storeInBundle(a.birdState);pending.add(a);}
        // Do not call Mob.destroy: migration is not a kill and must not award experience.
        Dungeon.level.mobs.remove(h);Actor.remove(h);for(Buff b:h.buffs())Actor.remove(b);
        if(h.sprite!=null){final com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite sprite=h.sprite;com.watabou.noosa.Game.runOnRenderThread(sprite::killAndErase);h.sprite=null;}
    }
    public static void departGhost(ParadiseCityMobs.Ghost g){
        Arrival a=new Arrival();a.ghost=true;a.branch=Dungeon.branch;a.depth=31+Random.Int(3);if(a.depth>=Dungeon.depth)a.depth++;a.entry=LevelTransition.Type.REGULAR_ENTRANCE;
        g.id();g.clearTime();a.birdState=new Bundle();g.storeInBundle(a.birdState);pending.add(a);
        Dungeon.level.mobs.remove(g);Actor.remove(g);for(Buff b:g.buffs())Actor.remove(b);
        if(g.sprite!=null){final com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite sprite=g.sprite;com.watabou.noosa.Game.runOnRenderThread(sprite::killAndErase);g.sprite=null;}
    }
    public static void arrive(Level l){
        for(Arrival a:new ArrayList<>(pending))if(a.depth==Dungeon.depth&&a.branch==Dungeon.branch){
            LevelTransition tr=null;for(LevelTransition t:l.transitions)if(a.anchor!=null&&a.anchor.equals(t.forkAnchor)){tr=t;break;}if(tr==null)for(LevelTransition t:l.transitions)if(t.type==a.entry){tr=t;break;}int around=tr==null?l.exit():tr.cell();
            int p=CommunityAPI.arrivalCell(l,around);if(p<0)continue;
            if(a.ghost){ParadiseCityMobs.Ghost g=new ParadiseCityMobs.Ghost();g.restoreFromBundle(a.birdState);g.pos=p;l.mobs.add(g);pending.remove(a);continue;}
            Harpy bird=new Harpy();bird.restoreFromBundle(a.birdState);bird.pos=p;bird.destination=-1;bird.defender=-1;bird.migrating=false;if(hostile(bird.community))bird.defend(Dungeon.hero,true);l.mobs.add(bird);pending.remove(a);
        }
    }
}
