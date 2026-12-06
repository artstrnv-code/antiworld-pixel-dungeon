// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BearTrap;

/** Visible, single-use contact traps. A thrown item disarms them without a victim. */
public class MinedPassageRoom extends PuzzleRoom {
    @Override public void paint(Level l) {
        shell(l);
        // Two complete rows prevent bypassing the traps diagonally along the wall.
        for (int d=3; d<=4; d++) for (int a=1; a<=7; a++) {
            int c=cell(l,d,a);
            l.map[c]=Terrain.TRAP;
            l.setTrap(new BearTrap().reveal(),c);
        }
        int prize=cell(l,6,4);
        l.map[prize]=Terrain.PEDESTAL;
        reward(l,prize);
        // Deliberately no guaranteed potion of levitation.
    }
}
