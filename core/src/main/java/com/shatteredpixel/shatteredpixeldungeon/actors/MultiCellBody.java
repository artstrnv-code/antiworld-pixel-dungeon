// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
/** Reusable footprint contract; one actor, one HP pool, several occupied tiles. */
public interface MultiCellBody {
    int[] occupied(Level level);
    default boolean visible(Level level,boolean[] fov){for(int p:occupied(level))if(fov[p])return true;return false;}
    default boolean occupies(Level level,int cell){for(int p:occupied(level))if(p==cell)return true;return false;}
}
