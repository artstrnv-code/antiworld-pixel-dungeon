// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.RedKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.watabou.utils.Random;
/** A sealed optional room with three independently rolled variants. */
public class HatefulHellRoom extends SpecialRoom {
    @Override public Door entrance(){return connected.isEmpty()?super.entrance():connected.values().iterator().next();}
    @Override public boolean canPlaceWater(com.watabou.utils.Point p){return false;}
    @Override public boolean canPlaceGrass(com.watabou.utils.Point p){return false;}
    @Override public boolean canPlaceTrap(com.watabou.utils.Point p){return false;}
    @Override public int minWidth(){return 7;}
    @Override public int minHeight(){return 7;}
    @Override public void paint(Level l){
        Painter.fill(l,this,Terrain.WALL); Painter.fill(l,this,1,Terrain.EMPTY_SP);
        entrance().set(Door.Type.LOCKED);
        int center=l.pointToCell(center());
        // A central magma patch, leaving an uninterrupted safe ring around it.
        for(int x=left+2;x<=right-2;x++)for(int y=top+2;y<=bottom-2;y++) if((x+y)%2==0)Painter.set(l,x,y,Terrain.MAGMA);
        int variant=Random.Int(3);
        if(variant==0){ l.drop(Generator.random(),center).type=Heap.Type.CHEST; l.drop(new Gold().random(),center); }
        else if(variant==1){
            for(int x=left+1;x<right;x++)for(int y=top+1;y<bottom;y++) if((x+y)%3==0&&l.map[x+y*l.width()]==Terrain.EMPTY_SP){Mob m=l.createMob();if(m!=null){m.pos=x+y*l.width();l.mobs.add(m);}}
        }else{
            for(int x=left+1;x<right;x++)for(int y=top+1;y<bottom;y++) if((x+y)%3==0&&l.map[x+y*l.width()]==Terrain.EMPTY_SP){int p=x+y*l.width();l.setTrap(new BurningTrap().reveal(),p);Painter.set(l,p,Terrain.TRAP);}
        }
    }
}
