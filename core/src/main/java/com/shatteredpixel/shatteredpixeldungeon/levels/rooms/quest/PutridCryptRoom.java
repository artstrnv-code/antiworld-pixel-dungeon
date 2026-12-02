// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Zombie;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.PutridChunk;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;
public class PutridCryptRoom extends SpecialRoom {
 @Override public int minWidth(){return 7;} @Override public int minHeight(){return 7;}
 @Override public void paint(Level l){Painter.fill(l,this,Terrain.WALL);Painter.fill(l,this,1,Terrain.EMPTY);entrance().set(Door.Type.LOCKED);l.addItemToSpawn(new IronKey(Dungeon.depth));
 int p=l.pointToCell(center());l.drop(new PutridChunk(),p).type=Heap.Type.SKELETON;
 for(int i=0;i<3;i++){for(int tries=0;tries<40;tries++){int cell=l.pointToCell(random(1));if(cell!=p&&l.findMob(cell)==null){Zombie z=new Zombie();z.pos=cell;l.mobs.add(z);break;}}}}
}
