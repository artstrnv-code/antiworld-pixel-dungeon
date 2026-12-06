// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;

/** Shared dead-end puzzle layout. Depth is measured inward from the entrance wall. */
public abstract class PuzzleRoom extends SpecialRoom {
    @Override public int minWidth() { return 9; }
    @Override public int maxWidth() { return 9; }
    @Override public int minHeight() { return 9; }
    @Override public int maxHeight() { return 9; }
    @Override public boolean canPlaceWater(Point p) { return false; }
    @Override public boolean canPlaceGrass(Point p) { return false; }
    @Override public boolean canPlaceTrap(Point p) { return false; }
    @Override public boolean canPlaceCharacter(Point p, Level l) { return false; }
    @Override public boolean canPlaceItem(Point p, Level l) { return false; }

    protected final int depth(Point p) {
        Door d = entrance();
        if (d.x == left) return p.x-left;
        if (d.x == right) return right-p.x;
        if (d.y == top) return p.y-top;
        return bottom-p.y;
    }
    protected final Point at(int depth, int across) {
        Door d = entrance();
        if (d.x == left) return new Point(left+depth, top+across);
        if (d.x == right) return new Point(right-depth, top+across);
        if (d.y == top) return new Point(left+across, top+depth);
        return new Point(left+across, bottom-depth);
    }
    protected final int cell(Level l, int depth, int across) {
        return l.pointToCell(at(depth, across));
    }
    protected final void shell(Level l) {
        Painter.fill(l, this, Terrain.WALL);
        Painter.fill(l, this, 1, Terrain.EMPTY_SP);
        entrance().set(Door.Type.REGULAR);
    }
    protected final void row(Level l, int depth, int terrain) {
        for (int i=1; i<=7; i++) l.map[cell(l,depth,i)] = terrain;
    }
    protected final void reward(Level l, int cell) {
        Item item = Generator.randomUsingDefaults();
        if (item == null || com.shatteredpixel.shatteredpixeldungeon.Challenges.isItemBlocked(item)
                || com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHeroAPI.blocked(item)
                || com.shatteredpixel.shatteredpixeldungeon.actors.hero.HereticAPI.noFood(item)) item = new Gold(100);
        l.drop(item,cell).type = Heap.Type.CHEST;
    }
}
