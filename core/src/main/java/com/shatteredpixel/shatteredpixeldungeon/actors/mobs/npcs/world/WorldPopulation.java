// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import com.shatteredpixel.shatteredpixeldungeon.content.RegionIntroAPI;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.WorldNPCRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import java.util.*;

/** Run state and event bridge. Generation and visits are deliberately separate. */
public final class WorldPopulation {
    private WorldPopulation(){}
    private static final Set<String> spawned=new HashSet<>(),visited=new HashSet<>();
    private static final Map<String,SpawnRule> RULES=new LinkedHashMap<>();
    // Declare run state before spawn-rule lambdas that reference it.
    private static boolean historyKnown,alternative,firstBossHurt,firstBossWon,yog,joeHeroDamage;
    private static final class SpawnRule {
        final NPCSpawnCondition condition;final java.util.function.Supplier<? extends WorldNPC> factory;
        SpawnRule(NPCSpawnCondition c,java.util.function.Supplier<? extends WorldNPC> f){condition=c;factory=f;}
    }
    static {
        register("vampire",l->nativeLevel(l)&&l instanceof PrisonLevel&&WorldCalendar.moonNight(),MoonVampire::new);
        register("golden_ghost",l->nativeLevel(l)&&l instanceof CityLevel&&historyKnown&&hasVisited("rat_city")&&!hasVisited("prison")&&!hasVisited("gehenna"),GoldenGhost::new);
    }
    /** Register an ordinary-floor, once-per-run NPC. Multi-stage quests can use spawn() explicitly. */
    public static void register(String id,NPCSpawnCondition condition,java.util.function.Supplier<? extends WorldNPC> factory){if(RULES.putIfAbsent(id,new SpawnRule(condition,factory))!=null)throw new IllegalArgumentException("Duplicate NPC id: "+id);}
    public static boolean hasVisited(String region){return visited.contains(region);}
    public static boolean hasGeneratedAlternative(){return alternative;}
    public static boolean alreadySpawned(String id){return spawned.contains(id);}
    public static void rewardGold(int quantity){Dungeon.gold+=quantity;Statistics.goldCollected+=quantity;Badges.validateGoldCollected();}

    private static int escortArrival,weatherPendingDepth=-1,weatherPendingBranch=-1;
    private static int joeId=-1,joeFloor=-1,joeBranch=-1,joeResult,joeStage;
    public static void reset(){WorldPopulationIII.reset();CommunityAPI.reset();spawned.clear();visited.clear();historyKnown=true;alternative=firstBossHurt=firstBossWon=yog=joeHeroDamage=false;escortArrival=0;weatherPendingDepth=weatherPendingBranch=-1;joeId=joeFloor=joeBranch=-1;joeResult=joeStage=0;WeatherService.refresh();}
    public static void store(Bundle b){WorldPopulationIII.store(b);CommunityAPI.store(b);b.put("world_spawned",spawned.toArray(new String[0]));b.put("world_visited",visited.toArray(new String[0]));b.put("world_history_known",historyKnown);b.put("world_alt",alternative);b.put("world_boss_hurt",firstBossHurt);b.put("world_boss_won",firstBossWon);b.put("world_yog",yog);b.put("world_escort",escortArrival);b.put("world_joe_hero_damage",joeHeroDamage);b.put("world_weather_depth",weatherPendingDepth);b.put("world_weather_branch",weatherPendingBranch);b.put("world_joe_id",joeId);b.put("world_joe_floor",joeFloor);b.put("world_joe_branch",joeBranch);b.put("world_joe_result",joeResult);b.put("world_joe_stage",joeStage);}
    public static void restore(Bundle b){reset();WorldPopulationIII.restore(b);CommunityAPI.restore(b);if(!b.contains("world_spawned")){historyKnown=false;return;}historyKnown=!b.contains("world_history_known")||b.getBoolean("world_history_known");Collections.addAll(spawned,b.getStringArray("world_spawned"));Collections.addAll(visited,b.getStringArray("world_visited"));alternative=b.getBoolean("world_alt");firstBossHurt=b.getBoolean("world_boss_hurt");firstBossWon=b.getBoolean("world_boss_won");yog=b.getBoolean("world_yog");escortArrival=b.getInt("world_escort");joeHeroDamage=b.getBoolean("world_joe_hero_damage");weatherPendingDepth=b.contains("world_weather_depth")?b.getInt("world_weather_depth"):-1;weatherPendingBranch=b.contains("world_weather_branch")?b.getInt("world_weather_branch"):-1;joeId=b.getInt("world_joe_id");joeFloor=b.getInt("world_joe_floor");joeBranch=b.getInt("world_joe_branch");joeResult=b.getInt("world_joe_result");joeStage=b.getInt("world_joe_stage");}
    private static boolean nativeLevel(Level l){return RegionIntroAPI.region(l)==null&&Dungeon.branch==0;}
    public static void generated(Level l){
        if(RegionIntroAPI.region(l)!=null||Dungeon.branch>=2)alternative=true;
        // Merely placing an entrance does not generate its destination floor.
        if(Dungeon.bossLevel()||l instanceof com.shatteredpixel.shatteredpixeldungeon.levels.FinalDesertLevel)return;
        CommunityAPI.generated(l);
        WorldPopulationIII.generated(l);
        for(Map.Entry<String,SpawnRule> e:RULES.entrySet())if(!spawned.contains(e.getKey())&&e.getValue().condition.matches(l))spawn(l,e.getKey(),e.getValue().factory.get());
        if(nativeLevel(l)&&l instanceof CavesLevel&&!spawned.contains("boy")){Boolean rain=WeatherService.current(WeatherService.URYUPINSK);if(Boolean.TRUE.equals(rain))spawn(l,"boy",new LostBoy());else if(rain==null){weatherPendingDepth=Dungeon.depth;weatherPendingBranch=Dungeon.branch;}}
        
        if(nativeLevel(l)&&l instanceof HallsLevel){
            if(joeStage==1&&Dungeon.depth==joeFloor+1&&Dungeon.branch==joeBranch){KindDemon d=new KindDemon();d.finale=true;spawn(l,"demon_final",d);}
            else if(historyKnown&&!alternative&&Dungeon.depth<24)spawn(l,"demon",new KindDemon());
        }
    }
    public static void rooms(RegularLevel l,ArrayList<Room> rooms){
        if(Dungeon.bossLevel())return;
        CommunityAPI.addRooms(l,rooms);
        // Stable one-in-twelve roll per sewer floor; no duplicate after a successful spawn.
        if(nativeLevel(l)&&l instanceof SewerLevel&&!spawned.contains("warrior")&&Math.floorMod(Dungeon.seedCurDepth()^0x71232L,12)==0)rooms.add(new WorldNPCRoom(false));
        if(l instanceof GehennaLevel&&firstBossWon&&!firstBossHurt&&Challenges.activeChallenges()>2&&!spawned.contains("cactus"))rooms.add(new WorldNPCRoom(true));
    }
    public static void roomSpawn(Level l,WorldNPC npc,int cell){npc.pos=cell;if(npc instanceof WoundedWarrior)((WoundedWarrior)npc).prepareReward();l.mobs.add(npc);}
    public static void claimRooms(Level l){for(Mob m:l.mobs){if(m instanceof WoundedWarrior)spawned.add("warrior");if(m instanceof CactusNPC)spawned.add("cactus");}}
    public static int free(Level l){ArrayList<Integer> cells=new ArrayList<>();for(int c=0;c<l.length();c++)if(l.insideMap(c)&&l.passable[c]&&!l.solid[c]&&!l.pit[c]&&l.getTransition(c)==null&&l.findMob(c)==null&&l.heaps.get(c)==null&&l.traps.get(c)==null&&l.plants.get(c)==null&&!l.isRegionalSpecial(c)&&(Dungeon.level!=l||Dungeon.hero.pos!=c)&&(!(l instanceof RegularLevel)||((RegularLevel)l).room(c) instanceof StandardRoom))cells.add(c);return cells.isEmpty()?-1:Random.element(cells);}
    public static void spawn(Level l,String id,WorldNPC npc){if(spawned.contains(id))return;int c=free(l);if(c>=0){npc.pos=c;l.mobs.add(npc);spawned.add(id);}}
    public static void arrive(Level l){if(l instanceof com.shatteredpixel.shatteredpixeldungeon.levels.FinalDesertLevel){String id=RegionIntroAPI.region(l);if(id!=null)visited.add(id);return;}WorldMigrationManager.arrive(l);WorldPopulationIII.arrive(l);String id=RegionIntroAPI.region(l);if(id!=null)visited.add(id);if(l instanceof PrisonLevel&&!(l instanceof GehennaLevel))visited.add("prison");if(escortArrival!=0){int c=nearHero(l);if(c>=0){LostBoy b=new LostBoy();b.pos=c;b.escape(escortArrival==1);l.mobs.add(b);if(escortArrival==1)rewardGold(1);}escortArrival=0;}
        if(l instanceof HallsLevel&&nativeLevel(l)&&!Dungeon.bossLevel()&&joeStage==1&&Dungeon.depth==joeFloor+1&&Dungeon.branch==joeBranch){KindDemon d=new KindDemon();d.finale=true;spawn(l,"demon_final",d);}}
    private static int nearHero(Level l){for(int n:com.watabou.utils.PathFinder.NEIGHBOURS8){int c=Dungeon.hero.pos+n;if(l.insideMap(c)&&l.passable[c]&&!l.pit[c]&&l.findMob(c)==null)return c;}return free(l);}
    /** Called before the outgoing floor is written, not during ordinary saves. */
    public static void depart(int destDepth,int destBranch){Level l=Dungeon.level;if(l==null)return;CommunityAPI.depart(l);for(Mob m:new ArrayList<>(l.mobs)){
        if(m instanceof WoundedWarrior)((WoundedWarrior)m).abandoned(l);
        if(m instanceof LostBoy&&((LostBoy)m).following()){
            escortArrival=destDepth<Dungeon.depth?1:2;l.mobs.remove(m);Actor.remove(m);
        }
    }if(joeStage==1&&Dungeon.depth==joeFloor&&Dungeon.branch==joeBranch&&joeResult==0)joeResult=1;}
    /** Resolve a pending asynchronous observation only on its original cave floor. */
    public static void weatherTick(){
        if(weatherPendingDepth!=Dungeon.depth||weatherPendingBranch!=Dungeon.branch||!(Dungeon.level instanceof CavesLevel)||spawned.contains("boy"))return;
        Boolean rain=WeatherService.current(WeatherService.URYUPINSK);if(rain==null)return;
        weatherPendingDepth=weatherPendingBranch=-1;
        if(rain){int c=free(Dungeon.level);if(c>=0){LostBoy b=new LostBoy();b.pos=c;GameScene.add(b);spawned.add("boy");}}
    }
    public static void heroHurt(int effective){if(effective>0&&Dungeon.depth==5&&Dungeon.bossLevel()&&Dungeon.level!=null&&Dungeon.level.locked&&!firstBossWon)firstBossHurt=true;}
    public static void bossDefeated(){if(Dungeon.depth==5&&Dungeon.branch==0&&Dungeon.bossLevel())firstBossWon=true;}
    public static void scroll(Hero h,int origin){if(!(Dungeon.level instanceof GehennaLevel))return;Room r=RegionalRooms.at(Dungeon.level,origin);if(r==null)return;for(Mob m:Dungeon.level.mobs)if(m instanceof CactusNPC&&r==RegionalRooms.at(Dungeon.level,m.pos))((CactusNPC)m).scrollRead();}
    public static boolean markJoe(){if(joeStage==1)return true;if(joeStage!=0)return false;ArrayList<RipperDemon> ds=new ArrayList<>();for(Mob m:Dungeon.level.mobs)if(m instanceof RipperDemon&&m.isAlive())ds.add((RipperDemon)m);if(ds.isEmpty()){int c=free(Dungeon.level);if(c<0)return false;RipperDemon m=new RipperDemon();m.pos=c;GameScene.add(m);ds.add(m);}RipperDemon m=Random.element(ds);joeId=m.id();joeFloor=Dungeon.depth;joeBranch=Dungeon.branch;joeStage=1;joeResult=0;joeHeroDamage=false;return true;}
    public static boolean isJoe(Char c){return joeStage==1&&c instanceof RipperDemon&&c.id()==joeId;}
    public static void joeDamage(Mob m,int amount,Object source){if(isJoe(m)&&amount>0&&playerSource(source))joeHeroDamage=true;}
    private static boolean playerSource(Object source){return source==Dungeon.hero||source instanceof Item||source instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;}
    public static void joeDeath(Mob m,Object cause){if(isJoe(m)){
        boolean dot=cause instanceof Poison||cause instanceof Bleeding||cause instanceof Burning;
        joeResult=playerSource(cause)||(dot&&joeHeroDamage)?2:3;
    }}
    public static int joeOutcome(){return joeResult==0?1:joeResult;}
    public static void finishJoe(){joeStage=2;}
    public static void empowerYog(){yog=true;}
    public static boolean yogEmpowered(){return yog;}
}
