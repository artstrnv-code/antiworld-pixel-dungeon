// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.Point;

/** A locked rune room and a separate, inaccessible treasure chamber.
 * Geometry is derived from the serialized room bounds and entrance, not static state.
 */
public class AttractionPortalRoom extends PuzzleRoom {
    @Override public void paint(Level l) {
        shell(l);
        entrance().set(Door.Type.LOCKED);
        entrance().lockTypeChanges(true);
        row(l,4,Terrain.WALL);
        for (int d=1; d<=3; d++) for (int a=1; a<=7; a++) {
            if ((d+a)%2==0) l.map[cell(l,d,a)]=Terrain.ATTRACTION_RUNE;
        }
        int landing=cell(l,6,4);
        l.map[landing]=Terrain.PEDESTAL;
        reward(l,cell(l,6,3));
        l.drop(new ScrollOfTeleportation(),cell(l,6,5));
        l.addItemToSpawn(new IronKey(Dungeon.depth));
        l.addItemToSpawn(new ScrollOfTeleportation());
    }
    public boolean source(Point p) { return inside(p) && depth(p)<4; }
    public boolean vault(Point p) { return inside(p) && depth(p)>4; }
    public int landing(Level l) { return cell(l,6,4); }
    public int sourceFallback(Level l) { return cell(l,2,4); }
}
