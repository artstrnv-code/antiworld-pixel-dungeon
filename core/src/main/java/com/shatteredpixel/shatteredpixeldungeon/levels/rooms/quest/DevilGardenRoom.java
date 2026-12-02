// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Devilberry;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
public class DevilGardenRoom extends SpecialRoom {
 @Override public int minWidth(){return 9;} @Override public int minHeight(){return 9;}
 @Override public void paint(Level l){Painter.fill(l,this,Terrain.WALL);Painter.fill(l,this,1,Terrain.HIGH_GRASS);entrance().set(Door.Type.LOCKED);l.addItemToSpawn(new IronKey(Dungeon.depth));int p=l.pointToCell(center());Painter.set(l,p,Terrain.GRASS);Devilberry d=new Devilberry();d.pos=p;l.mobs.add(d);}
}
