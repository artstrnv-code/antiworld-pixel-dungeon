// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import static com.shatteredpixel.shatteredpixeldungeon.content.HardBestiaryRules.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
import com.watabou.utils.PathFinder;
import java.util.ArrayList;
import java.util.function.Supplier;

/** Hard-mode-only replacements and event spawns. Never rolls RNG on normal mode. */
public final class HardBestiary {
    private HardBestiary() {}
    public enum Region { SEWER, FROZEN, PRISON, GEHENNA, CAVES, DINOSAUR, CITY, SERVER, HALLS, SHADOW, NONE }
    public static Region region(Level l) {
        if(l instanceof VoidLevel){
            VoidRouteAPI.Origin o=VoidRouteAPI.origin();
            if(o==null || o.alternate && (o.sourceDepth==10 || o.sourceDepth==15))return Region.NONE;
            if(o.region==1)return GehennaContent.selected()?Region.GEHENNA:Region.PRISON;
            if(o.region==2)return DinosaurContent.selected()?Region.DINOSAUR:Region.CAVES;
            if(o.region==3)return ContentGame.regionVariantSelected(ServerContent.ID)?Region.SERVER:Region.CITY;
            if(o.region==4)return o.alternate || ContentGame.regionVariantSelected(ShadowContent.ID)?Region.SHADOW:Region.HALLS;
            return Region.NONE;
        }
        if(l instanceof SewerBossLevel || l instanceof MiningLevel || l instanceof VaultLevel || Dungeon.bossLevel())return Region.NONE;
        if(l instanceof FrozenSewerLevel)return Region.FROZEN;
        if(l instanceof GehennaLevel)return Region.GEHENNA;
        if(l instanceof DinosaurCavesLevel)return Region.DINOSAUR;
        if(l instanceof ServerRoomLevel)return Region.SERVER;
        if(l instanceof ShadowZoneLevel)return Region.SHADOW;
        if(l instanceof SewerLevel)return Region.SEWER;
        if(l instanceof PrisonLevel)return Region.PRISON;
        if(l instanceof CavesLevel)return Region.CAVES;
        if(l instanceof CityLevel)return Region.CITY;
        if(l instanceof HallsLevel)return Region.HALLS;
        return Region.NONE;
    }
    private static Mob roll(Mob original, Supplier<Mob> common, Supplier<Mob> rare, float rareChance){
        float multiplier=(float)ContentGame.modMultiplier();
        float roll=Dungeon.extendedSeed==null?Random.Float():ContentGame.modReplacementRoll("hard");
        int choice=replacement(true,roll,common==null?0:COMMON*multiplier,rare==null?0:rareChance*multiplier);
        return choice==2?rare.get():choice==1?common.get():original;
    }
    public static Mob replace(Level l,Mob original){
        if(!DifficultyAPI.hard() || original==null)return original;
        if(original instanceof Alpha25Mobs.RatGuardsman||original instanceof Alpha25Mobs.PaintedRat||original instanceof Alpha25Mobs.GnomeMiner||original instanceof Alpha25Mobs.FrogRider||original instanceof Alpha25Mobs.SleepingGuardian||original instanceof Alpha25Mobs.Polisher||original instanceof Alpha25Mobs.GreaterTriton||original instanceof Alpha25Mobs.BubbleMimic)return original;
        if(l instanceof ForgeLevel&&!(l instanceof ForgeBossLevel))return roll(original,Alpha25Mobs.SleepingGuardian::new,Alpha25Mobs.Polisher::new,COMMON);
        if(l instanceof GnomeRegularLevel||l instanceof GnomeMinesLevel&&!(l instanceof GnomeBossLevel))return roll(original,Alpha25Mobs.GnomeMiner::new,Alpha25Mobs.FrogRider::new,COMMON);
        if(l instanceof RatCityTownLevel||l instanceof RatCityLevel&&!(l instanceof RatCityBossLevel)&&!(l instanceof GnomeMinesLevel)&&!(l instanceof ForgeLevel))return roll(original,Alpha25Mobs.RatGuardsman::new,Alpha25Mobs.PaintedRat::new,COMMON);
        if(l instanceof CityOfTearsLevel&&!(l instanceof TearKingLevel))return roll(original,Alpha25Mobs.GreaterTriton::new,Alpha25Mobs.BubbleMimic::new,RARE);
        switch(region(l)){
            case SEWER:return roll(original,HardMobs.Snail::new,null,0);
            case FROZEN:return roll(original,HardMobs.Snowball::new,HardMobs.GauntAlbinoRat::new,RARE);
            case PRISON:return roll(original,HardMobs.GnollConvict::new,HardMobs.SleepingGuard::new,COMMON);
            case GEHENNA:return roll(original,HardMobs.Imp::new,HardMobs.Torturer::new,RARE);
            case CAVES:return roll(original,HardMobs.Trumpeter::new,HardMobs.Piper::new,RARE);
            case CITY:return roll(original,HardMobs.FlamingAssassin::new,HardMobs.BeardedElder::new,RARE);
            case SERVER:return roll(original,HardMobs.BackedUpAutomaton::new,HardMobs.SqlSpecialist::new,COMMON);
            case HALLS:return roll(original,HardMobs.OrdinaryDemon::new,null,0);
            case SHADOW:return roll(original,HardMobs.SleepingDead::new,HardMobs.Vampire::new,COMMON);
            default:return original;
        }
    }
    public static boolean free(Level l,int cell,boolean live){
        return l.insideMap(cell)&&l.passable[cell]&&!l.solid[cell]&&!l.pit[cell]&&l.findMob(cell)==null
                &&l.traps.get(cell,null)==null&&l.getTransition(cell)==null&&(!live||Actor.findChar(cell)==null);
    }
    public static void add(Level l,Mob mob,int cell,boolean live){
        mob.pos=cell;
        if(live){mob.applyInfinityScale();GameScene.add(mob);}else l.mobs.add(mob);
    }
    public static boolean spawnNear(Level l,Mob mob,int center,boolean large){
        for(int radius=0;radius<=3;radius++){
            ArrayList<Integer> candidates=new ArrayList<>();
            for(int c=0;c<l.length();c++)if(l.distance(center,c)<=radius&&free(l,c,true)&&(!large||l.openSpace[c]))candidates.add(c);
            if(!candidates.isEmpty()){add(l,mob,Random.element(candidates),true);return true;}
        }
        return false;
    }
    /** Only key-locked rooms, no standard mob rotation for the ant. */
    public static void afterGeneration(Level l){
        if(!DifficultyAPI.hard())return;
        completeGroups(l);
        if(region(l)!=Region.SEWER||!(l instanceof RegularLevel))return;
        for(Room r:((RegularLevel)l).rooms()){
            if(!(r instanceof SpecialRoom))continue;
            boolean locked=false;
            for(Room.Door d:r.connected.values())if(d!=null&&l.map[d.x+d.y*l.width()]==Terrain.LOCKED_DOOR){locked=true;break;}
            if(!locked||!event(true,Random.Float(),ANT))continue;
            ArrayList<Integer> cells=new ArrayList<>();
            for(int y=r.top+1;y<r.bottom;y++)for(int x=r.left+1;x<r.right;x++){
                int c=x+y*l.width();if(free(l,c,false))cells.add(c);
            }
            if(!cells.isEmpty())add(l,new HardMobs.NightmareAnt(),Random.element(cells),false);
        }
    }
    public static void completeGroups(Level l){
        if(!DifficultyAPI.hard())return;
        for(Mob m:new ArrayList<>(l.mobs))if(m instanceof HardMobs.GnollConvict&&!LinkedMobAPI.complete(l,(HardMobs.GnollConvict)m,false)){
            l.mobs.remove(m);Mob fallback=new Skeleton();fallback.pos=m.pos;l.mobs.add(fallback);
        }
    }
    public static Mob egg(){return DifficultyAPI.hard()&&event(true,Random.Float(),ROTTEN_EGG)?new HardMobs.RottenEgg():new DinosaurMob.Egg();}
    public static boolean innerEgg(DinosaurMob.Egg egg,int cell){
        return DifficultyAPI.hard()&&Dungeon.level instanceof DinosaurCavesLevel&&event(true,Random.Float(),INNER_EGG)
                &&spawnNear(Dungeon.level,new HardMobs.EggWithinEgg(),cell,false);
    }
    public static void chest(Heap heap){
        if(!DifficultyAPI.hard()||region(Dungeon.level)!=Region.HALLS)return;
        if(heap.type!=Heap.Type.CHEST&&heap.type!=Heap.Type.LOCKED_CHEST&&heap.type!=Heap.Type.CRYSTAL_CHEST)return;
        if(event(true,Random.Float(),JACK))spawnNear(Dungeon.level,new HardMobs.JackInTheBox(),heap.pos,false);
    }
    /** Called only from the two designated alarm sources. */
    public static void alarm(Mob m,int target){if(m instanceof HardMobs.SleepingGuard)((HardMobs.SleepingGuard)m).wake(target);}
    public static void summonAlarm(int target){for(Mob m:new ArrayList<>(Dungeon.level.mobs))m.beckon(target);}
    public static void backup(int from){
        Level l=Dungeon.level;int best=-1, distance=Integer.MAX_VALUE;
        for(int c=0;c<l.length();c++)if((l.map[c]==Terrain.DOOR||l.map[c]==Terrain.OPEN_DOOR)&&l.insideMap(c)&&!l.pit[c]&&l.findMob(c)==null&&Actor.findChar(c)==null&&l.getTransition(c)==null){
            int d=l.distance(from,c);if(d<distance){best=c;distance=d;}
        }
        if(best>=0){HardMobs.BackedUpAutomaton m=new HardMobs.BackedUpAutomaton();m.copy=true;add(l,m,best,true);}
    }
}
