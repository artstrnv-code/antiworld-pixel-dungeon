// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

/** Uses the existing blast-sensitive catacomb masonry; no new explosion mechanics. */
public class StoneBarrierRoom extends PuzzleRoom {
    @Override public void paint(Level l) {
        shell(l);
        row(l,4,Terrain.CATACOMB_CRACKED);
        int prize=cell(l,6,4);
        l.map[prize]=Terrain.PEDESTAL;
        reward(l,prize);
        // Place a bomb outside the barrier, with room to retreat from its blast.
        l.addItemToSpawn(new Bomb());
    }
}
