// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms;
import java.util.ArrayList;
/** Dispatches confirmed item use to residents in the same actual room. */
public final class RoomItemEvents {
    private RoomItemEvents() {}
    public interface Listener { void itemUsed(Hero hero, Item item); }
    public static boolean sameRoom(Level level, int a, int b) {
        if (level instanceof BonusLevel) return ((BonusLevel) level).sameRoom(a,b);
        Room r = RegionalRooms.at(level,a);
        return r != null && r == RegionalRooms.at(level,b);
    }
    public static void used(Hero hero, Item item, int origin) {
        Level level = Dungeon.level;
        if (hero != Dungeon.hero || level == null || item == null) return;
        for (Mob mob : new ArrayList<>(level.mobs)) {
            if (mob instanceof Listener && mob.isAlive() && sameRoom(level,origin,mob.pos))
                ((Listener) mob).itemUsed(hero,item);
        }
    }
}
