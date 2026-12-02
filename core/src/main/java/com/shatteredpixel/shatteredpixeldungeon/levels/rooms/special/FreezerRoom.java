// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

/** A solid transverse line blocks every route from the entrance to the reward. */
public class FreezerRoom extends SpecialRoom {
    @Override public int minWidth() { return 7; }
    @Override public int minHeight() { return 7; }
    @Override public void paint(Level level) {
        Painter.fill(level,this,Terrain.WALL);
        Painter.fill(level,this,1,Terrain.EMPTY_SP);
        Door door = entrance();
        int cx=(left+right)/2, cy=(top+bottom)/2;
        Point prize, decoration;
        if (door.x==left || door.x==right) {
            for (int y=top+1;y<bottom;y++) Painter.set(level,cx,y,Terrain.ICE_BLOCK);
            int x=door.x==left ? right-1 : left+1;
            prize=new Point(x,cy); decoration=new Point(x,cy-1);
        } else {
            for (int x=left+1;x<right;x++) Painter.set(level,x,cy,Terrain.ICE_BLOCK);
            int y=door.y==top ? bottom-1 : top+1;
            prize=new Point(cx,y); decoration=new Point(cx-1,y);
        }
        Painter.set(level,decoration,Terrain.FREEZER);
        Heap reward=level.drop(Generator.random(Random.oneOf(Generator.Category.WAND, Generator.Category.RING, Generator.Category.ARTIFACT)),level.pointToCell(prize));
        reward.type=Heap.Type.CHEST; reward.autoExplored=true;
        if(level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.FrozenSewerLevel)level.addItemToSpawn(new com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame());
        door.set(Door.Type.REGULAR);
    }
}
