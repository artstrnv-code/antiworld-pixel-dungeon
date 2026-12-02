package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.RockerGuitar;
import com.watabou.utils.Point;
/** A real native special room, with the key supplied only by the quest guard. */
public class RockerGuitarRoom extends SpecialRoom {
 @Override public boolean canPlaceWater(Point p){return false;}
 @Override public boolean canPlaceGrass(Point p){return false;}
 @Override public boolean canPlaceTrap(Point p){return false;}
 @Override public void paint(Level l){Painter.fill(l,this,Terrain.WALL);Painter.fill(l,this,1,Terrain.EMPTY_SP);entrance().set(Door.Type.LOCKED);l.drop(new RockerGuitar(),l.pointToCell(center()));}
}
