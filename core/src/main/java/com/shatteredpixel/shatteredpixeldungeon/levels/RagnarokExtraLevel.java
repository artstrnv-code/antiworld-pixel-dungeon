// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Grindstone;
import com.shatteredpixel.shatteredpixeldungeon.content.ContentGame;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.watabou.utils.Random;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.Builder;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;

/** Ordinary expedition floor inserted before each canonical floor. No duplicate quests or bosses. */
public class RagnarokExtraLevel extends Level {
    // One extra floor is a complete large dungeon, not a copy of the normal
    // floor.  The value is a room-value budget, so it also accounts for
    // NORMAL/LARGE room size factors used by the regular builder.
    private static final int LARGE_FLOOR_ROOM_MULTIPLIER = 4;
    private static final int LARGE_FLOOR_MIN_ROOM_BUDGET = 24;

    private transient Level theme;
    // Geometry is generated independently of the stable route/save address.
    private final ArrayList<Integer> treasuryCells = new ArrayList<>();
    private LevelTransition in() { return transitions.get(0); }
    private LevelTransition out() { return transitions.get(1); }
    private Level theme() {
        if (theme == null) {
            RouteRegistry.Floor<Level> target = RouteGame.floor(RagnarokRoutes.base(Dungeon.depth), Dungeon.branch);
            RouteRegistry.Floor<Level> sample = target;
            if (target != null && target.boss) {
                for (RouteRegistry.Floor<Level> f : RouteGame.floors())
                    if (f.region.equals(target.region) && f.address.branch == target.address.branch && !f.boss
                            && f.address.depth < target.address.depth && (sample == target || f.address.depth > sample.address.depth)) sample = f;
            }
            if (sample != null) { theme = ContentGame.createVariant(sample); if (theme == null) theme = sample.create(); }
            if (theme == null) theme = new SewerLevel();
        }
        return theme;
    }
    @Override public String tilesTex() { String t=theme().tilesTex();return t==null?new SewerLevel().tilesTex():t; }
    @Override public String waterTex() { String t=theme().waterTex();return t==null?new SewerLevel().waterTex():t; }
    @Override public void playLevelMusic() { theme().playLevelMusic(); }
    @Override protected boolean build() {
        treasuryCells.clear(); itemsToSpawn.clear();
        Level nativeTheme = theme();
        color1=nativeTheme.color1;color2=nativeTheme.color2;
        viewDistance=nativeTheme.viewDistance;
        int start, end;
        if (nativeTheme instanceof RegularLevel) {
            RegularLevel nativeLevel = (RegularLevel) nativeTheme;
            // Use the original region's actual builder, room rotation and painter, but
            // not its story room/quest hooks. Keep Dungeon.depth at the real save address.
            ArrayList<Room> initial = new ArrayList<>();
            initial.add(EntranceRoom.createEntrance());
            initial.add(ExitRoom.createExit());
            if(nativeLevel instanceof RatCityTownLevel){
                feeling=Feeling.CHASM;
                for (int i=0; i<LARGE_FLOOR_ROOM_MULTIPLIER; i++)
                    initial.addAll(((RatCityTownLevel)nativeLevel).expeditionStandardRooms());
            }else if(nativeLevel instanceof MirrorLevel){
                feeling=Feeling.CHASM;
                for (int i=0; i<LARGE_FLOOR_ROOM_MULTIPLIER; i++)
                    initial.addAll(((MirrorLevel)nativeLevel).expeditionStandardRooms());
            }else{
                /*
                 * Ragnarok floors are intentionally larger than their canonical
                 * counterpart.  The old code generated one ordinary-size graph
                 * and relied on RegularPainter to double it afterwards.  That
                 * is what produced the four-part "mitosis" layout.  Give the
                 * builder a genuinely large room budget instead, so it creates
                 * one connected floor across the whole generated map.
                 */
                int baseBudget = DifficultyAPI.count(nativeLevel.standardRooms(true));
                int count = Math.max(LARGE_FLOOR_MIN_ROOM_BUDGET,
                        baseBudget * LARGE_FLOOR_ROOM_MULTIPLIER);
                for (int i=0;i<count;i++) {
                    StandardRoom room;
                    // Extra floors use normal/large rooms only.  Their size is
                    // still selected by the room class, but giant shells are
                    // never emitted into the enlarged quadrants.
                    int maxSize = 2;
                    int attempts = 0;
                    do {
                        room = StandardRoom.createRoom();
                        attempts++;
                    } while (!room.setSizeCat(maxSize) && attempts < 32);
                    // Keep the enlarged floor free of giant 16x16 shells even
                    // if a future room class has unusual size probabilities.
                    if (attempts >= 32) {
                        room.sizeCat = StandardRoom.SizeCategory.LARGE;
                    }
                    initial.add(room);i+=room.sizeFactor()-1;
                }

            }
            // Every regular Ragnarok extra floor gets three real special rooms.
            // They are separate from the large ordinary-room budget and are
            // never replaced by a fixed treasury trio.
            SpecialRoom.initForFloor();
            for (int i=0; i<3; i++) initial.add(SpecialRoom.createRoom());
            com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologyQuest.addRoom(initial);
            Random.shuffle(initial);
            Builder builder = nativeLevel.builder();
            ArrayList<Room> rooms = builder.build(initial);
            if (rooms == null || !nativeLevel.painter().paint(this, rooms)) return false;
            LevelTransition entrance = null, exit = null;
            for (LevelTransition t:transitions) {
                if (t.type == LevelTransition.Type.REGULAR_ENTRANCE || t.type == LevelTransition.Type.SURFACE) entrance=t;
                if (t.type == LevelTransition.Type.REGULAR_EXIT) exit=t;
            }
            if (entrance == null || exit == null) return false;
            start=entrance.cell(); end=exit.cell();
            if (nativeTheme instanceof FrozenSewerLevel)
                for (int i=0;i<length();i++) if(map[i]==Terrain.EMPTY && Random.Int(5)==0) map[i]=Terrain.ICE;
            if (nativeTheme instanceof GnomeRegularLevel)
                for (int i=0;i<length();i++) if(map[i]==Terrain.REGION_DECO||map[i]==Terrain.REGION_DECO_ALT&&Random.Int(2)==0)map[i]=Terrain.MINE_CRYSTAL;
        } else {
            // Reuse the region's pure procedural geometry without spawning duplicate
            // quest objects or copying a canonical floor's transition IDs.
            int[] endpoints=RagnarokExtraGeometry.paint(this,nativeTheme);
            start=endpoints[0]; end=endpoints[1];
            if (!RagnarokExtraGeometry.treasuries(this,start,end,treasuryCells)) return false;
        }
        // Populate the large annex with harmless detail; do not overwrite loot, doors or fixtures.
        if(nativeTheme instanceof RegularLevel)for(int p=0;p<length();p++)if(map[p]==Terrain.EMPTY&&p!=start&&p!=end&&Random.Int(9)==0)map[p]=Terrain.EMPTY_DECO;
        transitions.clear();
        for(int p=0;p<length();p++)if(p!=start&&p!=end&&(map[p]==Terrain.ENTRANCE||map[p]==Terrain.ENTRANCE_SP||map[p]==Terrain.EXIT))map[p]=Terrain.EMPTY;
        int base=RagnarokRoutes.base(Dungeon.depth);
        map[start]=Terrain.ENTRANCE; map[end]=Terrain.EXIT;
        transitions.add(new LevelTransition(this,start,LevelTransition.Type.REGULAR_ENTRANCE,base-1,Dungeon.branch,LevelTransition.Type.REGULAR_EXIT));
        transitions.add(new LevelTransition(this,end,LevelTransition.Type.REGULAR_EXIT,base,Dungeon.branch,LevelTransition.Type.REGULAR_ENTRANCE));
        configureDefault();
        return RagnarokExtraGeometry.reachable(this,start)[end];
    }
    private void configureDefault() {
        int base=RagnarokRoutes.base(Dungeon.depth), branch=Dungeon.branch;
        if(base==1&&branch==0){in().type=LevelTransition.Type.SURFACE;in().destDepth=0;in().destBranch=0;in().destType=null;return;}
        RouteRegistry.Floor<Level> f=RouteGame.floor(base,branch);
        if(f==null)return;
        for(RouteRegistry.Route r:RouteGame.routesFrom(f.id)) if(r.direction==RouteRegistry.Direction.ASCEND){
            RouteRegistry.Floor<Level> dest=RouteGame.floor(r.to);if(dest==null)continue;
            in().destDepth=dest.address.depth;in().destBranch=dest.address.branch;in().ragnarokRoute=r.id;in().ragnarokType=LevelTransition.Type.REGULAR_ENTRANCE;
            in().destType=LevelTransition.Type.REGULAR_EXIT;
            RouteRegistry.Route rev=RagnarokRoutes.routeBetween(dest.address.depth,dest.address.branch,base,branch,false);
            if(rev!=null){out().ragnarokRoute=rev.id;out().ragnarokType=LevelTransition.Type.BRANCH_EXIT;}break;
        }
    }
    /** Preserve exact original route identities/anchors across the two halves of the edge. */
    public void configure(int fromDepth,int fromBranch,LevelTransition source,boolean ascending) {
        int base=RagnarokRoutes.base(Dungeon.depth),branch=Dungeon.branch;
        if(base==1&&branch==0)return;
        if(ascending){in().forkReserved=null;in().destDepth=source.destDepth;in().destBranch=source.destBranch;in().destType=source.destType;in().ragnarokRoute=source.forkRoute;in().ragnarokType=source.type;
            RouteRegistry.Route rev=RagnarokRoutes.routeBetween(source.destDepth,source.destBranch,base,branch,false);out().ragnarokRoute=rev==null?null:rev.id;out().ragnarokType=rev==null?LevelTransition.Type.REGULAR_EXIT:LevelTransition.Type.BRANCH_EXIT;
        }else{in().destDepth=fromDepth;in().destBranch=fromBranch;in().destType=source.type;out().ragnarokRoute=source.forkRoute;out().ragnarokType=source.type;
            RouteRegistry.Route rev=RagnarokRoutes.routeBetween(base,branch,fromDepth,fromBranch,true);in().ragnarokRoute=rev==null?null:rev.id;in().ragnarokType=LevelTransition.Type.REGULAR_ENTRANCE;
            in().forkReserved=rev==null && fromBranch!=branch ? "ragnarok.one_way" : null;
        }
    }
    @Override public boolean activateTransition(Hero h,LevelTransition t) {
        if(t.type==LevelTransition.Type.SURFACE)return new SewerLevel().activateTransition(h,t);
        return super.activateTransition(h,t);
    }
    private ArrayList<Integer> free() {
        ArrayList<Integer> result=new ArrayList<>();
        boolean[] accessible=RagnarokExtraGeometry.reachable(this,entrance());
        // Reservoir sampling avoids allocating hundreds of thousands of Integer
        // objects on the 800x800 expedition maps. All free cells have equal odds.
        int candidates=0, start=entrance();
        for(int p=0;p<length();p++) if(accessible[p] && passable[p] && !solid[p] && !pit[p]
                && getTransition(p)==null && heaps.get(p,null)==null && findMob(p)==null
                && traps.get(p,null)==null && plants.get(p,null)==null && distance(p,start)>2){
            candidates++;
            if(result.size()<256)result.add(p);
            else {int i=Random.Int(candidates);if(i<256)result.set(i,p);}
        }
        Random.shuffle(result);return result;
    }
    @Override public Mob createMob() {
        // These actors require their original specialised level implementation.
        if(theme() instanceof VoidLevel) return super.createMob();
        Mob m=theme().createMob();
        if(m instanceof TearsMobs.Eye) m=new TearsMobs.Berry();
        return m;
    }
    @Override public int mobLimit() { return theme() instanceof FinalDesertLevel || theme() instanceof CatacombLevel ? 0 : Math.min(48,Math.max(12,length()/90)); }
    @Override public com.shatteredpixel.shatteredpixeldungeon.actors.Actor addRespawner() {return mobLimit()==0?null:super.addRespawner();}
    @Override protected void createMobs() {
        ArrayList<Integer> spots=free();for(int i=0;i<mobLimit()&&!spots.isEmpty();i++){
            Mob m=createMob();if(m==null)break;m.pos=spots.remove(spots.size()-1);rollForChampion(m);mobs.add(m);
        }
    }
    @Override protected void createItems() {
        ArrayList<Integer> spots=free();
        // Keys must be outside all locked rooms. Native treasury rooms queue their
        // own keys; non-RegularLevel layouts add three independent locked annexes.
        for(int c:treasuryCells) {drop(reward(),c);if(!spots.isEmpty())drop(new IronKey(Dungeon.depth,Dungeon.branch),take(spots));}
        for(Item item:itemsToSpawn) if(!spots.isEmpty())drop(item,take(spots));
        itemsToSpawn.clear();
        int chests=0;for(Heap h:heaps.valueList())if(h.type==Heap.Type.LOCKED_CHEST)chests++;
        for(int i=chests;i<4&&spots.size()>=2;i++) {
            drop(reward(),take(spots)).type=Heap.Type.LOCKED_CHEST;
            drop(new GoldenKey(Dungeon.depth,Dungeon.branch),take(spots));
        }
        for(int i=0;i<15&&!spots.isEmpty();i++){Item item=Generator.random();if(item!=null)drop(item,take(spots));}
        for(int i=0;i<3&&!spots.isEmpty();i++)if(!com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedRogueAPI.reduceFood())drop(new Food(),take(spots));
        if(Dungeon.isChallenged(Challenges.DARKNESS)&&!spots.isEmpty())drop(new Torch(),take(spots));
        if(RagnarokRoutes.firstInRegion(Dungeon.depth,Dungeon.branch)&&!spots.isEmpty()){
            Grindstone station=new Grindstone();station.pos=take(spots);mobs.add(station);
        }
    }
    private static int take(ArrayList<Integer> cells){return cells.remove(cells.size()-1);}
    private static Item reward(){Item i=Generator.random();return i==null||Challenges.isItemBlocked(i)||com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHeroAPI.blocked(i)?new Gold():i;}
}
