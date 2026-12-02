// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.SewerPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.FreezerRoom;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Uses the original sewer contracts, but smaller generation and frozen terrain. */
public class FrozenSewerLevel extends SewerLevel {
    public static final String TILES = "environment/tiles_frozen_sewers.png";
    public static final String WATER = "environment/water_frozen_sewers.png";
    { color1 = 0x497d9a; color2 = 0x8ec9dd; }
    // Unique concrete types are required by the region registry and bundle restoration.
    public static class First extends FrozenSewerLevel {}
    public static class Second extends FrozenSewerLevel {}
    public static class Third extends FrozenSewerLevel {}
    public static class Fourth extends FrozenSewerLevel {}
    @Override public String tilesTex() { return TILES; }
    @Override public String waterTex() { return WATER; }
    @Override protected int standardRooms(boolean forceMax) { return 3; }
    @Override protected int specialRooms(boolean forceMax) { return 1; }
    @Override protected Painter painter() {
        return new SewerPainter().setWater(.15f, 4).setGrass(.08f, 3)
            .setTraps(nTraps(), trapClasses(), trapChances());
    }
    @Override protected ArrayList<Room> initRooms() {
        ArrayList<Room> result = super.initRooms();
        // One optional freezer per frozen region; preserve native special rooms and quest/pit contracts.
        if (Dungeon.depth == 3) result.add(new FreezerRoom());
        if (Dungeon.depth == 4 && Random.Int(2)==0) result.add(new com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.FrozenLaboratoryRoom());
        return result;
    }
    @Override protected boolean build() {
        if (!super.build()) return false;
        // Only ordinary floor is replaced, after painting. Stairs, doors, traps and rewards remain untouched.
        for (int i=0; i<length(); i++) if (map[i] == Terrain.EMPTY && Random.Int(5) == 0)
            map[i] = Terrain.ICE;
        FrozenEnvironment.generate(this);
        return true;
    }
    @Override protected Class<?>[] trapClasses(){return new Class<?>[]{com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap.class};}
    @Override protected float[] trapChances(){return new float[]{1};}
    @Override public void playLevelMusic(){com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic.play("frozen_sewers",false);}
    @Override public int mobLimit() {
        int original = super.mobLimit();
        return original == 0 ? 0 : Math.max(2, (original*2+2)/3);
    }
    @Override protected int randomDropCell(Class<? extends Room> roomType) {
        int nativeCell = super.randomDropCell(roomType);
        if (nativeCell >= 0 || roomType != StandardRoom.class) return nativeCell;
        // A rare compact layout can exhaust the native random attempts. Use safe accessible
        // standard/entrance floor cells, never the locked side of a special room.
        ArrayList<Integer> candidates = new ArrayList<>();
        for (Room r : rooms) if (r instanceof StandardRoom || r == roomEntrance) {
            for (int y=r.top+1; y<r.bottom; y++) for(int x=r.left+1;x<r.right;x++) {
                int p=x+y*width();
                if (passable[p] && !solid[p] && traps.get(p)==null && findMob(p)==null
                        && heaps.get(p)==null && p!=exit() && r.canPlaceItem(cellToPoint(p),this)) candidates.add(p);
            }
        }
        if(!candidates.isEmpty()) return Random.element(candidates);
        // Last resort: ordinary entrance, which is always accessible and cannot be locked.
        return entrance();
    }
    @Override protected void createMobs() {
        Ghost.Quest.spawn(this, roomExit);
        // Native placement retries indefinitely if the tiny map cannot fit eight distant mobs.
        // Enumerate valid cells instead, then relax entrance distance only if necessary.
        ArrayList<Integer> distant = new ArrayList<>(), near = new ArrayList<>();
        for (Room r : rooms) if (r instanceof StandardRoom && r != roomEntrance && r != roomExit) {
            for (int y=r.top+1; y<r.bottom; y++) for (int x=r.left+1; x<r.right; x++) {
                int p = x+y*width();
                if (!passable[p] || solid[p] || findMob(p)!=null || traps.get(p)!=null || plants.get(p)!=null
                        || heaps.get(p)!=null || !r.canPlaceCharacter(cellToPoint(p),this)) continue;
                (distance(entrance(),p) >= 8 ? distant : near).add(p);
            }
        }
        Random.shuffle(distant); Random.shuffle(near); distant.addAll(near);
        int count = Dungeon.depth == 1 ? com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI.count(8) : mobLimit();
        // Keep room for native food, keys, quest rewards, random loot and traps on tiny floors.
        count = Math.min(count, Math.max(1,distant.size()-12));
        for (int n=0; n<count && !distant.isEmpty(); n++) {
            Mob mob = com.shatteredpixel.shatteredpixeldungeon.content.HardBestiary.replace(this, createMob());
            int index = -1;
            for (int i=0; i<distant.size(); i++) if (!mob.properties().contains(Char.Property.LARGE) || openSpace[distant.get(i)]) { index=i; break; }
            if (index < 0) continue;
            mob.pos=distant.remove(index); rollForChampion(mob); mobs.add(mob);
            if (map[mob.pos]==Terrain.HIGH_GRASS || map[mob.pos]==Terrain.FURROWED_GRASS) set(mob.pos,Terrain.GRASS,this);
        }
    }
}
